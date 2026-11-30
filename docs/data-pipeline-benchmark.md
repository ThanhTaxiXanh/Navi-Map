# Benchmark Planetiler — GĐ1

## Mục đích
Đo khả năng tạo MBTiles bằng Planetiler OpenMapTiles trên GitHub-hosted runner trước khi cân nhắc build dữ liệu diện rộng. Workflow chỉ chạy thủ công (`workflow_dispatch`), không tự động chạy theo push và không publish Release.

## Cấu hình benchmark hiện tại
- Runner: `ubuntu-24.04` (GitHub-hosted standard runner).
- Nguồn: Geofabrik Vietnam snapshot `vietnam-261127.osm.pbf`, URL `https://download.geofabrik.de/asia/vietnam-261127.osm.pbf`; kiểm tra MD5 bằng sidecar cùng tên `.md5`, đồng thời tự ghi SHA-256.
- Dữ liệu nguồn OSM theo ODbL 1.0; Geofabrik public extract không chứa user name, user ID và changeset ID.
- Công cụ cắt vùng: `osmium-tool` Ubuntu package `1.16.0-1build1`.
- Vùng thử: bounding box `105.9,21.0,106.5,21.6` (W,S,E,N), khu vực Bắc Giang–Bắc Ninh. Extract dùng strategy `complete_ways` để giữ các way giao cắt ranh giới.
- Profile: Planetiler OpenMapTiles `v3.16`; Git tag commit `5be22807170439320354b39ed9b390aa796a2cee`.
- Docker image pin theo manifest digest Linux AMD64: `openmaptiles/planetiler-openmaptiles@sha256:46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47`.
- Planetiler: zoom 0–11, 4 threads, JVM heap 4 GiB, container memory limit 12 GiB.
- Output: `benchmark-data/bac-giang-bac-ninh.mbtiles`; artifact chỉ giữ 3 ngày.

## Số liệu được lưu
- Thông tin runner, phiên bản Osmium, image digest, URL PBF, bounds, zoom và cấu hình JVM.
- MD5 kiểm tra nguồn, SHA-256 của PBF nguồn, PBF vùng và MBTiles.
- Thời gian cắt vùng và thời gian Planetiler; log `/usr/bin/time -v`.
- Dung lượng nguồn, extract và MBTiles; free disk/RAM trước chạy; mẫu Docker memory và disk usage trong khi chạy.
- `osmium fileinfo -e`; kiểm tra `PRAGMA integrity_check`, số tile và metadata MBTiles (`name`, `format`, `minzoom`, `maxzoom`, `bounds`, `attribution`).

Peak RAM/disk từ mẫu quan sát theo chu kỳ 2 giây là số gần đúng, không phải số đo peak kernel chính xác. Không dùng số đo benchmark vùng nhỏ để suy ra tuyến tính dung lượng hoặc thời gian toàn quốc.

## Cách chạy bằng điện thoại
1. Mở repository GitHub và chọn tab **Actions**.
2. Chọn workflow **Data benchmark (manual)**.
3. Chạm **Run workflow**, chọn nhánh `main`, rồi xác nhận **Run workflow**.
4. Chờ job hoàn tất. Nếu thất bại, mở log job; artifact log vẫn được tải lên nếu có.
5. Trong run hoàn tất, tải artifact **navi-map-planetiler-benchmark**. Artifact tự hết hạn sau 3 ngày.

Không cần sửa mã hoặc cung cấp token. Workflow chỉ có quyền `contents: read`, không có secret và không ghi dữ liệu vào Git.

## Giới hạn và việc chưa được chứng minh
- Workflow/script mới được commit, chưa chạy trên GitHub Actions. Chưa có số liệu RAM, disk, runtime hay kích thước MBTiles.
- Vùng benchmark chỉ kiểm tra đường ống dữ liệu và tính hợp lệ MBTiles; không đại diện cho độ phủ toàn Việt Nam, Hoàng Sa, Trường Sa hoặc nhãn Biển Đông.
- Cần kiểm tra style/glyph tiếng Việt và attribution hiển thị trên ứng dụng sau khi có dữ liệu.
- Geofabrik snapshot cố định giúp lặp lại cùng input trong thời gian file còn lưu; MD5 sidecar được kiểm tra và SHA-256 được ghi vào artifact.

## Nguồn
- Geofabrik Vietnam: https://download.geofabrik.de/asia/vietnam/index.html
- Geofabrik license: https://www.geofabrik.de/en/data/download.html
- Planetiler OpenMapTiles v3.16: https://github.com/openmaptiles/planetiler-openmaptiles/tree/v3.16
- Docker image manifest: https://hub.docker.com/layers/openmaptiles/planetiler-openmaptiles/3.16/images/sha256-46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47
- Planetiler resource guidance: https://github.com/onthegomap/planetiler/blob/main/README.md
- Osmium tool package: https://packages.ubuntu.com/noble/osmium-tool
