# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO
Phiên số: 6 · AI/mode: GPT-6 · Ngày: 2026-11-30
Giai đoạn: GĐ1 — Dữ liệu (benchmark khu vực đầu tiên đã thành công)
Actions Android gần nhất: run #4 — SUCCESS.

## Mục tiêu phiên
Đối soát phiên trước; pin công cụ Planetiler; tạo pipeline benchmark dữ liệu Việt Nam khu vực nhỏ, an toàn và chạy thủ công; hướng dẫn chủ dự án khởi chạy từ điện thoại.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật (chủ dự án xác nhận).
- GĐ1: ĐANG TRIỂN KHAI — benchmark Bắc Giang–Bắc Ninh thành công; đã tạo MBTiles mẫu và xác minh cấu trúc/nội dung vector. Chưa kiểm thử offline trên app hoặc dữ liệu toàn quốc.

## Đã làm
- Chủ dự án xác nhận workflow benchmark đã xanh và tải artifact ZIP lên hội thoại. Đã giải nén và phân tích log, PBF vùng, MBTiles; không chỉ dựa vào trạng thái workflow.
- Kết quả: Geofabrik PBF 334.653.206 bytes; extract 16.026.600 bytes; Osmium extract 7,21 giây (max RSS 3.331.276 KiB); Planetiler exit 0, 66,32 giây theo time/69 giây theo script.
- MBTiles 716.800 bytes, 33 tiles z0–11 (z0–8 mỗi zoom 1, z9=4, z10=4, z11=16), SQLite `integrity_check=ok`, metadata name/format/minzoom/maxzoom/bounds/attribution đủ.
- Log Planetiler đếm 45.646 features; giải mã protobuf trực tiếp trong các tile thấy 4.416 features; các layer place, water, transportation, transportation_name, landcover, landuse, waterway, boundary, aeroway, aerodrome_label, mountain_peak.
- Xác minh `name:vi` có 699 lần xuất hiện; mẫu địa danh Kinh Bắc, Quế Võ, Yên Phong, Thuận Thành; tên đường tiếng Việt cũng có. Chưa xác minh font/glyph trên app.
- Docker memory sample cao nhất 1,798 GiB/12 GiB (lấy mẫu 2 giây). Runner báo 15 GiB RAM, `/dev/root` 145 GiB (85 GiB available trước, 84 GiB sau). Sampled peak root disk used 66.630.762.496 bytes; baseline ban đầu ~60 GiB, chỉ là toàn filesystem runner, không phải usage riêng tiến trình.
- Ghi nhận log data error `render_snap_fix_input=288`, `osm_multipolygon_missing_way=282` và vài lỗi multipolygon khác; job vẫn hoàn tất và MBTiles hợp lệ.
- Cập nhật `docs/data-pipeline-benchmark.md` với số liệu, checksum và giới hạn; cập nhật Memory.
- Đã đọc lại đầy đủ SKILL.md, Memory.md, HandoverDocument.md; kiểm tra 15 commit gần nhất và 10 Actions runs. Main không có thay đổi sau phiên 5; Android CI run #4 vẫn SUCCESS.
- Xác minh tag Planetiler OpenMapTiles v3.16 commit `5be22807170439320354b39ed9b390aa796a2cee`, README tại tag dùng Java 21+, Docker image AMD64 digest `sha256:46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47`.
- Tạo script `data-pipeline/scripts/benchmark-planetiler.sh`: tải Geofabrik snapshot `vietnam-261127.osm.pbf`, kiểm MD5 sidecar, ghi SHA-256; cắt bbox `105.9,21.0,106.5,21.6` bằng Osmium `complete_ways`; build MBTiles zoom 0–11; kiểm tra SQLite integrity và metadata.
- Tạo workflow `.github/workflows/build-data-benchmark.yml`: chỉ `workflow_dispatch`, runner `ubuntu-24.04`, timeout 60 phút, quyền `contents: read`, artifact retention 3 ngày; không publish.
- Tạo `docs/data-pipeline-benchmark.md` và cập nhật README với hướng dẫn chạy workflow trên điện thoại.
- Commit phiên 6: `86c5662` (bắt đầu phiên), `3d0728a` (script), `30e14c6` (workflow), `a1679c5` (tài liệu), `db1bb3e` (README), `0f25330` (Memory).
- Đọc lại đầy đủ SKILL.md, Memory.md, HandoverDocument.md; kiểm tra 15 commit gần nhất và 10 workflow runs gần nhất. Nhánh main chưa có thay đổi kể từ bàn giao phiên 5; Android CI run #4 vẫn SUCCESS.
- Xác minh lại tài liệu upstream: README profile mô tả Docker command và `--area=monaco`; Docker Hub có tag `3.16` với digest amd64 hiển thị rút gọn `46152aa9794c`; cần lấy digest đầy đủ trước khi pin. POM trên nhánh main hiện là `3.16.1-SNAPSHOT`, Java 25; không dùng main/SNAPSHOT cho benchmark.
- Tài liệu Planetiler chung nêu yêu cầu dung lượng trống khoảng 1GB + 5–10 lần kích thước PBF đầu vào; đây là lý do phải dùng extract nhỏ và đo peak disk, không dùng 319MB Việt Nam ngay trên runner 14GB.
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md và kiểm tra 10 commit gần nhất.
- Đối soát xác nhận chủ dự án cài APK thành công và bản đồ hiển thị.
- Cập nhật README, Memory, Handover sang GĐ1.
- Geofabrik Vietnam PBF hiện khoảng 319 MB; public extract bỏ user name/ID/changeset metadata. Dữ liệu OSM-derived theo ODbL 1.0; phải ghi nguồn và giữ điều kiện license cho derived database.
- Planetiler OpenMapTiles profile v3.16 là release mới nhất quan sát được; README có hướng dẫn Docker và yêu cầu Java 25+ nếu build source. Code BSD, cartographic decisions CC-BY; bản đồ cần credit OpenMapTiles.org và OpenStreetMap contributors.
- Public GitHub Actions ubuntu-latest có 4 vCPU, 16 GB RAM, 14 GB SSD; standard runner miễn phí/không giới hạn cho public repo theo docs hiện tại.

