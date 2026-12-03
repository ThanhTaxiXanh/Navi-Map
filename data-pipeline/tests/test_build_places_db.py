"""Kiểm thử places.db: chuẩn hóa tiếng Việt, dựng FTS5 và xếp hạng tìm kiếm."""

from __future__ import annotations

import importlib.util
import io
import sqlite3
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT_PATH = Path(__file__).resolve().parents[1] / "scripts" / "build-places-db.py"


def load_module():
    spec = importlib.util.spec_from_file_location("build_places_db", SCRIPT_PATH)
    module = importlib.util.module_from_spec(spec)
    # Phải đăng ký trước khi exec để dataclass/typing trong module hoạt động đúng.
    sys.modules[spec.name] = module
    spec.loader.exec_module(module)
    return module


build_places_db = load_module()

OPL_FIXTURE = """n100 v1 dV c1 t2026-11-27T00:00:00Z i1 u Tname=H%C3%A0%20N%E1%BB%99i,name:vi=H%C3%A0%20N%E1%BB%99i,place=city x105.85 y21.02
n101 v1 dV c1 t2026-11-27T00:00:00Z i1 u Tname=C%E1%BA%A9m%20%C4%90%C3%ACnh,place=village x105.9 y21.05
n102 v1 dV c1 t2026-11-27T00:00:00Z i1 u Tname=B%E1%BA%AFc%20Ninh,place=town,admin_level=4 x106.05 y21.18
n103 v1 dV c1 t2026-11-27T00:00:00Z i1 u Tplace=hamlet x106.0 y21.0
n105 v1 dV c1 t2026-11-27T00:00:00Z i1 u Tname=%C4%90%E1%BA%A3o%20Ph%C3%BA%20L%C3%A2m,place=island x111.7 y16.0
w200 v2 dV c2 t2026-11-27T00:00:00Z i1 u Tname=%C4%90%E1%BA%A3o%20Tr%C6%B0%E1%BB%9Dng%20Sa,place=island Nn105,n106
"""


class NormalizeVietnameseTest(unittest.TestCase):
    def test_strips_diacritics_and_lowercases(self):
        self.assertEqual(build_places_db.normalize_vi("Hà Nội"), "ha noi")
        self.assertEqual(build_places_db.normalize_vi("Đà Nẵng"), "da nang")
        self.assertEqual(build_places_db.normalize_vi("ĐẢO PHÚ LÂM"), "dao phu lam")

    def test_handles_decomposed_unicode_and_spacing(self):
        decomposed = "Ha\u0300 No\u0323\u0302i"
        self.assertEqual(build_places_db.normalize_vi(decomposed), "ha noi")
        self.assertEqual(build_places_db.normalize_vi("  Bắc   Ninh  "), "bac ninh")

    def test_keeps_non_vietnamese_text_searchable(self):
        self.assertEqual(build_places_db.normalize_vi("Cửa khẩu Móng Cái"), "cua khau mong cai")
        self.assertEqual(build_places_db.normalize_vi(""), "")


class RankTest(unittest.TestCase):
    def test_place_type_and_admin_level_order(self):
        self.assertGreater(
            build_places_db.rank_for("city", None), build_places_db.rank_for("town", None)
        )
        self.assertGreater(
            build_places_db.rank_for("town", None), build_places_db.rank_for("village", None)
        )
        self.assertGreater(
            build_places_db.rank_for("village", 4), build_places_db.rank_for("village", 8)
        )


class PlacesDatabaseTest(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.database_path = str(Path(self.directory.name) / "places.db")
        summary = build_places_db.build_database(
            build_places_db.iter_place_records(io.StringIO(OPL_FIXTURE)),
            self.database_path,
            "fixture",
        )
        self.summary = summary
        self.connection = sqlite3.connect(self.database_path)
        self.addCleanup(self.connection.close)

    def names(self, query):
        return [row["name"] for row in build_places_db.search(self.connection, query)]

    def test_only_named_place_nodes_are_stored(self):
        self.assertEqual(self.summary["place_count"], 4)
        self.assertEqual(self.summary["stored"], 4)
        osm_ids = {row[0] for row in self.connection.execute("SELECT osm_id FROM places")}
        self.assertEqual(osm_ids, {100, 101, 102, 105})

    def test_metadata_records_schema_and_source(self):
        metadata = dict(self.connection.execute("SELECT key, value FROM metadata"))
        self.assertEqual(metadata["schema_version"], "1")
        self.assertEqual(metadata["source"], "fixture")
        self.assertEqual(metadata["place_count"], "4")

    def test_search_without_diacritics_matches_and_ranks(self):
        self.assertEqual(self.names("ha noi"), ["Hà Nội"])

    def test_search_with_diacritics_and_uppercase(self):
        self.assertEqual(self.names("Hà Nội"), ["Hà Nội"])
        self.assertEqual(self.names("BẮC NINH"), ["Bắc Ninh"])

    def test_search_partial_phrase_and_đ(self):
        self.assertEqual(self.names("phu lam"), ["Đảo Phú Lâm"])
        self.assertEqual(self.names("cam dinh"), ["Cẩm Đình"])

    def test_search_orders_by_rank(self):
        ranked = self.names("bắc ninh")
        self.assertEqual(ranked, ["Bắc Ninh"])
        city_rank = self.connection.execute(
            "SELECT rank FROM places WHERE name = 'Hà Nội'"
        ).fetchone()[0]
        village_rank = self.connection.execute(
            "SELECT rank FROM places WHERE name = 'Cẩm Đình'"
        ).fetchone()[0]
        self.assertGreater(city_rank, village_rank)

    def test_empty_query_returns_nothing(self):
        self.assertEqual(self.names("   "), [])

    def test_rebuild_replaces_previous_database(self):
        summary = build_places_db.build_database(
            build_places_db.iter_place_records(io.StringIO(OPL_FIXTURE)),
            self.database_path,
            "fixture",
        )
        self.assertEqual(summary["stored"], 4)
        connection = sqlite3.connect(self.database_path)
        self.addCleanup(connection.close)
        self.assertEqual(connection.execute("SELECT COUNT(*) FROM places").fetchone()[0], 4)


if __name__ == "__main__":
    unittest.main()
