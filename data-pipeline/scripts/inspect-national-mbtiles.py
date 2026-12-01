#!/usr/bin/env python3
"""Validate a national MBTiles file and sample road-name coverage by city."""
import gzip
import json
import math
import sqlite3
import sys
from pathlib import Path

from mapbox_vector_tile import decode

MBTILES = Path(sys.argv[1])
REPORT = Path(sys.argv[2])

CITIES = {
    "Bac Giang": (106.1946, 21.2731),
    "Bac Ninh": (106.0763, 21.1861),
    "Ha Noi": (105.8342, 21.0278),
    "Da Nang": (108.2022, 16.0544),
    "Ho Chi Minh City": (106.6297, 10.8231),
}
ZOOMS = (10, 11)


def tile_xy(lon, lat, zoom):
    n = 1 << zoom
    x = int((lon + 180.0) / 360.0 * n)
    lat_rad = math.radians(lat)
    y = int((1.0 - math.asinh(math.tan(lat_rad)) / math.pi) / 2.0 * n)
    return max(0, min(n - 1, x)), max(0, min(n - 1, y))


def decode_tile(blob):
    data = bytes(blob)
    if data[:2] == b"\x1f\x8b":
        data = gzip.decompress(data)
    return decode(data)


db = sqlite3.connect(f"file:{MBTILES}?mode=ro", uri=True)
integrity = db.execute("PRAGMA integrity_check").fetchone()[0]
metadata = dict(db.execute("SELECT name, value FROM metadata"))
tile_count = db.execute("SELECT COUNT(*) FROM tiles").fetchone()[0]
zoom_rows = db.execute(
    "SELECT zoom_level, COUNT(*) FROM tiles GROUP BY zoom_level ORDER BY zoom_level"
).fetchall()
required = ("name", "format", "minzoom", "maxzoom", "bounds", "attribution")
missing = [key for key in required if not metadata.get(key)]
if integrity != "ok" or tile_count < 1 or missing:
    raise SystemExit(
        f"MBTiles invalid: integrity={integrity}, tiles={tile_count}, missing={missing}"
    )

try:
    tilejson = json.loads(metadata.get("json", "{}"))
except json.JSONDecodeError:
    tilejson = {}
layers = tilejson.get("vector_layers", [])
layer_names = [layer.get("id", "") for layer in layers]

lines = [
    f"mbtiles_file={MBTILES.name}",
    f"mbtiles_bytes={MBTILES.stat().st_size}",
    f"sqlite_integrity_check={integrity}",
    f"tile_count={tile_count}",
    f"minzoom={metadata.get('minzoom')}",
    f"maxzoom={metadata.get('maxzoom')}",
    f"bounds={metadata.get('bounds')}",
    f"attribution={metadata.get('attribution')}",
    "zoom_tile_counts=" + json.dumps({str(z): n for z, n in zoom_rows}),
    "vector_layers=" + ",".join(layer_names),
    "city_road_label_samples:",
]

for city, (lon, lat) in CITIES.items():
    for zoom in ZOOMS:
        center_x, center_y = tile_xy(lon, lat, zoom)
        n = 1 << zoom
        present_tiles = 0
        road_tiles = 0
        road_features = 0
        named_features = 0
        name_features = 0
        latin_name_features = 0
        reference_features = 0
        vietnamese_name_features = 0
        name_samples = []
        decode_errors = 0
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                x = center_x + dx
                xyz_y = center_y + dy
                if x < 0 or x >= n or xyz_y < 0 or xyz_y >= n:
                    continue
                tms_y = n - 1 - xyz_y
                row = db.execute(
                    "SELECT tile_data FROM tiles "
                    "WHERE zoom_level=? AND tile_column=? AND tile_row=?",
                    (zoom, x, tms_y),
                ).fetchone()
                if row is None:
                    continue
                present_tiles += 1
                try:
                    decoded = decode_tile(row[0])
                except Exception:
                    decode_errors += 1
                    continue
                layer = decoded.get("transportation_name")
                if not layer:
                    continue
                road_tiles += 1
                for feature in layer.get("features", []):
                    road_features += 1
                    props = feature.get("properties") or {}
                    if any(props.get(key) for key in ("name", "name:vi", "name:latin", "ref")):
                        named_features += 1
                    if props.get("name"):
                        name_features += 1
                        if len(name_samples) < 5:
                            name_samples.append(str(props["name"]))
                    if props.get("name:latin"):
                        latin_name_features += 1
                    if props.get("ref"):
                        reference_features += 1
                    if props.get("name:vi"):
                        vietnamese_name_features += 1
        lines.append(
            f"{city} z{zoom}: tiles={present_tiles}/9, "
            f"tiles_with_transportation_name={road_tiles}, "
            f"transportation_name_features={road_features}, "
            f"named_features={named_features}, "
            f"name_features={name_features}, "
            f"name_vi_features={vietnamese_name_features}, "
            f"name_latin_features={latin_name_features}, "
            f"ref_features={reference_features}, "
            f"name_samples={json.dumps(name_samples, ensure_ascii=False)}, "
            f"decode_errors={decode_errors}"
        )

REPORT.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("\n".join(lines))
db.close()