## Việc chưa làm / chưa xác minh
- Chưa benchmark vùng lớn, zoom cao hoặc toàn Việt Nam; không suy rộng tuyến tính từ vùng nhỏ.
- Chưa kiểm thử nạp MBTiles bằng MapLibre Android, chưa kiểm tra airplane mode.
- Chưa xác minh glyph/font tiếng Việt và attribution thực tế trên app; mới xác minh trường thuộc tính trong vector tile.
- Chưa xác minh độ phủ Hoàng Sa, Trường Sa, Biển Đông.
- Chưa phân tích đầy đủ các lỗi multipolygon/geometry trong log ở quy mô rộng hơn.
- Chưa xác minh PBF có dữ liệu mong muốn cho Hoàng Sa, Trường Sa, Biển Đông và nhãn tiếng Việt.
- Chưa kiểm tra glyph/style tiếng Việt và attribution hiển thị trên app.
- Chưa kết luận khả năng build toàn quốc hoặc cách phân vùng sản phẩm.

## Việc tiếp theo
1. Thêm bước kiểm thử MBTiles trên app Android/MapLibre: đóng gói tạm hoặc tải qua artifact, nạp local tile source, kiểm tra pan/zoom và airplane mode. Chỉ sau khi kiểm chứng mới kết luận offline.
2. Tạo benchmark vùng lớn hơn (ví dụ vùng Bắc Bộ hoặc các partition liên tiếp), đo runtime/RAM/disk/output theo zoom; không chạy full-country ngay.
3. Sửa/hoàn thiện đo disk peak: ghi rõ baseline và delta; theo dõi runner thực tế do cấu hình filesystem hiện tại khác thông số runner chung đã đọc.
4. Đánh giá log `osm_multipolygon_missing_way` và các `render_snap_fix_input` trên extract lớn hơn; kiểm tra tile edge/biên vùng.
5. Lên kế hoạch xác minh coverage Hoàng Sa, Trường Sa, Biển Đông và glyph tiếng Việt trên app; giữ attribution hiển thị.
6. Sau khi có nhiều benchmark, quyết định partition/zoom và cách phát hành dữ liệu; không commit MBTiles vào Git.

