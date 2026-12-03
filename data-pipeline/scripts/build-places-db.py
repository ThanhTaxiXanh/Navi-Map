#!/usr/bin/env python3
"""Dựng places.db (SQLite FTS5) cho tìm kiếm địa danh tiếng Việt từ dữ liệu OSM.

Đầu vào là luồng OPL do Osmium xuất (`osmium cat -f opl`), đã lọc trước bằng
`osmium tags-filter` để giảm dung lượng. Đầu ra là một tệp SQLite mới có bảng
`places`, bảng ảo FTS5 `places_fts` và bảng `metadata`.

Quy ước tên theo SKILL.md mục 3.2: giữ tên gốc có dấu, tạo thêm cột tìm kiếm đã
chuẩn hóa (bỏ dấu, chữ thường), xếp hạng theo loại địa điểm và cấp hành chính.

Ví dụ:
  osmium tags-filter vietnam-261127.osm.pbf n/place -o places.osm.pbf
  osmium cat -f opl places.osm.pbf | python3 data-pipeline/scripts/build-places-db.py - places.db

Chỉ node mang thẻ `place` và có `name` được đưa vào places.db; way/relation bị bỏ
qua ở bước này vì chưa có toạ độ điểm đại diện đáng tin cậy.
"""

from __future__ import annotations

import argparse
import datetime
import json
import os
import re
import sqlite3
import sys
import unicodedata
from typing import Iterable, Iterator

SCHEMA_VERSION = 1

# OPL mã hóa ký tự đặc biệt và ký tự không in được thành %xxxx% (hex của
# Unicode code point, 1–6 chữ số). Xem https://osmcode.org/opl-file-format/.
OPL_ESCAPE_RE = re.compile(r"%([0-9a-fA-F]{1,6})%")

# Các khóa tên được đưa vào chỉ mục tìm kiếm, ngoài tên hiển thị chính.
NAME_KEYS = (
    "name",
    "name:vi",
    "name:latin",
    "official_name",
    "short_name",
    "alt_name",
    "old_name",
    "loc_name",
)

# Trọng số theo `place` để xếp hạng kết quả tìm kiếm.
PLACE_WEIGHTS = {
    "country": 1500,
    "state": 1300,
    "province": 1300,
    "region": 1200,
    "municipality": 1100,
    "city": 1000,
    "county": 900,
    "town": 800,
    "borough": 700,
    "island": 700,
    "islet": 650,
    "village": 600,
    "suburb": 520,
    "quarter": 500,
    "hamlet": 450,
    "neighbourhood": 400,
    "locality": 300,
}
DEFAULT_PLACE_WEIGHT = 200

WHITESPACE_RE = re.compile(r"\s+")

SCHEMA_SQL = """
CREATE TABLE places (
    id INTEGER PRIMARY KEY,
    osm_type TEXT NOT NULL,
    osm_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    name_vi TEXT,
    display_name TEXT NOT NULL,
    place_type TEXT NOT NULL,
    admin_level INTEGER,
    lat REAL NOT NULL,
    lon REAL NOT NULL,
    rank INTEGER NOT NULL,
    search_terms TEXT NOT NULL,
    UNIQUE (osm_type, osm_id)
);

CREATE VIRTUAL TABLE places_fts USING fts5(
    name,
    name_vi,
    search_terms,
    content='places',
    content_rowid='id',
    tokenize = 'unicode61 remove_diacritics 2'
);

CREATE TABLE metadata (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL
);
"""

SEARCH_SQL = """
SELECT p.osm_type,
       p.osm_id,
       p.name,
       p.name_vi,
       p.place_type,
       p.lat,
       p.lon,
       p.rank
FROM places_fts
JOIN places AS p ON p.id = places_fts.rowid
WHERE places_fts MATCH ?
ORDER BY p.rank DESC, p.name ASC, p.osm_id ASC
LIMIT ?
"""


def normalize_vi(text: str) -> str:
    """Chuẩn hóa tiếng Việt cho tìm kiếm: bỏ dấu, chữ thường, gộp khoảng trắng."""
    if not text:
        return ""
    value = unicodedata.normalize("NFC", text).casefold()
    value = value.replace("\u0111", "d")  # đ
    value = unicodedata.normalize("NFD", value)
    value = "".join(char for char in value if not unicodedata.combining(char))
    value = unicodedata.normalize("NFC", value)
    return WHITESPACE_RE.sub(" ", value).strip()


def rank_for(place_type: str, admin_level: int | None) -> int:
    """Xếp hạng theo loại địa điểm, cộng điểm khi cấp hành chính nhỏ hơn."""
    rank = PLACE_WEIGHTS.get(place_type, DEFAULT_PLACE_WEIGHT)
    if admin_level is not None:
        rank += max(0, 10 - admin_level) * 25
    return rank


def decode_opl(text: str) -> str:
    """Giải mã %xxxx% thành ký tự Unicode theo mã điểm (không phải UTF-8 byte)."""
    if "%" not in text:
        return text
    return OPL_ESCAPE_RE.sub(lambda match: chr(int(match.group(1), 16)), text)


def parse_tags(field: str) -> dict[str, str]:
    """Giải mã trường T của OPL: các cặp key=value ngăn bằng dấu phẩy."""
    tags: dict[str, str] = {}
    for pair in field[1:].split(","):
        if not pair:
            continue
        key, separator, value = pair.partition("=")
        if not separator or not key:
            continue
        tags[decode_opl(key)] = decode_opl(value)
    return tags


