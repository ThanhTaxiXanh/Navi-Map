#!/usr/bin/env bash
set -Eeuo pipefail

ROOT="$GITHUB_WORKSPACE"
DATA_DIR="$ROOT/benchmark-data"
LOG_DIR="$ROOT/benchmark-logs"
mkdir -p "$DATA_DIR" "$LOG_DIR"

OSM_DATE="261127"
OSM_URL="https://download.geofabrik.de/asia/vietnam-${OSM_DATE}.osm.pbf"
OSM_MD5_URL="${OSM_URL}.md5"
OSM_FILE="$DATA_DIR/vietnam-${OSM_DATE}.osm.pbf"
MBTILES_FILE="$DATA_DIR/vietnam-national-z0-11.mbtiles"
PLANETILER_IMAGE="openmaptiles/planetiler-openmaptiles@sha256:46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47"
MAX_ARTIFACT_MBTILES_BYTES=$((350 * 1024 * 1024))

{
  echo "date_utc=$(date -u +%FT%TZ)"
  echo "runner_os=${ImageOS:-unknown}"
  echo "runner_arch=$(uname -m)"
  echo "runner_kernel=$(uname -sr)"
  echo "osmium_version=$(osmium --version)"
  echo "planetiler_image=$PLANETILER_IMAGE"
  echo "osm_source=$OSM_URL"
  echo "coverage=full Geofabrik Vietnam extract; no regional osmium clipping"
  echo "minzoom=0"
  echo "maxzoom=11"
  echo "threads=4"
  echo "java_heap=8g"
  echo "docker_memory_limit=12g"
} | tee "$LOG_DIR/benchmark-info.txt"

echo "== Runner resources before download ==" | tee "$LOG_DIR/resources-before.txt"
df -h "$ROOT" | tee -a "$LOG_DIR/resources-before.txt"
free -h | tee -a "$LOG_DIR/resources-before.txt"

echo "== Downloading fixed Vietnam PBF snapshot =="
curl --fail --location --retry 3 --retry-all-errors "$OSM_URL" --output "$OSM_FILE"
curl --fail --location --retry 3 --retry-all-errors "$OSM_MD5_URL" --output "$OSM_FILE.md5"
EXPECTED_MD5="$(awk 'NR==1 {print $1}' "$OSM_FILE.md5")"
test "${#EXPECTED_MD5}" -eq 32
printf '%s  %s\n' "$EXPECTED_MD5" "$OSM_FILE" | md5sum --check -
sha256sum "$OSM_FILE" | tee "$LOG_DIR/source-sha256.txt"
stat --printf='source_bytes=%s\n' "$OSM_FILE" | tee -a "$LOG_DIR/benchmark-info.txt"

echo "== Reading actual PBF data bounds =="
RAW_BOUNDS="$(osmium fileinfo --extended --get=data.bbox "$OSM_FILE" | tee "$LOG_DIR/source-data-bbox.txt")"
OSM_BOUNDS="$(python3 -c 'import re,sys; v=[float(x) for x in re.findall(r"-?\d+(?:\.\d+)?",sys.argv[1])]; assert len(v)>=4, f"Cannot parse PBF bbox: {sys.argv[1]}"; w,s,e,n=v[:4]; assert -180<=w<e<=180 and -90<=s<n<=90, f"Invalid PBF bbox: {v[:4]}"; cities=[(106.1946,21.2731),(106.0763,21.1861),(105.8342,21.0278),(108.2022,16.0544),(106.6297,10.8231)]; assert all(w<=x<=e and s<=y<=n for x,y in cities), f"PBF bbox does not cover all QA cities: {v[:4]}"; print(f"{w:.6f},{s:.6f},{e:.6f},{n:.6f}")' "$RAW_BOUNDS")"
echo "osm_data_bounds=$OSM_BOUNDS" | tee -a "$LOG_DIR/benchmark-info.txt"

echo "== Pulling pinned Planetiler image =="
docker pull "$PLANETILER_IMAGE" | tee "$LOG_DIR/docker-pull.txt"

echo "== Disk preflight after source and image download =="
df -h "$ROOT" | tee "$LOG_DIR/resources-before-planetiler.txt"
AVAILABLE_BYTES="$(df -B1 --output=avail "$ROOT" | tail -n 1 | tr -d ' ')"
if [ "$AVAILABLE_BYTES" -lt $((5 * 1024 * 1024 * 1024)) ]; then
  echo "Less than 5 GiB free disk remains before Planetiler; stopping safely." | tee "$LOG_DIR/disk-preflight-failed.txt"
  exit 70
fi

