import importlib.util
import pathlib
import sys
import unittest

SCRIPT = pathlib.Path(__file__).resolve().parents[1] / "scripts" / "compare-osm-snapshot-overlap.py"
SPEC = importlib.util.spec_from_file_location("compare_osm_snapshot_overlap", SCRIPT)
MODULE = importlib.util.module_from_spec(SPEC)
assert SPEC and SPEC.loader
sys.modules[SPEC.name] = MODULE
SPEC.loader.exec_module(MODULE)
compare_sorted = MODULE.compare_sorted
parse_opl_object = MODULE.parse_opl_object


class SnapshotOverlapTests(unittest.TestCase):
    """Regression coverage for streaming comparison and merge-safety gating."""
    def test_same_object_content_with_different_user_metadata(self):
        left = ["n1 v3 dV c8 t2020-01-01T00:00:00Z i7 uAlice Tname=Island x1 y2"]
        right = ["n1 v3 dV c8 t2020-01-01T00:00:00Z i9 uBob Tname=Island x1 y2"]
        result = compare_sorted(left, right)
        self.assertEqual(result["shared_object_ids"], 1)
        self.assertEqual(result["exact_data_match"], 1)
        self.assertEqual(result["qa_status"], "PASS")

    def test_version_mismatch_is_reported(self):
        left = ["w10 v2 dV c8 t2020-01-01T00:00:00Z Tname=Island Nn1,n2"]
        right = ["w10 v3 dV c9 t2020-01-02T00:00:00Z Tname=Island Nn1,n2"]
        result = compare_sorted(left, right)
        self.assertEqual(result["version_mismatch"], 1)
        self.assertEqual(result["same_content"], 1)
        self.assertEqual(result["qa_status"], "REVIEW_REQUIRED")

    def test_metadata_mismatch_requires_review(self):
        left = ["n5 v2 dV c8 t2020-01-01T00:00:00Z Tname=Island x1 y2"]
        right = ["n5 v2 dV c9 t2020-01-02T00:00:00Z Tname=Island x1 y2"]
        result = compare_sorted(left, right)
        self.assertEqual(result["same_version"], 1)
        self.assertEqual(result["same_content"], 1)
        self.assertEqual(result["metadata_mismatch"], 1)
        self.assertEqual(result["exact_data_match"], 0)
        self.assertEqual(result["qa_status"], "REVIEW_REQUIRED")

    def test_same_version_with_different_tags_is_reported(self):
        left = ["r20 v1 dV c8 t2020-01-01T00:00:00Z Tname=Reef"]
        right = ["r20 v1 dV c8 t2020-01-01T00:00:00Z Tname=Shoal"]
        result = compare_sorted(left, right)
        self.assertEqual(result["content_mismatch"], 1)
        self.assertEqual(result["qa_status"], "REVIEW_REQUIRED")

    def test_tracks_objects_present_only_on_one_side(self):
        left = ["n1 v1 dV c1 t2020-01-01T00:00:00Z x1 y2", "w2 v1 dV c1 t2020-01-01T00:00:00Z Nn1"]
        right = ["n1 v1 dV c1 t2020-01-01T00:00:00Z x1 y2", "r3 v1 dV c1 t2020-01-01T00:00:00Z Tname=Reef"]
        result = compare_sorted(left, right)
        self.assertEqual(result["left_only"], 1)
        self.assertEqual(result["right_only"], 1)
        self.assertEqual(result["qa_status"], "REVIEW_REQUIRED")

    def test_rejects_unsorted_stream(self):
        with self.assertRaises(ValueError):
            compare_sorted(
                ["n2 v1 dV c1 t2020-01-01T00:00:00Z x1 y2", "n1 v1 dV c1 t2020-01-01T00:00:00Z x1 y2"],
                [],
            )

    def test_parses_identity_and_version(self):
        obj = parse_opl_object("r42 v7 dV c2 t2020-01-01T00:00:00Z Tname=Reef")
        self.assertEqual(obj.object_id, "r42")
        self.assertEqual(obj.version, 7)


if __name__ == "__main__":
    unittest.main()