def iter_place_records(stream: Iterable[str]) -> Iterator[dict]:
    """Sinh bản ghi địa danh từ luồng OPL; chỉ nhận node có place và name."""
    for line in stream:
        line = line.rstrip("\n")
        if not line or line[0] != "n":
            continue
        identifier, _, rest = line.partition(" ")
        try:
            osm_id = int(identifier[1:])
        except ValueError:
            continue

        tags: dict[str, str] = {}
        lon = None
        lat = None
        for field in rest.split(" "):
            if not field:
                continue
            kind = field[0]
            if kind == "T":
                tags = parse_tags(field)
            elif kind == "x":
                try:
                    lon = float(field[1:])
                except ValueError:
                    lon = None
            elif kind == "y":
                try:
                    lat = float(field[1:])
                except ValueError:
                    lat = None

        place_type = tags.get("place")
        name = tags.get("name")
        if not place_type or not name or lon is None or lat is None:
            continue

        admin_level = None
        raw_admin_level = tags.get("admin_level")
        if raw_admin_level is not None:
            try:
                admin_level = int(raw_admin_level)
            except ValueError:
                admin_level = None

        name_vi = tags.get("name:vi")
        search_parts: list[str] = []
        for key in NAME_KEYS:
            value = tags.get(key)
            if not value:
                continue
            normalized = normalize_vi(value)
            if normalized and normalized not in search_parts:
                search_parts.append(normalized)

        yield {
            "osm_type": "node",
            "osm_id": osm_id,
            "name": name,
            "name_vi": name_vi,
            "display_name": name_vi or name,
            "place_type": place_type,
            "admin_level": admin_level,
            "lat": lat,
            "lon": lon,
            "rank": rank_for(place_type, admin_level),
            "search_terms": " ".join(search_parts),
        }


def build_database(records: Iterable[dict], output_path: str, source_label: str) -> dict:
    """Ghi places.db mới tại output_path (thay thế nguyên tử) và trả về thống kê."""
    rows = list(records)
    rows.sort(key=lambda row: (-row["rank"], row["name"], row["osm_id"]))

    output_path = os.path.abspath(output_path)
    directory = os.path.dirname(output_path)
    if directory:
        os.makedirs(directory, exist_ok=True)
    temporary_path = output_path + ".part"
    if os.path.exists(temporary_path):
        os.remove(temporary_path)

    connection = sqlite3.connect(temporary_path)
    try:
        connection.executescript(SCHEMA_SQL)
        connection.executemany(
            """
            INSERT OR IGNORE INTO places (
                osm_type, osm_id, name, name_vi, display_name, place_type,
                admin_level, lat, lon, rank, search_terms
            ) VALUES (
                :osm_type, :osm_id, :name, :name_vi, :display_name, :place_type,
                :admin_level, :lat, :lon, :rank, :search_terms
            )
            """,
            rows,
        )
        connection.execute("INSERT INTO places_fts(places_fts) VALUES('rebuild')")
        place_count = connection.execute("SELECT COUNT(*) FROM places").fetchone()[0]
        metadata = {
            "schema_version": str(SCHEMA_VERSION),
            "source": source_label,
            "created_at": datetime.datetime.now(datetime.timezone.utc).isoformat(),
            "place_count": str(place_count),
            "normalization": "Unicode NFC -> casefold -> đ->d -> NFD bỏ dấu -> gộp khoảng trắng",
            "tokenizer": "unicode61 remove_diacritics 2",
            "rank": "trọng số theo place, cộng (10 - admin_level) * 25 khi có admin_level",
        }
        connection.executemany(
            "INSERT OR REPLACE INTO metadata (key, value) VALUES (?, ?)",
            sorted(metadata.items()),
        )
        connection.commit()
    finally:
        connection.close()

    os.replace(temporary_path, output_path)
    return {"database": output_path, "place_count": len(rows), "stored": place_count}


def build_match_query(text: str) -> str | None:
    """Chuyển câu tìm kiếm thành biểu thức FTS5 an toàn (một cụm từ đã chuẩn hóa)."""
    tokens = normalize_vi(text).split()
    if not tokens:
        return None
    return '"' + " ".join(token.replace('"', "") for token in tokens) + '"'


def search(connection: sqlite3.Connection, text: str, limit: int = 20) -> list[sqlite3.Row]:
    """Tìm địa danh theo tên có dấu hoặc không dấu; kết quả xếp theo rank giảm dần."""
    match = build_match_query(text)
    if match is None:
        return []
    connection.row_factory = sqlite3.Row
    return list(connection.execute(SEARCH_SQL, (match, limit)))


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Dựng places.db (SQLite FTS5) cho tìm kiếm địa danh tiếng Việt."
    )
    parser.add_argument("input", help="Tệp OPL, hoặc - để đọc từ stdin")
    parser.add_argument("output", help="Đường dẫn tệp places.db cần tạo")
    parser.add_argument(
        "--source",
        default="OpenStreetMap qua Osmium OPL (place nodes)",
        help="Nhãn nguồn ghi vào bảng metadata",
    )
    args = parser.parse_args(argv)

    if args.input == "-":
        summary = build_database(iter_place_records(sys.stdin), args.output, args.source)
    else:
        with open(args.input, encoding="utf-8") as stream:
            summary = build_database(iter_place_records(stream), args.output, args.source)

    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
