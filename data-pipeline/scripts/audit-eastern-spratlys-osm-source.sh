#!/usr/bin/env bash
set -Eeuo pipefail

ROOT="${GITHUB_WORKSPACE:-$(pwd)}"
DATA_DIR="$ROOT/audit-data"
LOG_DIR="$ROOT/audit-logs"
mkdir -p "$DATA_DIR" "$LOG_DIR"

# Re-run the corrected OPL inventory against the pinned source snapshot.
bash -n "$ROOT/data-pipeline/scripts/audit-eastern-spratlys-osm-source.sh"
python3 -m py_compile "$ROOT/data-pipeline/scripts/inventory-osm-candidate-names.py" "$ROOT/data-pipeline/scripts/compare-osm-snapshot-overlap.py" "$ROOT/data-pipeline/scripts/export-osm-candidate-geometry.py"
python3 -m unittest discover -s "$ROOT/data-pipeline/tests" -p 'test_inventory_osm_candidate_names.py'
python3 -m unittest discover -s "$ROOT/data-pipeline/tests" -p 'test_compare_osm_snapshot_overlap.py'
python3 -m unittest discover -s "$ROOT/data-pipeline/tests" -p 'test_export_osm_candidate_geometry.py'

SNAPSHOT="261127"
SEA_URL="https://download.geofabrik.de/asia/sea/sea-${SNAPSHOT}.osm.pbf"
VN_URL="https://download.geofabrik.de/asia/vietnam/vietnam-${SNAPSHOT}.osm.pbf"
SEA_PBF="$DATA_DIR/sea-${SNAPSHOT}.osm.pbf"
VN_PBF="$DATA_DIR/vietnam-${SNAPSHOT}.osm.pbf"
REGION_PBF="$DATA_DIR/spratlys-east-${SNAPSHOT}.osm.pbf"
CANDIDATES_PBF="$DATA_DIR/spratlys-east-candidates-${SNAPSHOT}.osm.pbf"

{
  echo "date_utc=$(date -u +%FT%TZ)"
  echo "osmium_version=$(osmium --version)"
  echo "snapshot=$SNAPSHOT"
  echo "sea_source=$SEA_URL"
  echo "vietnam_source=$VN_URL"
  echo "audit_bbox=114.65,6.0,117.4,12.5"
  echo "extract_strategy=smart (default multipolygon relation completion)"
  echo "purpose=source coverage audit only; no MBTiles generated"
} | tee "$LOG_DIR/audit-info.txt"

AVAILABLE_BYTES="$(df -B1 --output=avail "$ROOT" | tail -n 1 | tr -d ' ')"
MIN_BYTES=$((8 * 1024 * 1024 * 1024))
if [ "$AVAILABLE_BYTES" -lt "$MIN_BYTES" ]; then
  echo "Insufficient disk: need at least 8 GiB free before downloading 3.4 GB SEA PBF and Vietnam PBF." | tee "$LOG_DIR/disk-preflight-failed.txt"
  exit 70
fi
df -h "$ROOT" | tee "$LOG_DIR/disk-before-download.txt"

download_and_verify() {
  local url="$1"
  local file="$2"
  # Geofabrik may return transient 502/503 responses. Retry for up to 15 minutes
  # without retrying permanent 4xx errors such as 404.
  curl --fail --location --show-error --retry 8 --retry-delay 10 \
    --retry-max-time 900 --retry-connrefused --connect-timeout 30 \
    "$url" --output "$file"
  curl --fail --location --show-error --retry 8 --retry-delay 10 \
    --retry-max-time 900 --retry-connrefused --connect-timeout 30 \
    "${url}.md5" --output "$file.md5"
  local expected
  expected="$(awk 'NR==1 {print $1}' "$file.md5")"
  test "${#expected}" -eq 32
  (cd "$(dirname "$file")" && printf '%s  %s\n' "$expected" "$(basename "$file")" | md5sum --check -)
  sha256sum "$file"
  stat --printf='%n bytes=%s\n' "$file"
}

