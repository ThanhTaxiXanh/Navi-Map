# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO
Phiên số: 5 · AI/mode: GPT-6 · Ngày: 2026-11-30
Giai đoạn: GĐ1 — Dữ liệu
Actions Android gần nhất: run #4 — SUCCESS.

## Mục tiêu phiên
Ghi nhận GĐ0 đã được chủ dự án nghiệm thu trên Android thật; khảo sát sơ bộ nguồn OSM, Planetiler và giới hạn runner để chuẩn bị benchmark.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật (chủ dự án xác nhận).
- GĐ1: ĐANG TRIỂN KHAI — mới khảo sát nguồn và công cụ; chưa tạo MBTiles.

## Đã làm
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md và kiểm tra 10 commit gần nhất.
- Đối soát xác nhận chủ dự án cài APK thành công và bản đồ hiển thị.
- Cập nhật README, Memory, Handover sang GĐ1.
- Geofabrik Vietnam PBF hiện khoảng 319 MB; public extract bỏ user name/ID/changeset metadata. Dữ liệu OSM-derived theo ODbL 1.0; phải ghi nguồn và giữ điều kiện license cho derived database.
- Planetiler OpenMapTiles profile v3.16 là release mới nhất quan sát được; README có hướng dẫn Docker và yêu cầu Java 25+ nếu build source. Code BSD, cartographic decisions CC-BY; bản đồ cần credit OpenMapTiles.org và OpenStreetMap contributors.
- Public GitHub Actions ubuntu-latest có 4 vCPU, 16 GB RAM, 14 GB SSD; standard runner miễn phí/không giới hạn cho public repo theo docs hiện tại.

## Việc chưa làm / chưa xác minh
- Chưa tải PBF vào Actions, chưa chạy Planetiler.
- Chưa đo peak RAM/disk, thời gian, MBTiles size, tile coverage.
- Chưa xác minh PBF có dữ liệu mong muốn cho Hoàng Sa, Trường Sa, Biển Đông và nhãn tiếng Việt.
- Chưa chốt profile/schema hoặc cách phân vùng.

## Việc tiếp theo
1. Đọc README và options của Planetiler v3.16, xác định phương thức chạy có thể pin version/hash ổn định.
2. Thiết kế benchmark tái lập được cho một khu vực nhỏ, giới hạn zoom và thời gian; lưu input URL, checksum, tool version, runner, RAM/disk/time/output.
3. Thêm workflow manual-only build-data-benchmark.yml, quyền tối thiểu, timeout, concurrency, không tự publish dữ liệu.
4. Chạy benchmark; nếu disk/RAM/timeout không đạt, thay đổi cách chia vùng trước khi build toàn quốc.
5. Kiểm tra MBTiles metadata/bounds/zoom/tile content, glyph tiếng Việt, attribution và vùng biển/đảo.

## Quyết định
- Chưa chốt build toàn quốc trên runner; 319 MB PBF không đủ để kết luận output MBTiles hoặc peak disk.
- Không lưu MBTiles trong Git; artifact benchmark tạm thời, thời hạn ngắn.
- Chưa dùng OpenFreeMap tiles làm dữ liệu offline.

## Nguồn khảo sát
- Geofabrik Vietnam: https://download.geofabrik.de/asia/vietnam/index.html
- Geofabrik license/technical: https://www.geofabrik.de/en/data/download.html
- Planetiler OpenMapTiles profile: https://github.com/openmaptiles/planetiler-openmaptiles
- GitHub-hosted runners: https://docs.github.com/en/actions/reference/runners/github-hosted-runners

## Việc chủ dự án cần làm
Chưa cần thao tác điện thoại trong bước benchmark. Khi có APK thử offline mới sẽ yêu cầu kiểm tra airplane mode.

## Đối soát
GĐ0 chuyển từ chờ xác nhận sang đạt dựa trên xác nhận trực tiếp của chủ dự án. GĐ1 hiện mới khảo sát nguồn; chưa có kết quả build dữ liệu.

## Nhật ký
- Phiên 2: tạo Android Compose + MapLibre online và CI.
- Phiên 3: xác minh CI build APK.
- Phiên 4: chủ dự án nghiệm thu APK trên Android; mở GĐ1.
- Phiên 5: rà soát Geofabrik, Planetiler và runner; chuẩn bị benchmark.
