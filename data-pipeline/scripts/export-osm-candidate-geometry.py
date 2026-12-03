#!/usr/bin/env python3
"""Export one preferred geometry per named island/reef candidate."""
import argparse
import csv
import json
import sys
from collections import Counter
from datetime import datetime, timezone


CANDIDATE_TAGS = {("place", "island"), ("place", "islet"), ("natural", "reef")}
# osmium export can emit both a way outline and its area geometry. Keep the
# area representation when available so one OSM object produces one feature.
GEOMETRY_PRIORITY = {
    "Point": 1, "MultiPoint": 2, "LineString": 3, "MultiLineString": 4,
    "Polygon": 5, "MultiPolygon": 6,
}


def load_expected(path):
    expected = {}
    with open(path, encoding="utf-8", newline="") as stream:
        for row in csv.DictReader(stream, delimiter="\t"):
            if row.get("name:vi") and any((k, row.get(k, "")) in CANDIDATE_TAGS for k in ("place", "natural")):
                expected[row["object"]] = row
    return expected


def object_key(kind, object_id):
    prefix = {"node": "n", "way": "w", "relation": "r"}.get(kind)
    if not prefix:
        raise ValueError("Unsupported OSM type: " + str(kind))
    return prefix + str(int(object_id))


def positions(value):
    if isinstance(value, (list, tuple)):
        if len(value) >= 2 and all(isinstance(x, (int, float)) for x in value[:2]):
            yield float(value[0]), float(value[1])
        else:
            for item in value:
                yield from positions(item)


def timestamp_iso(value):
    if value in (None, ""):
        return ""
    try:
        return datetime.fromtimestamp(int(value), timezone.utc).isoformat().replace("+00:00", "Z")
    except (TypeError, ValueError, OverflowError, OSError):
        return str(value)


def geometry_row(key, tags, props, geometry):
    coords = list(positions(geometry.get("coordinates")))
    if not coords:
        return None
    lons, lats = [p[0] for p in coords], [p[1] for p in coords]
    west, south, east, north = min(lons), min(lats), max(lons), max(lats)
    return {
        "object": key, "name:vi": tags.get("name:vi", ""), "name": tags.get("name", ""),
        "name:en": tags.get("name:en", ""), "place": tags.get("place", ""),
        "natural": tags.get("natural", ""), "wikidata": tags.get("wikidata", ""),
        "geometry_type": geometry.get("type", ""), "bbox_west": west, "bbox_south": south,
        "bbox_east": east, "bbox_north": north, "bbox_center_lon": (west + east) / 2,
        "bbox_center_lat": (south + north) / 2, "vertex_count": len(coords),
        "version": props.get("@version", ""), "timestamp_utc": timestamp_iso(props.get("@timestamp")),
        "changeset": props.get("@changeset", ""),
    }


def process(lines, expected, tsv_path, geojson_path, summary_path):
    selected, malformed = {}, 0
    geometry_type_variants = {}
    duplicate_records = 0
    for raw in lines:
        record = raw.strip().lstrip("\x1e").strip()
        if not record:
            continue
        try:
            feature = json.loads(record)
        except json.JSONDecodeError:
            malformed += 1
            continue
        props = feature.get("properties") or {}
        if props.get("@type") is None or props.get("@id") is None:
            continue
        try:
            key = object_key(props["@type"], props["@id"])
        except (ValueError, TypeError):
            continue
        tags = {k: v for k, v in props.items() if not k.startswith("@")}
        if key not in expected or not any((k, tags.get(k, "")) in CANDIDATE_TAGS for k in ("place", "natural")):
            continue
        geometry = feature.get("geometry") or {}
        row = geometry_row(key, tags, props, geometry)
        if row is None:
            continue
        geometry_type = geometry.get("type", "unknown")
        geometry_type_variants.setdefault(key, set()).add(geometry_type)
        current = selected.get(key)
        if current is None:
            selected[key] = (feature, row)
            continue
        duplicate_records += 1
        current_type = (current[0].get("geometry") or {}).get("type", "unknown")
        if GEOMETRY_PRIORITY.get(geometry_type, 0) > GEOMETRY_PRIORITY.get(current_type, 0):
            selected[key] = (feature, row)

    ordered_keys = sorted(selected)
    features = [selected[key][0] for key in ordered_keys]
    rows = [selected[key][1] for key in ordered_keys]
    geometry_counts = Counter(row["geometry_type"] or "unknown" for row in rows)
    missing = sorted(set(expected) - set(selected))

    fields = ["object", "name:vi", "name", "name:en", "place", "natural", "wikidata",
              "geometry_type", "bbox_west", "bbox_south", "bbox_east", "bbox_north",
              "bbox_center_lon", "bbox_center_lat", "vertex_count", "version", "timestamp_utc", "changeset"]
    with open(tsv_path, "w", encoding="utf-8", newline="") as stream:
        writer = csv.DictWriter(stream, fields, delimiter="\t", lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)
    with open(geojson_path, "w", encoding="utf-8") as stream:
        json.dump({"type": "FeatureCollection", "features": features}, stream, ensure_ascii=False, separators=(",", ":"))
        stream.write("\n")
    duplicate_objects = sorted(key for key, variants in geometry_type_variants.items() if len(variants) > 1)
    summary = {
        "expected_candidate_objects": len(expected), "exported_candidate_objects": len(selected),
        "missing_geometry_objects": missing, "missing_geometry_count": len(missing),
        "geometry_feature_count": len(features), "geometry_type_counts": dict(sorted(geometry_counts.items())),
        "duplicate_geometry_records_dropped": duplicate_records,
        "objects_with_multiple_geometry_types": duplicate_objects,
        "malformed_geojsonseq_records": malformed,
        "geometry_selection_note": "one feature per OSM object; Polygon/MultiPolygon preferred over line outline when both are emitted",
        "bbox_center_note": "bbox center is a review locator, not a geometric centroid or navigational position",
        "source_note": "OSM extract geometry/metadata, not authoritative place-name verification",
    }
    with open(summary_path, "w", encoding="utf-8") as stream:
        json.dump(summary, stream, ensure_ascii=False, indent=2)
        stream.write("\n")
    return summary


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--inventory", required=True)
    parser.add_argument("--tsv", required=True)
    parser.add_argument("--geojson", required=True)
    parser.add_argument("--summary", required=True)
    args = parser.parse_args()
    result = process(sys.stdin, load_expected(args.inventory), args.tsv, args.geojson, args.summary)
    print(json.dumps(result, ensure_ascii=False, sort_keys=True))
    if result["missing_geometry_count"]:
        print("Some named candidates have no exportable geometry; review individually.", file=sys.stderr)


if __name__ == "__main__":
    main()