download_and_verify "$SEA_URL" "$SEA_PBF" | tee "$LOG_DIR/sea-source-checksums.txt"
download_and_verify "$VN_URL" "$VN_PBF" | tee "$LOG_DIR/vietnam-source-checksums.txt"

osmium fileinfo --extended "$SEA_PBF" | tee "$LOG_DIR/sea-source-fileinfo.txt"
osmium fileinfo --extended "$VN_PBF" | tee "$LOG_DIR/vietnam-source-fileinfo.txt"

# This rectangle is a processing window only, not a maritime boundary or claim.
osmium extract --bbox=114.65,6.0,117.4,12.5 --strategy=smart "$SEA_PBF" \
  --output="$REGION_PBF" --verbose 2>&1 | tee "$LOG_DIR/eastern-extract.log"
osmium fileinfo --extended "$REGION_PBF" | tee "$LOG_DIR/eastern-extract-fileinfo.txt"

# Inventory island/islet/reef objects and their referenced members; this is not a legal boundary dataset.
osmium tags-filter "$REGION_PBF" \
  nwr/place=island nwr/place=islet nwr/natural=reef \
  --output="$CANDIDATES_PBF" --verbose 2>&1 | tee "$LOG_DIR/island-candidate-filter.log"
osmium fileinfo --extended "$CANDIDATES_PBF" | tee "$LOG_DIR/island-candidate-fileinfo.txt"

# Candidate features are the downstream objects of interest. Unlike unrelated
# regional relations, every referenced member of a candidate relation must exist.
CANDIDATE_RELATION_FAILURES=0
set +e
osmium check-refs --check-relations "$CANDIDATES_PBF" > "$LOG_DIR/island-candidate-check-refs.txt" 2>&1
CANDIDATE_RELATION_RC=$?
set -e
echo "island_candidate_relation_check_refs_exit=$CANDIDATE_RELATION_RC" | tee -a "$LOG_DIR/audit-info.txt"
if [ "$CANDIDATE_RELATION_RC" -ne 0 ]; then
  CANDIDATE_RELATION_FAILURES=1
  echo "island_candidate_relation_integrity=REVIEW_REQUIRED" | tee -a "$LOG_DIR/audit-info.txt"
else
  echo "island_candidate_relation_integrity=PASS" | tee -a "$LOG_DIR/audit-info.txt"
fi

# Inventory every candidate's complete set of name variants and relevant feature tags.
osmium cat --output-format=opl "$CANDIDATES_PBF" \
  | python3 data-pipeline/scripts/inventory-osm-candidate-names.py \
      > "$LOG_DIR/candidate-name-inventory.tsv" \
      2> "$LOG_DIR/candidate-name-inventory-summary.txt"

# Export geometry and stable OSM metadata for every named candidate (review pass 1). The bbox
# center is only a review locator; it is not a centroid or navigational position.
osmium export --output-format=geojsonseq \
  --attributes=type,id,version,timestamp,changeset \
  --add-unique-id=type_id "$CANDIDATES_PBF" \
  | python3 data-pipeline/scripts/export-osm-candidate-geometry.py \
      --inventory "$LOG_DIR/candidate-name-inventory.tsv" \
      --tsv "$LOG_DIR/candidate-name-geometry.tsv" \
      --geojson "$LOG_DIR/candidate-name-geometry.geojson" \
      --summary "$LOG_DIR/candidate-name-geometry-summary.json" \
      > "$LOG_DIR/candidate-name-geometry-run-summary.json"

# Keep the previous targeted-name check as a secondary, human-readable cross-check.
osmium cat --output-format=opl "$CANDIDATES_PBF" \
  | grep -Ei 'Song T|Nam Y|An Bang|Da Tay|Spratly|Truong Sa|Trường Sa|Nam Yết|Đá Tây|Song Tử' \
  > "$LOG_DIR/known-name-hits.txt" || true

