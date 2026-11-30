# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO
Phiên số: 6 · AI/mode: GPT-6 · Ngày: 2026-11-30
Giai đoạn: GĐ1 — Dữ liệu
Actions Android gần nhất: run #4 — SUCCESS.

## Mục tiêu phiên
Đối soát phiên trước; pin công cụ Planetiler; tạo pipeline benchmark dữ liệu Việt Nam khu vực nhỏ, an toàn và chạy thủ công; hướng dẫn chủ dự án khởi chạy từ điện thoại.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật (chủ dự án xác nhận).
- GĐ1: ĐANG TRIỂN KHAI — mới khảo sát nguồn và công cụ; chưa tạo MBTiles.

## Đã làm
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
- Workflow và script mới được commit; chưa chạy trên GitHub Actions. Chưa có số liệu runtime, peak RAM/disk, MBTiles size hoặc tile count.
- Chưa xác minh PBF có dữ liệu mong muốn cho Hoàng Sa, Trường Sa, Biển Đông và nhãn tiếng Việt.
- Chưa kiểm tra glyph/style tiếng Việt và attribution hiển thị trên app.
- Chưa kết luận khả năng build toàn quốc hoặc cách phân vùng sản phẩm.

## Việc tiếp theo
1. Chủ dự án chạy workflow từ điện thoại: GitHub repo → Actions → **Data benchmark (manual)** → **Run workflow** → chọn `main` → **Run workflow**. Chờ tối đa 60 phút; tải artifact `navi-map-planetiler-benchmark` (hết hạn sau 3 ngày).
2. Đọc log/artifact: kiểm tra checksum PBF, dung lượng extract, thời gian, mẫu RAM/disk, MBTiles size, SQLite integrity và metadata. Nếu lỗi, sửa workflow trước khi tiếp tục.
3. Dựa trên số liệu vùng nhỏ, đánh giá runner; không suy rộng tuyến tính ra toàn quốc.
4. Kiểm tra coverage/labels ở Hoàng Sa, Trường Sa, Biển Đông trên dữ liệu đầy đủ sau này; xác minh glyph, style và attribution.
5. Sau khi benchmark đạt, thiết kế bước build dữ liệu phân vùng/zoom có overlap và đánh giá dung lượng Release; không commit MBTiles vào Git.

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
GĐ0 chuyển từ chờ xác nhận sang đạt dựa trên xác nhận trực tiếp của chủ dự án. GĐ1 hiện mới khảo sát nguồn; chưa có kết quả build dữ liệu.

## Nhật ký
- Phiên 6: pin Planetiler v3.16 và Docker digest; tạo script/workflow benchmark vùng Bắc Giang–Bắc Ninh; cập nhật hướng dẫn điện thoại. Đang chờ chủ dự án chạy workflow để có số liệu thật.
- Phiên 6: đối soát lại trạng thái; xác minh thêm Docker tag/digest và yêu cầu dung lượng Planetiler; thiết kế benchmark tiếp tục.
- Phiên 2: tạo Android Compose + MapLibre online và CI.
- Phiên 3: xác minh CI build APK.
- Phiên 4: chủ dự án nghiệm thu APK trên Android; mở GĐ1.
- Phiên 5: rà soát Geofabrik, Planetiler và runner; chuẩn bị benchmark.