## Quyết định
- Chưa chốt build toàn quốc trên runner; PBF 319 MB không đủ để kết luận output MBTiles hoặc peak disk. Planetiler khuyến nghị khoảng 5–10 lần dung lượng PBF trống trên đĩa.
- Benchmark dùng snapshot Geofabrik cố định `vietnam-261127`, vùng cắt Bắc Giang–Bắc Ninh, Osmium 1.16.0-1build1 và Planetiler OpenMapTiles v3.16 Docker image pin digest.
- Workflow chỉ chạy thủ công, quyền `contents: read`, không secret, không publish; artifact ngắn hạn 3 ngày.
- Không lưu MBTiles trong Git; chưa dùng OpenFreeMap tiles làm dữ liệu offline.

## Nguồn khảo sát
- Planetiler v3.16 tag: https://github.com/openmaptiles/planetiler-openmaptiles/tree/v3.16
- Docker image digest: https://hub.docker.com/layers/openmaptiles/planetiler-openmaptiles/3.16/images/sha256-46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47
- Osmium tool Ubuntu 24.04: https://packages.ubuntu.com/noble/osmium-tool
- Benchmark spec trong repo: `docs/data-pipeline-benchmark.md`
- Geofabrik Vietnam: https://download.geofabrik.de/asia/vietnam/index.html
- Geofabrik license/technical: https://www.geofabrik.de/en/data/download.html
- Planetiler OpenMapTiles profile: https://github.com/openmaptiles/planetiler-openmaptiles
- GitHub-hosted runners: https://docs.github.com/en/actions/reference/runners/github-hosted-runners

## Việc chủ dự án cần làm
Chạy workflow **Data benchmark (manual)** theo hướng dẫn trong README từ điện thoại. Không cần gửi token/mật khẩu, không cần thao tác trên máy tính. Chưa cần kiểm tra APK/offline ở giai đoạn này.

## Đối soát
GĐ0 đạt theo xác nhận cài APK thật. GĐ1 đã chứng minh pipeline tạo MBTiles cho một vùng nhỏ và xác minh nội dung vector cơ bản. Chưa chứng minh tích hợp app/offline hoặc khả năng build toàn quốc.

## Nhật ký
- Phiên 7: chủ dự án gửi artifact benchmark xanh; phân tích ZIP/MBTiles trực tiếp; cập nhật docs và Memory. Kết quả vùng nhỏ thành công; bước tiếp theo là thử nạp MBTiles vào app và benchmark vùng lớn hơn.
- Phiên 6: pin Planetiler v3.16 và Docker digest; tạo script/workflow benchmark vùng Bắc Giang–Bắc Ninh; cập nhật hướng dẫn điện thoại. Đang chờ chủ dự án chạy workflow để có số liệu thật.
- Phiên 6: đối soát lại trạng thái; xác minh thêm Docker tag/digest và yêu cầu dung lượng Planetiler; thiết kế benchmark tiếp tục.
- Phiên 2: tạo Android Compose + MapLibre online và CI.
- Phiên 3: xác minh CI build APK.
- Phiên 4: chủ dự án nghiệm thu APK trên Android; mở GĐ1.
- Phiên 5: rà soát Geofabrik, Planetiler và runner; chuẩn bị benchmark.
