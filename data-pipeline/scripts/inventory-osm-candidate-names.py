#!/usr/bin/env python3
"""Create a complete name/tag inventory from Osmium OPL candidate objects."""
from __future__ import annotations

import csv
import re
import sys
from collections import Counter
from urllib.parse import unquote

TAG_RE = re.compile(r"(?:^| )T([^= ]+)=([^ ]*)")
NAME_KEYS = {"name", "name:vi", "name:en", "official_name", "short_name", "alt_name", "loc_name", "old_name", "int_name"}
INTEREST_KEYS = NAME_KEYS | {"place", "natural", "geological", "reef", "atoll", "island", "wikidata", "wikipedia", "ref"}

writer = csv.writer(sys.stdout, delimiter="\t", lineterminator="\n")
writer.writerow(["object", "name", "name:vi", "name:en", "other_names", "place", "natural", "geological", "reef", "atoll", "wikidata", "wikipedia", "all_relevant_tags"])

objects = 0
named = 0
key_counts: Counter[str] = Counter()
name_counts: Counter[str] = Counter()

for line in sys.stdin:
    line = line.rstrip("\n")
    if not line:
        continue
    objects += 1
    head = line.split(" ", 1)[0]
    tags = {unquote(k): unquote(v) for k, v in TAG_RE.findall(line)}
    key_counts.update(tags.keys())
    names = {k: v for k, v in tags.items() if (k in NAME_KEYS or k.startswith("name:")) and v}
    if names:
        named += 1
        name_counts.update(names.keys())
    relevant = {k: v for k, v in tags.items() if (k in INTEREST_KEYS or k.startswith("name:"))}
    if not names and not relevant:
        continue
    other_names = {k: v for k, v in names.items() if k not in {"name", "name:vi", "name:en"}}
    writer.writerow([
        head,
        tags.get("name", ""),
        tags.get("name:vi", ""),
        tags.get("name:en", ""),
        "; ".join(f"{k}={v}" for k, v in sorted(other_names.items())),
        tags.get("place", ""),
        tags.get("natural", ""),
        tags.get("geological", ""),
        tags.get("reef", ""),
        tags.get("atoll", ""),
        tags.get("wikidata", ""),
        tags.get("wikipedia", ""),
        "; ".join(f"{k}={v}" for k, v in sorted(relevant.items())),
    ])

print(f"candidate_objects={objects}", file=sys.stderr)
print(f"objects_with_name_tags={named}", file=sys.stderr)
print("name_key_counts:", file=sys.stderr)
for key, count in sorted(name_counts.items()):
    print(f"  {key}={count}", file=sys.stderr)
print("all_tag_key_counts:", file=sys.stderr)
for key, count in sorted(key_counts.items()):
    print(f"  {key}={count}", file=sys.stderr)
