import importlib.util
import io
import pathlib
import unittest

SCRIPT = pathlib.Path(__file__).resolve().parents[1] / "scripts" / "inventory-osm-candidate-names.py"
SPEC = importlib.util.spec_from_file_location("inventory_osm_candidate_names", SCRIPT)
MODULE = importlib.util.module_from_spec(SPEC)
assert SPEC and SPEC.loader
SPEC.loader.exec_module(MODULE)


class OplInventoryTests(unittest.TestCase):
    def test_opl_unicode_and_special_character_decoding(self):
        self.assertEqual(
            MODULE.decode_opl_text("Pagapaga%20%Island %110%%1EA3%o%20%Ho%E0%ng%20%Sa%25%"),
            "Pagapaga Island Đảo Hoàng Sa%",
        )

    def test_parse_multiple_tags_and_name_variants(self):
        line = (
            "n1 v1 dV c1 t2020-01-01T00:00:00Z i1 uuser "
            "Tname=Pagapaga%20%Island,natural=reef,"
            "name:vi=%110%%1EA3%o%20%Ho%E0%ng%20%Sa,"
            "name:en=Pagapaga%20%Island x1 y2"
        )
        tags = MODULE.parse_opl_tags(line)
        self.assertEqual(tags["name"], "Pagapaga Island")
        self.assertEqual(tags["natural"], "reef")
        self.assertEqual(tags["name:vi"], "Đảo Hoàng Sa")
        self.assertEqual(tags["name:en"], "Pagapaga Island")

    def test_inventory_counts_tagged_features_separately_from_references(self):
        lines = [
            "n1 v1 dV c1 t2020-01-01T00:00:00Z i1 uuser "
            "Tname=Pagapaga%20%Island,natural=reef,name:vi=%110%%1EA3%o%20%Ho%E0%ng%20%Sa x1 y2",
            "n2 v1 dV c1 t2020-01-01T00:00:00Z i1 uuser T x2 y2",
        ]
        output, summary = io.StringIO(), io.StringIO()
        MODULE.write_inventory(lines, output, summary)
        self.assertIn("Pagapaga Island", output.getvalue())
        self.assertIn("Đảo Hoàng Sa", output.getvalue())
        self.assertIn("pbf_objects=2", summary.getvalue())
        self.assertIn("objects_with_candidate_tags=1", summary.getvalue())
        self.assertIn("objects_with_name_tags=1", summary.getvalue())


if __name__ == "__main__":
    unittest.main()
