#!/usr/bin/env python3
"""Validate national MBTiles and sample transportation_name features by city/zoom."""
import gzip
import json
import math
import sqlite3
import sys
from pathlib import Path
from mapbox_vector_tile import decode

mbtiles = Path(sys.argv[1])
report = Path(sys.argv[2])
cities = {
    "Bac Giang": (106.1946, 21.2731),
    "Bac Ninh": (106.0763, 21.1861),
    "Ha Noi": (105.8342, 21.0278),
    "Da Nang": (108.2022, 16.0544),
    "Ho Chi Minh City": (106.6297, 10.8231),
}
zooms = (10, 11, 12, 13, 14)

def tile_xy(lon, lat, zoom):
    n = 1 << zoom
    x = int((lon + 180.0) / 360.0 * n)
    y = int((1.0 - math.asinh(math.tan(math.radians(lat))) / math.pi) / 2.0 * n)
    return max(0, min(n - 1, x)), max(0, min(n - 1, y))

def decode_tile(blob):
    data = bytes(blob)
    if data[:2] == b"\\x1f\\x8b":
        data = gzip.decompress(data)
    return decode(data)

db = sqlite3.connect(f"file:{mbtiles}?mode=ro", uri=True)
integrity = db.execute("PRAGMA integrity_check").fetchone()[0]
metadata = dict(db.execute("SELECT name, value FROM metadata"))
tile_count = db.execute("SELECT COUNT(*) FROM tiles").fetchone()[0]
zoom_rows = db.execute("SELECT zoom_level, COUNT(*) FROM tiles GROUP BY zoom_level ORDER BY zoom_level").fetchall()
required = ("name", "format", "minzoom", "maxzoom", "bounds", "attribution")
missing = [key for key in required if not metadata.get(key)]
if integrity != "ok" or tile_count < 1 or missing:
    raise SystemExit(f"MBTiles invalid: integrity={integrity}, tiles={tile_count}, missing={missing}")
try:
    tilejson = json.loads(metadata.get("json", "{}"))
except json.JSONDecodeError:
    tilejson = {}
layer_names = [layer.get("id", "") for layer in tilejson.get("vector_layers", [])]
lines = [
    f"mbtiles_file={mbtiles.name}",
    f"mbtiles_bytes={mbtiles.stat().st_size}",
    f"sqlite_integrity_check={integrity}",
    f"tile_count={tile_count}",
    f"minzoom={metadata.get('minzoom')}",
    f"maxzoom={metadata.get('maxzoom')}",
    f"bounds={metadata.get('bounds')}",
    f"attribution={metadata.get('attribution')}",
    "zoom_tile_counts=" + json.dumps({str(z): n for z, n in zoom_rows}),
    "vector_layers=" + ",".join(layer_names),
]
for city, (lon, lat) in cities.items():
    for zoom in zooms:
        cx, cy = tile_xy(lon, lat, zoom)
        n = 1 << zoom
        present = road_tiles = road_features = named_features = 0
        samples = []
        errors = 0
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                x, y = cx + dx, cy + dy
                if not (0 <= x < n and 0 <= y < n):
                    continue
                row = db.execute(
                    "SELECT tile_data FROM tiles WHERE zoom_level=? AND tile_column=? AND tile_row=?",
                    (zoom, x, n - 1 - y),
                ).fetchone()
                if row is None:
                    continue
                present += 1
                try:
                    layer = decode_tile(row[0]).get("transportation_name")
                except Exception:
                    errors += 1
                    continue
                if not layer:
                    continue
                road_tiles += 1
                for feature in layer.get("features", []):
                    road_features += 1
                    props = feature.get("properties") or {}
                    name = next((props.get(k) for k in ("name:vi", "name", "name:latin", "ref") if props.get(k)), None)
                    if name:
                        named_features += 1
                        if len(samples) < 8:
                            samples.append(str(name))
        lines.append(
            f"{city} z{zoom}: tiles={present}/9 road_tiles={road_tiles} "
            f"road_features={road_features} named_features={named_features} "
            f"name_samples={json.dumps(samples, ensure_ascii=False)} decode_errors={errors}"
        )
report.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("\n".join(lines))
db.close()