# Separate the hard geometry invariant (nodes referenced by ways) from relation
# completeness. Geofabrik regional extracts can legitimately omit relation members;
# record that diagnostic, but do not misclassify the source PBF as corrupt.
WAY_REF_FAILURES=0
check_references() {
  local label="$1"
  local file="$2"
  local way_rc=0
  local relation_rc=0
  set +e
  osmium check-refs "$file" > "$LOG_DIR/${label}-way-node-check-refs.txt" 2>&1
  way_rc=$?
  osmium check-refs --check-relations "$file" > "$LOG_DIR/${label}-relation-check-refs.txt" 2>&1
  relation_rc=$?
  set -e
  echo "${label}_way_node_check_refs_exit=$way_rc" | tee -a "$LOG_DIR/audit-info.txt"
  if [ "$way_rc" -ne 0 ]; then
    WAY_REF_FAILURES=1
    echo "${label}_way_node_status=FAIL" | tee -a "$LOG_DIR/audit-info.txt"
  else
    echo "${label}_way_node_status=PASS" | tee -a "$LOG_DIR/audit-info.txt"
  fi
  echo "${label}_relation_check_refs_exit=$relation_rc" | tee -a "$LOG_DIR/audit-info.txt"
  if [ "$relation_rc" -ne 0 ]; then
    echo "${label}_relation_completeness=PARTIAL_REVIEW" | tee -a "$LOG_DIR/audit-info.txt"
  else
    echo "${label}_relation_completeness=COMPLETE" | tee -a "$LOG_DIR/audit-info.txt"
  fi
}
check_references "sea-source" "$SEA_PBF"
check_references "vietnam-source" "$VN_PBF"
check_references "eastern-region-smart-extract" "$REGION_PBF"

# Compare the Vietnam extract with the corresponding bbox cut from the SEA snapshot.
# This is a streaming ID/version/content QA only; no merged PBF is created.
SEA_VN_REGION_PBF="$DATA_DIR/sea-vietnam-overlap-${SNAPSHOT}.osm.pbf"
osmium extract --bbox=100.60,6.20,114.65,23.51 --strategy=complete_ways "$SEA_PBF" \
  --output="$SEA_VN_REGION_PBF" --verbose 2>&1 | tee "$LOG_DIR/sea-vietnam-overlap-extract.log"
osmium fileinfo --extended "$SEA_VN_REGION_PBF" | tee "$LOG_DIR/sea-vietnam-overlap-fileinfo.txt"
set +e
python3 data-pipeline/scripts/compare-osm-snapshot-overlap.py "$SEA_VN_REGION_PBF" "$VN_PBF" \
  > "$LOG_DIR/snapshot-overlap-qa.json"
COMPARE_EXIT=$?
set -e
echo "snapshot_overlap_compare_exit=$COMPARE_EXIT" | tee -a "$LOG_DIR/audit-info.txt"
df -h "$ROOT" | tee "$LOG_DIR/disk-after-audit.txt"
echo "audit_status=source_extract_inventory_and_overlap_qa_completed" | tee -a "$LOG_DIR/audit-info.txt"
echo "merge_status=not_attempted"
echo "planetiler_status=not_attempted"
echo "mbtiles_status=not_generated"
if [ "$COMPARE_EXIT" -ne 0 ]; then
  echo "snapshot_overlap_status=REVIEW_REQUIRED" | tee -a "$LOG_DIR/audit-info.txt"
  exit "$COMPARE_EXIT"
fi
echo "snapshot_overlap_status=PASS" | tee -a "$LOG_DIR/audit-info.txt"
if [ "$WAY_REF_FAILURES" -ne 0 ]; then
  echo "way_node_reference_integrity=FAIL" | tee -a "$LOG_DIR/audit-info.txt"
  exit 4
fi
echo "way_node_reference_integrity=PASS" | tee -a "$LOG_DIR/audit-info.txt"
if [ "$CANDIDATE_RELATION_FAILURES" -ne 0 ]; then
  echo "candidate_relation_integrity=REVIEW_REQUIRED" | tee -a "$LOG_DIR/audit-info.txt"
  exit 5
fi
echo "candidate_relation_integrity=PASS" | tee -a "$LOG_DIR/audit-info.txt"
echo "source_relation_completeness=DIAGNOSTIC_ONLY" | tee -a "$LOG_DIR/audit-info.txt"
