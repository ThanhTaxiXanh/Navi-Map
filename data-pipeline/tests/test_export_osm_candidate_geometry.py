import csv
import importlib.util
import io
import json
import pathlib
import tempfile
import unittest

SCRIPT = pathlib.Path(__file__).resolve().parents[1] / "scripts" / "export-osm-candidate-geometry.py"
SPEC = importlib.util.spec_from_file_location("export_osm_candidate_geometry", SCRIPT)
MODULE = importlib.util.module_from_spec(SPEC)
assert SPEC and SPEC.loader
SPEC.loader.exec_module(MODULE)


class CandidateGeometryTests(unittest.TestCase):
    def test_object_key_and_nested_geometry_positions(self):
        self.assertEqual(MODULE.object_key("relation", 123), "r123")
        self.assertEqual(list(MODULE.positions([[[110.0, 8.0], [111.0, 9.0]]])), [(110.0, 8.0), (111.0, 9.0)])

    def test_exports_named_candidate_geometry_and_reports_missing(self):
        expected = {
            "n1": {"name:vi": "Đảo thử", "place": "island", "natural": ""},
            "w2": {"name:vi": "Đá thử", "place": "", "natural": "reef"},
            "r3": {"name:vi": "Bãi thiếu", "place": "", "natural": "reef"},
        }
        point = {"type": "Feature", "properties": {"@type": "node", "@id": 1, "@version": 2,
                 "@timestamp": 1790000000, "name:vi": "Đảo thử", "place": "island"},
                 "geometry": {"type": "Point", "coordinates": [110.0, 8.0]}}
        polygon = {"type": "Feature", "properties": {"@type": "way", "@id": 2, "@version": 4,
                   "natural": "reef", "name:vi": "Đá thử"},
                   "geometry": {"type": "Polygon", "coordinates": [[[111.0, 9.0], [112.0, 9.0],
                                                                        [112.0, 10.0], [111.0, 9.0]]]}}
        with tempfile.TemporaryDirectory() as directory:
            tsv = pathlib.Path(directory) / "out.tsv"
            geojson = pathlib.Path(directory) / "out.geojson"
            summary = pathlib.Path(directory) / "summary.json"
            records = "\x1e" + json.dumps(point) + "\n" + "\x1e" + json.dumps(polygon) + "\n"
            result = MODULE.process(io.StringIO(records), expected, tsv, geojson, summary)
            self.assertEqual(result["expected_candidate_objects"], 3)
            self.assertEqual(result["exported_candidate_objects"], 2)
            self.assertEqual(result["missing_geometry_objects"], ["r3"])
            self.assertEqual(result["geometry_type_counts"], {"Point": 1, "Polygon": 1})
            self.assertIn("bbox center is a review locator", result["bbox_center_note"])
            exported = json.loads(geojson.read_text(encoding="utf-8"))
            self.assertEqual(len(exported["features"]), 2)
            self.assertIn("110.0", tsv.read_text(encoding="utf-8"))
            self.assertEqual(json.loads(summary.read_text(encoding="utf-8"))["missing_geometry_count"], 1)


    def test_prefers_area_geometry_and_emits_one_feature_per_osm_object(self):
        expected = {"w2": {"name:vi": "Rạn thử", "place": "", "natural": "reef"}}
        props = {"@type": "way", "@id": 2, "@version": 3, "natural": "reef", "name:vi": "Rạn thử"}
        line = {"type": "Feature", "id": "w2", "properties": props,
                "geometry": {"type": "LineString", "coordinates": [[111.0, 9.0], [112.0, 10.0]]}}
        area = {"type": "Feature", "id": "w2", "properties": props,
                "geometry": {"type": "MultiPolygon", "coordinates": [[[[111.0, 9.0], [112.0, 9.0],
                                                                          [112.0, 10.0], [111.0, 9.0]]]]}}
        with tempfile.TemporaryDirectory() as directory:
            root = pathlib.Path(directory)
            records = "\x1e" + json.dumps(line) + "\n" + "\x1e" + json.dumps(area) + "\n"
            result = MODULE.process(io.StringIO(records), expected,
                                    root / "out.tsv", root / "out.geojson", root / "summary.json")
            self.assertEqual(result["expected_candidate_objects"], 1)
            self.assertEqual(result["exported_candidate_objects"], 1)
            self.assertEqual(result["geometry_feature_count"], 1)
            self.assertEqual(result["geometry_type_counts"], {"MultiPolygon": 1})
            self.assertEqual(result["duplicate_geometry_records_dropped"], 1)
            self.assertEqual(result["objects_with_multiple_geometry_types"], ["w2"])
            exported = json.loads((root / "out.geojson").read_text(encoding="utf-8"))
            self.assertEqual(len(exported["features"]), 1)
            self.assertEqual(exported["features"][0]["geometry"]["type"], "MultiPolygon")
            with (root / "out.tsv").open(encoding="utf-8") as stream:
                tsv_rows = list(csv.DictReader(stream, delimiter="\t"))
            self.assertEqual(len(tsv_rows), 1)
            self.assertEqual(tsv_rows[0]["geometry_type"], "MultiPolygon")

    def test_ignores_non_candidate_and_unnamed_features(self):
        expected = {"n1": {"name:vi": "Tên", "place": "island", "natural": ""}}
        feature = {"type": "Feature", "properties": {"@type": "node", "@id": 1,
                   "name:vi": "Tên", "place": "city"}, "geometry": {"type": "Point", "coordinates": [1, 2]}}
        with tempfile.TemporaryDirectory() as directory:
            root = pathlib.Path(directory)
            result = MODULE.process(io.StringIO("\x1e" + json.dumps(feature)), expected,
                                    root / "out.tsv", root / "out.geojson", root / "summary.json")
            self.assertEqual(result["exported_candidate_objects"], 0)
            self.assertEqual(result["missing_geometry_objects"], ["n1"])


if __name__ == "__main__":
    unittest.main()
