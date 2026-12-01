#!/usr/bin/env python3
"""Inspect OpenMapTiles labels around Hoang Sa, Truong Sa and Bien Dong."""
import gzip
import json
import math
import sqlite3
import sys
from pathlib import Path
from mapbox_vector_tile import decode

path = Path(sys.argv[1])
db = sqlite3.connect(f"file:{path}?mode=ro", uri=True)
metadata = dict(db.execute("SELECT name, value FROM metadata"))
print("MBTILES_BOUNDS=" + str(metadata.get("bounds")))
print("MBTILES_ZOOM=" + str(metadata.get("minzoom")) + ".." + str(metadata.get("maxzoom")))
print("MBTILES_ATTRIBUTION=" + str(metadata.get("attribution")))

targets = {
    "Hoang Sa": (112.0, 16.5),
    "Hoang Sa label anchor": (112.035, 16.417),
    "Truong Sa": (114.0, 9.5),
    "Truong Sa label anchor": (114.4167, 9.4167),
    "Bien Dong label anchor": (110.0004, 13.5),
    "Bien Dong west": (112.8, 14.0),
    "Bien Dong east": (114.2, 14.0),
    "Bien Dong beyond current east bound": (115.2, 14.0),
}
wanted_layers = {"water_name", "place", "poi", "mountain_peak", "water"}
seen = set()

def tile_xy(lon, lat, zoom):
    n = 1 << zoom
    x = int((lon + 180.0) / 360.0 * n)
    lat = max(-85.05112878, min(85.05112878, lat))
    y = int((1.0 - math.asinh(math.tan(math.radians(lat))) / math.pi) / 2.0 * n)
    return x, y

for target, (lon, lat) in targets.items():
    print(f"\nTARGET={target} lon={lon} lat={lat}")
    for zoom in (5, 6, 7, 8, 9, 10):
        cx, cy = tile_xy(lon, lat, zoom)
        n = 1 << zoom
        hits = 0
        for dx in range(-2, 3):
            for dy in range(-2, 3):
                x, y = cx + dx, cy + dy
                if not (0 <= x < n and 0 <= y < n):
                    continue
                row = db.execute(
                    "SELECT tile_data FROM tiles WHERE zoom_level=? AND tile_column=? AND tile_row=?",
                    (zoom, x, n - 1 - y),
                ).fetchone()
                if row is None:
                    continue
                hits += 1
                blob = bytes(row[0])
                if blob[:2] == b"\x1f\x8b":
                    blob = gzip.decompress(blob)
                tile = decode(blob)
                for layer_name, layer in tile.items():
                    if layer_name not in wanted_layers:
                        continue
                    for feature in layer.get("features", []):
                        props = feature.get("properties") or {}
                        names = {k: props[k] for k in ("name:vi", "name", "name:latin", "class", "subclass", "kind", "rank", "ref") if props.get(k) is not None}
                        if not names:
                            continue
                        signature = (target, zoom, layer_name, json.dumps(names, ensure_ascii=False, sort_keys=True))
                        if signature in seen:
                            continue
                        seen.add(signature)
                        print("FEATURE " + json.dumps({
                            "zoom": zoom,
                            "layer": layer_name,
                            "properties": names,
                            "geometry_type": feature.get("geometry", {}).get("type"),
                        }, ensure_ascii=False, sort_keys=True))
        print(f"ZOOM={zoom} nearby_tiles_present={hits}/25")
db.close()
