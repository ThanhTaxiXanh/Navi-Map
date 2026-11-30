#!/usr/bin/env bash
set -Eeuo pipefail

ROOT="${GITHUB_WORKSPACE:-$(pwd)}"
DATA_DIR="$ROOT/benchmark-data"
LOG_DIR="$ROOT/benchmark-logs"
mkdir -p "$DATA_DIR" "$LOG_DIR"

OSM_DATE="261127"
OSM_URL="https://download.geofabrik.de/asia/vietnam-${OSM_DATE}.osm.pbf"
OSM_MD5_URL="${OSM_URL}.md5"
OSM_FILE="$DATA_DIR/vietnam-${OSM_DATE}.osm.pbf"
REGION_FILE="$DATA_DIR/bac-giang-bac-ninh.osm.pbf"
MBTILES_FILE="$DATA_DIR/bac-giang-bac-ninh.mbtiles"
OSM_BOUNDS="105.9,21.0,106.5,21.6"
PLANETILER_IMAGE="openmaptiles/planetiler-openmaptiles@sha256:46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47"

{
  echo "date_utc=$(date -u +%FT%TZ)"
  echo "runner_os=${ImageOS:-unknown}"
  echo "runner_arch=$(uname -m)"
  echo "runner_kernel=$(uname -sr)"
  echo "osmium_version=$(osmium --version)"
  echo "planetiler_image=$PLANETILER_IMAGE"
  echo "osm_source=$OSM_URL"
  echo "osm_bounds=$OSM_BOUNDS"
  echo "minzoom=0"
  echo "maxzoom=11"
  echo "threads=4"
  echo "java_heap=4g"
} | tee "$LOG_DIR/benchmark-info.txt"

echo "== Disk and memory before download ==" | tee "$LOG_DIR/resources.txt"
df -h "$ROOT" | tee -a "$LOG_DIR/resources.txt"
free -h | tee -a "$LOG_DIR/resources.txt"

curl --fail --location --retry 3 --retry-all-errors "$OSM_URL" --output "$OSM_FILE"
curl --fail --location --retry 3 --retry-all-errors "$OSM_MD5_URL" --output "$OSM_FILE.md5"
EXPECTED_MD5="$(awk 'NR==1 {print $1}' "$OSM_FILE.md5")"
test "${#EXPECTED_MD5}" -eq 32
printf '%s  %s\n' "$EXPECTED_MD5" "$OSM_FILE" | md5sum --check -
sha256sum "$OSM_FILE" | tee "$LOG_DIR/source-sha256.txt"
stat --printf='source_bytes=%s\n' "$OSM_FILE" | tee -a "$LOG_DIR/benchmark-info.txt"

echo "== Extracting benchmark area =="
START_SECONDS=$SECONDS
/usr/bin/time -v osmium extract --bbox="$OSM_BOUNDS" --strategy=complete_ways --output="$REGION_FILE" "$OSM_FILE" 2> "$LOG_DIR/osmium-time.txt"
echo "extract_elapsed_seconds=$((SECONDS - START_SECONDS))" | tee -a "$LOG_DIR/benchmark-info.txt"
sha256sum "$REGION_FILE" | tee "$LOG_DIR/region-sha256.txt"
stat --printf='region_bytes=%s\n' "$REGION_FILE" | tee -a "$LOG_DIR/benchmark-info.txt"
osmium fileinfo -e "$REGION_FILE" > "$LOG_DIR/region-fileinfo.txt"
rm -f "$OSM_FILE" "$OSM_FILE.md5"

echo "== Pulling pinned Planetiler image =="
docker pull "$PLANETILER_IMAGE" | tee "$LOG_DIR/docker-pull.txt"

