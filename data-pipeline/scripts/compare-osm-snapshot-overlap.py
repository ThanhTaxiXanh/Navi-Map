#!/usr/bin/env python3
"""Stream-compare overlapping OSM extracts without merging or materializing OPL files."""
from __future__ import annotations

import argparse
import json
import subprocess
import sys
from collections import Counter
from dataclasses import dataclass
from typing import Iterable, Iterator

TYPE_ORDER = {"n": 0, "w": 1, "r": 2}


@dataclass(frozen=True)
class OplObject:
    key: tuple[int, int]
    object_id: str
    version: int
    content: tuple[str, ...]
    metadata: tuple[str, ...]


def parse_opl_object(line: str) -> OplObject:
    tokens = line.strip().split()
    if not tokens:
        raise ValueError("Empty OPL line")
    object_id = tokens[0]
    kind = object_id[0]
    if kind not in TYPE_ORDER or not object_id[1:].isdigit():
        raise ValueError(f"Invalid OPL object identifier: {object_id!r}")
    version_token = next((token for token in tokens[1:] if token.startswith("v")), None)
    if version_token is None or not version_token[1:].isdigit():
        raise ValueError(f"Missing or invalid OPL version for {object_id}")
    # Ignore OSM user name and uid: they are editor metadata, not object content.
    # Keep version, changeset, timestamp, tags, coordinates and member references.
    content = tuple(token for token in tokens[1:] if token[0] not in {"i", "u", "v", "c", "t"})
    metadata = tuple(token for token in tokens[1:] if token[0] in {"v", "c", "t"})
    return OplObject(
        key=(TYPE_ORDER[kind], int(object_id[1:])),
        object_id=object_id,
        version=int(version_token[1:]),
        content=content,
        metadata=metadata,
    )


def checked_objects(lines: Iterable[str]) -> Iterator[OplObject]:
    previous: tuple[int, int] | None = None
    for line in lines:
        if not line.strip():
            continue
        obj = parse_opl_object(line)
        if previous is not None and obj.key <= previous:
            raise ValueError(
                f"OPL stream is not strictly ordered: {obj.object_id} follows key {previous}"
            )
        previous = obj.key
        yield obj


def compare_sorted(
    left_lines: Iterable[str], right_lines: Iterable[str], sample_limit: int = 50
) -> dict[str, object]:
    left = iter(checked_objects(left_lines))
    right = iter(checked_objects(right_lines))
    a = next(left, None)
    b = next(right, None)
    counts: Counter[str] = Counter()
    samples: list[dict[str, object]] = []

    while a is not None or b is not None:
        if b is None or (a is not None and a.key < b.key):
            counts["left_only"] += 1
            a = next(left, None)
            continue
        if a is None or b.key < a.key:
            counts["right_only"] += 1
            b = next(right, None)
            continue

        counts["shared_object_ids"] += 1
        same_version = a.version == b.version
        same_content = a.content == b.content
        same_metadata = a.metadata == b.metadata
        if same_version:
            counts["same_version"] += 1
        else:
            counts["version_mismatch"] += 1
        if same_content:
            counts["same_content"] += 1
        else:
            counts["content_mismatch"] += 1
        if same_metadata:
            counts["same_metadata"] += 1
        else:
            counts["metadata_mismatch"] += 1
        if same_version and same_content and same_metadata:
            counts["exact_data_match"] += 1

        if (not same_version or not same_content or not same_metadata) and len(samples) < sample_limit:
            samples.append({
                "object": a.object_id,
                "left_version": a.version,
                "right_version": b.version,
                "same_content": same_content,
                "same_metadata": same_metadata,
            })
        a = next(left, None)
        b = next(right, None)

    return {
        "left_only": counts["left_only"],
        "right_only": counts["right_only"],
        "shared_object_ids": counts["shared_object_ids"],
        "same_version": counts["same_version"],
        "version_mismatch": counts["version_mismatch"],
        "same_content": counts["same_content"],
        "content_mismatch": counts["content_mismatch"],
        "same_metadata": counts["same_metadata"],
        "metadata_mismatch": counts["metadata_mismatch"],
        "exact_data_match": counts["exact_data_match"],
        "mismatch_samples": samples,
        "qa_status": (
            "PASS"
            if (
                counts["version_mismatch"] == 0
                and counts["content_mismatch"] == 0
                and counts["metadata_mismatch"] == 0
                and counts["right_only"] == 0
            )
            else "REVIEW_REQUIRED"
        ),
    }


def osmium_lines(path: str) -> tuple[subprocess.Popen[str], Iterator[str]]:
    process = subprocess.Popen(
        ["osmium", "cat", "--output-format=opl", path],
        stdout=subprocess.PIPE,
        stderr=subprocess.DEVNULL,
        text=True,
        encoding="utf-8",
        errors="replace",
        bufsize=1,
    )
    assert process.stdout is not None
    return process, iter(process.stdout)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("left_pbf", help="Regional extract cut from SEA snapshot")
    parser.add_argument("right_pbf", help="Vietnam Geofabrik snapshot")
    args = parser.parse_args()

    left_process, left_lines = osmium_lines(args.left_pbf)
    right_process, right_lines = osmium_lines(args.right_pbf)
    try:
        result = compare_sorted(left_lines, right_lines)
        left_rc = left_process.wait()
        right_rc = right_process.wait()
        if left_rc != 0 or right_rc != 0:
            raise RuntimeError(f"osmium cat failed: left={left_rc}, right={right_rc}")
    except Exception:
        left_process.terminate()
        right_process.terminate()
        left_process.wait()
        right_process.wait()
        raise

    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 0 if result["qa_status"] == "PASS" else 2


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as exc:
        print(f"snapshot_compare_error={exc}", file=sys.stderr)
        raise SystemExit(1)
