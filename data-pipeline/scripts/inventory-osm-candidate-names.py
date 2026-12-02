#!/usr/bin/env python3
"""Create a complete name/tag inventory from Osmium OPL candidate objects."""
from __future__ import annotations

import csv
import re
import sys
from collections import Counter
from typing import Iterable, TextIO

# OPL tags are comma-separated in one T field; %HEX% escapes Unicode code points, not URL bytes.
OPL_ESCAPE_RE = re.compile(r"%([0-9A-Fa-f]{1,6})%")
NAME_KEYS = {
    "name", "name:vi", "name:en", "official_name", "short_name",
    "alt_name", "loc_name", "old_name", "int_name",
}
INTEREST_KEYS = NAME_KEYS | {
    "place", "natural", "geological", "reef", "atoll", "island",
    "wikidata", "wikipedia", "ref",
}
CANDIDATE_TAGS = {("place", "island"), ("place", "islet"), ("natural", "reef")}
CSV_HEADER = [
    "object", "name", "name:vi", "name:en", "other_names", "place",
    "natural", "geological", "reef", "atoll", "wikidata", "wikipedia",
    "all_relevant_tags",
]


def decode_opl_text(value: str) -> str:
    """Decode OPL %HEX% Unicode code-point escapes without URL-decoding."""
    return OPL_ESCAPE_RE.sub(lambda match: chr(int(match.group(1), 16)), value)


def parse_opl_tags(line: str) -> dict[str, str]:
    """Parse the single OPL T field; commas and equals inside values are escaped."""
    tag_field = next((token[1:] for token in line.split() if token.startswith("T")), "")
    if not tag_field:
        return {}
    tags: dict[str, str] = {}
    for item in tag_field.split(","):
        key, separator, value = item.partition("=")
        if not separator:
            raise ValueError(f"Malformed OPL tag item: {item!r}")
        tags[decode_opl_text(key)] = decode_opl_text(value)
    return tags


def write_inventory(lines: Iterable[str], output: TextIO, summary: TextIO) -> None:
    writer = csv.writer(output, delimiter="\t", lineterminator="\n")
    writer.writerow(CSV_HEADER)

    pbf_objects = 0
    candidate_tagged = 0
    named = 0
    key_counts: Counter[str] = Counter()
    name_counts: Counter[str] = Counter()

    for raw_line in lines:
        line = raw_line.rstrip("\n")
        if not line:
            continue
        pbf_objects += 1
        object_id = line.split(" ", 1)[0]
        tags = parse_opl_tags(line)
        key_counts.update(tags.keys())

        if any((key, value) in CANDIDATE_TAGS for key, value in tags.items()):
            candidate_tagged += 1

        names = {
            key: value for key, value in tags.items()
            if (key in NAME_KEYS or key.startswith("name:")) and value
        }
        if names:
            named += 1
            name_counts.update(names.keys())

        relevant = {
            key: value for key, value in tags.items()
            if key in INTEREST_KEYS or key.startswith("name:")
        }
        if not names and not relevant:
            continue

        other_names = {
            key: value for key, value in names.items()
            if key not in {"name", "name:vi", "name:en"}
        }
        writer.writerow([
            object_id,
            tags.get("name", ""),
            tags.get("name:vi", ""),
            tags.get("name:en", ""),
            "; ".join(f"{key}={value}" for key, value in sorted(other_names.items())),
            tags.get("place", ""),
            tags.get("natural", ""),
            tags.get("geological", ""),
            tags.get("reef", ""),
            tags.get("atoll", ""),
            tags.get("wikidata", ""),
            tags.get("wikipedia", ""),
            "; ".join(f"{key}={value}" for key, value in sorted(relevant.items())),
        ])

    print(f"pbf_objects={pbf_objects}", file=summary)
    print(f"objects_with_candidate_tags={candidate_tagged}", file=summary)
    print(f"objects_with_name_tags={named}", file=summary)
    print("name_key_counts:", file=summary)
    for key, count in sorted(name_counts.items()):
        print(f"  {key}={count}", file=summary)
    print("all_tag_key_counts:", file=summary)
    for key, count in sorted(key_counts.items()):
        print(f"  {key}={count}", file=summary)


def main() -> None:
    write_inventory(sys.stdin, sys.stdout, sys.stderr)


if __name__ == "__main__":
    main()