echo "== Running Planetiler benchmark =="
START_SECONDS=$SECONDS
set +e
/usr/bin/time -v docker run --name navi-map-planetiler-benchmark --memory=12g --cpus=4 \
  -v "$DATA_DIR:/data" \
  -e JAVA_TOOL_OPTIONS="-Xmx4g" \
  "$PLANETILER_IMAGE" \
  --osm-path=/data/bac-giang-bac-ninh.osm.pbf \
  --output=/data/bac-giang-bac-ninh.mbtiles \
  --bounds="$OSM_BOUNDS" \
  --minzoom=0 --maxzoom=11 --threads=4 \
  --force --download --building-merge-z13=false \
  > "$LOG_DIR/planetiler.log" 2> "$LOG_DIR/planetiler-time.txt" &
DOCKER_PID=$!
while kill -0 "$DOCKER_PID" 2>/dev/null; do
  docker stats --no-stream --format '{{.MemUsage}}|{{.MemPerc}}' navi-map-planetiler-benchmark 2>/dev/null >> "$LOG_DIR/docker-memory-samples.txt" || true
  df -B1 --output=used "$ROOT" 2>/dev/null | tail -n 1 >> "$LOG_DIR/disk-used-samples-bytes.txt" || true
  sleep 2
done
wait "$DOCKER_PID"
PLANETILER_STATUS=$?
set -e
echo "planetiler_exit_code=$PLANETILER_STATUS" | tee -a "$LOG_DIR/benchmark-info.txt"
echo "planetiler_elapsed_seconds=$((SECONDS - START_SECONDS))" | tee -a "$LOG_DIR/benchmark-info.txt"
docker rm navi-map-planetiler-benchmark >/dev/null 2>&1 || true
if [ "$PLANETILER_STATUS" -ne 0 ]; then
  echo "Planetiler failed; see planetiler.log and planetiler-time.txt" >&2
  exit "$PLANETILER_STATUS"
fi

echo "== Validating MBTiles =="
python3 - "$MBTILES_FILE" "$LOG_DIR/mbtiles-validation.txt" <<'PY'
import json, os, sqlite3, sys
path, report = sys.argv[1:3]
db = sqlite3.connect(f"file:{path}?mode=ro", uri=True)
integrity = db.execute("PRAGMA integrity_check").fetchone()[0]
metadata = dict(db.execute("SELECT name, value FROM metadata"))
tile_count = db.execute("SELECT COUNT(*) FROM tiles").fetchone()[0]
required = ["name", "format", "minzoom", "maxzoom", "bounds", "attribution"]
missing = [key for key in required if not metadata.get(key)]
with open(report, "w", encoding="utf-8") as f:
    f.write(f"integrity_check={integrity}\n")
    f.write(f"tile_count={tile_count}\n")
    f.write(json.dumps(metadata, ensure_ascii=False, sort_keys=True, indent=2) + "\n")
if integrity != "ok" or tile_count < 1 or missing:
    raise SystemExit(f"MBTiles validation failed: integrity={integrity}, tiles={tile_count}, missing_metadata={missing}")
print(f"MBTiles valid: {tile_count} tiles; metadata keys={','.join(sorted(metadata))}")
PY
sha256sum "$MBTILES_FILE" | tee "$LOG_DIR/mbtiles-sha256.txt"
stat --printf='mbtiles_bytes=%s\n' "$MBTILES_FILE" | tee -a "$LOG_DIR/benchmark-info.txt"
if [ -s "$LOG_DIR/docker-memory-samples.txt" ]; then
  echo "docker_memory_samples (used/limit | percent):" >> "$LOG_DIR/benchmark-info.txt"
  cat "$LOG_DIR/docker-memory-samples.txt" >> "$LOG_DIR/benchmark-info.txt"
fi
if [ -s "$LOG_DIR/disk-used-samples-bytes.txt" ]; then
  awk 'BEGIN{m=0} {if ($1>m) m=$1} END{printf "sampled_peak_disk_used_bytes=%.0f\n",m}' "$LOG_DIR/disk-used-samples-bytes.txt" | tee -a "$LOG_DIR/benchmark-info.txt"
fi
df -h "$ROOT" | tee "$LOG_DIR/disk-after.txt"
