#!/usr/bin/env bash
set -Eeuo pipefail

ROOT="${GITHUB_WORKSPACE:-$(pwd)}"
DATA_DIR="$ROOT/benchmark-data"
LOG_DIR="$ROOT/benchmark-logs"
mkdir -p "$DATA_DIR" "$LOG_DIR"

OSM_DATE="261127"
OSM_URL="https://download.geofabrik.de/asia/vietnam-${OSM_DATE}.osm.pbf"
OSM_FILE="$DATA_DIR/vietnam-${OSM_DATE}.osm.pbf"
MBTILES_FILE="$DATA_DIR/vietnam-national-z0-14.mbtiles"
PLANETILER_IMAGE="openmaptiles/planetiler-openmaptiles@sha256:46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47"
MAX_ARTIFACT_MBTILES_BYTES=$((350 * 1024 * 1024))

{
  echo "date_utc=$(date -u +%FT%TZ)"
  echo "runner_arch=$(uname -m)"
  echo "runner_kernel=$(uname -sr)"
  echo "osmium_version=$(osmium --version)"
  echo "planetiler_image=$PLANETILER_IMAGE"
  echo "osm_source=$OSM_URL"
  echo "coverage=complete Geofabrik Vietnam PBF"
  echo "minzoom=0"
  echo "maxzoom=14"
  echo "threads=4"
  echo "java_heap=8g"
  echo "docker_memory_limit=12g"
} | tee "$LOG_DIR/benchmark-info.txt"

df -h "$ROOT" | tee "$LOG_DIR/resources-before.txt"
free -h | tee -a "$LOG_DIR/resources-before.txt"

curl --fail --location --retry 3 --retry-all-errors "$OSM_URL" --output "$OSM_FILE"
curl --fail --location --retry 3 --retry-all-errors "${OSM_URL}.md5" --output "$OSM_FILE.md5"
EXPECTED_MD5="$(awk 'NR==1 {print $1}' "$OSM_FILE.md5")"
test "${#EXPECTED_MD5}" -eq 32
printf '%s  %s\n' "$EXPECTED_MD5" "$OSM_FILE" | md5sum --check -
sha256sum "$OSM_FILE" | tee "$LOG_DIR/source-sha256.txt"
stat --printf='source_bytes=%s\n' "$OSM_FILE" | tee -a "$LOG_DIR/benchmark-info.txt"

RAW_BOUNDS="$(osmium fileinfo --extended --get=data.bbox "$OSM_FILE" | tee "$LOG_DIR/source-data-bbox.txt")"
OSM_BOUNDS="$(python3 -c 'import re,sys; v=[float(x) for x in re.findall(r"-?\d+(?:\.\d+)?",sys.argv[1])]; assert len(v)>=4, sys.argv[1]; w,s,e,n=v[:4]; assert -180<=w<e<=180 and -90<=s<n<=90, v[:4]; print(f"{w:.6f},{s:.6f},{e:.6f},{n:.6f}")' "$RAW_BOUNDS")"
echo "osm_data_bounds=$OSM_BOUNDS" | tee -a "$LOG_DIR/benchmark-info.txt"

docker pull "$PLANETILER_IMAGE" | tee "$LOG_DIR/docker-pull.txt"
df -h "$ROOT" | tee "$LOG_DIR/resources-before-planetiler.txt"
AVAILABLE_BYTES="$(df -B1 --output=avail "$ROOT" | tail -n 1 | tr -d ' ')"
if [ "$AVAILABLE_BYTES" -lt $((5 * 1024 * 1024 * 1024)) ]; then
  echo "Less than 5 GiB free disk; stop safely." | tee "$LOG_DIR/disk-preflight-failed.txt"
  exit 70
fi

START_SECONDS=$SECONDS
set +e
/usr/bin/time -v docker run --name navi-map-planetiler-z14 --memory=12g --cpus=4 \
  -v "$DATA_DIR:/data" -e JAVA_TOOL_OPTIONS="-Xms1g -Xmx8g" "$PLANETILER_IMAGE" \
  --osm-path="/data/vietnam-${OSM_DATE}.osm.pbf" \
  --output=/data/vietnam-national-z0-14.mbtiles --bounds="$OSM_BOUNDS" \
  --minzoom=0 --maxzoom=14 --threads=4 --force --download --building-merge-z13=false \
  > "$LOG_DIR/planetiler.log" 2> "$LOG_DIR/planetiler-time.txt" &
DOCKER_PID=$!
while kill -0 "$DOCKER_PID" 2>/dev/null; do
  docker stats --no-stream --format '{{.MemUsage}}|{{.MemPerc}}' navi-map-planetiler-z14 2>/dev/null >> "$LOG_DIR/docker-memory-samples.txt" || true
  df -B1 --output=used "$ROOT" 2>/dev/null | tail -n 1 >> "$LOG_DIR/disk-used-samples-bytes.txt" || true
  sleep 5
done
wait "$DOCKER_PID"
STATUS=$?
set -e
echo "planetiler_exit_code=$STATUS" | tee -a "$LOG_DIR/benchmark-info.txt"
echo "planetiler_elapsed_seconds=$((SECONDS - START_SECONDS))" | tee -a "$LOG_DIR/benchmark-info.txt"
docker rm navi-map-planetiler-z14 >/dev/null 2>&1 || true
if [ "$STATUS" -ne 0 ]; then
  rm -f "$OSM_FILE" "$OSM_FILE.md5"
  exit "$STATUS"
fi

python3 -m venv "$ROOT/.benchmark-venv"
"$ROOT/.benchmark-venv/bin/pip" install --disable-pip-version-check --only-binary=:all: "mapbox-vector-tile==2.2.0"
sed 's/ZOOMS = (10, 11)/ZOOMS = (10, 11, 12, 13, 14)/' data-pipeline/scripts/inspect-national-mbtiles.py > "$ROOT/.benchmark-venv/inspect-z14.py"
"$ROOT/.benchmark-venv/bin/python" "$ROOT/.benchmark-venv/inspect-z14.py" "$MBTILES_FILE" "$LOG_DIR/national-z14-validation.txt" | tee "$LOG_DIR/national-z14-summary.txt"

sha256sum "$MBTILES_FILE" | tee "$LOG_DIR/mbtiles-sha256.txt"
MBTILES_BYTES="$(stat --printf='%s' "$MBTILES_FILE")"
echo "mbtiles_bytes=$MBTILES_BYTES" | tee -a "$LOG_DIR/benchmark-info.txt"
if [ "$MBTILES_BYTES" -le "$MAX_ARTIFACT_MBTILES_BYTES" ]; then
  echo "mbtiles_upload=true" >> "$GITHUB_OUTPUT"
else
  echo "mbtiles_upload=false" >> "$GITHUB_OUTPUT"
fi
if [ -s "$LOG_DIR/docker-memory-samples.txt" ]; then
  cp "$LOG_DIR/docker-memory-samples.txt" "$LOG_DIR/docker-memory-samples-copy.txt"
fi
df -h "$ROOT" | tee "$LOG_DIR/disk-after.txt"
rm -f "$OSM_FILE" "$OSM_FILE.md5"