echo "== Running Planetiler against the complete Vietnam PBF (zoom 0-11) =="
START_SECONDS=$SECONDS
set +e
/usr/bin/time -v docker run --name navi-map-planetiler-national --memory=12g --cpus=4 \
  -v "$DATA_DIR:/data" \
  -e JAVA_TOOL_OPTIONS="-Xms1g -Xmx8g" \
  "$PLANETILER_IMAGE" \
  --osm-path=/data/vietnam-${OSM_DATE}.osm.pbf \
  --output=/data/vietnam-national-z0-11.mbtiles \
  --bounds="$OSM_BOUNDS" \
  --minzoom=0 --maxzoom=11 --threads=4 \
  --force --download --building-merge-z13=false \
  > "$LOG_DIR/planetiler.log" 2> "$LOG_DIR/planetiler-time.txt" &
DOCKER_PID=$!
while kill -0 "$DOCKER_PID" 2>/dev/null; do
  docker stats --no-stream --format '{{.MemUsage}}|{{.MemPerc}}' navi-map-planetiler-national 2>/dev/null >> "$LOG_DIR/docker-memory-samples.txt" || true
  df -B1 --output=used "$ROOT" 2>/dev/null | tail -n 1 >> "$LOG_DIR/disk-used-samples-bytes.txt" || true
  sleep 5
done
wait "$DOCKER_PID"
PLANETILER_STATUS=$?
set -e
echo "planetiler_exit_code=$PLANETILER_STATUS" | tee -a "$LOG_DIR/benchmark-info.txt"
echo "planetiler_elapsed_seconds=$((SECONDS - START_SECONDS))" | tee -a "$LOG_DIR/benchmark-info.txt"
docker rm navi-map-planetiler-national >/dev/null 2>&1 || true
if [ "$PLANETILER_STATUS" -ne 0 ]; then
  echo "Planetiler failed; inspect planetiler.log, planetiler-time.txt and resource samples." >&2
  exit "$PLANETILER_STATUS"
fi

rm -f "$OSM_FILE" "$OSM_FILE.md5"

echo "== Installing pinned vector tile decoder =="
python3 -m venv "$ROOT/.benchmark-venv"
"$ROOT/.benchmark-venv/bin/pip" install --disable-pip-version-check --only-binary=:all: "mapbox-vector-tile==2.2.0"

echo "== Validating MBTiles and checking road-name layers in major cities =="
"$ROOT/.benchmark-venv/bin/python" data-pipeline/scripts/inspect-national-mbtiles.py "$MBTILES_FILE" "$LOG_DIR/national-mbtiles-validation.txt" | tee "$LOG_DIR/national-mbtiles-summary.txt"

sha256sum "$MBTILES_FILE" | tee "$LOG_DIR/mbtiles-sha256.txt"
MBTILES_BYTES="$(stat --printf='%s' "$MBTILES_FILE")"
echo "mbtiles_bytes=$MBTILES_BYTES" | tee -a "$LOG_DIR/benchmark-info.txt"
if [ "$MBTILES_BYTES" -le "$MAX_ARTIFACT_MBTILES_BYTES" ]; then
  echo "mbtiles_upload=true" >> "$GITHUB_OUTPUT"
  echo "MBTiles is within the 350 MiB artifact safety threshold."
else
  echo "mbtiles_upload=false" >> "$GITHUB_OUTPUT"
  echo "MBTiles exceeds 350 MiB; upload diagnostics only to avoid consuming the repository artifact quota."
fi

if [ -s "$LOG_DIR/docker-memory-samples.txt" ]; then
  awk -F'|' 'BEGIN{m=0} {split($1, a, /[[:space:]]+/); v=a[1]; unit=a[1]; sub(/[^0-9.].*$/, "", v); sub(/^[0-9.]+/, "", unit); if (unit == "GiB") g=v+0; else if (unit == "MiB") g=(v+0)/1024; else if (unit == "KiB") g=(v+0)/1048576; else g=0; if (g>m) m=g} END{printf "docker_memory_sample_max_gib=%.3f\\n",m}' "$LOG_DIR/docker-memory-samples.txt" | tee -a "$LOG_DIR/benchmark-info.txt"
fi
if [ -s "$LOG_DIR/disk-used-samples-bytes.txt" ]; then
  awk 'BEGIN{m=0} {if ($1>m) m=$1} END{printf "sampled_peak_disk_used_bytes=%.0f\n",m}' "$LOG_DIR/disk-used-samples-bytes.txt" | tee -a "$LOG_DIR/benchmark-info.txt"
fi
df -h "$ROOT" | tee "$LOG_DIR/disk-after.txt"
