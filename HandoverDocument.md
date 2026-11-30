# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY
Phiên số: 6 · AI/mode: GPT-6 · Ngày: 2026-11-30
Giai đoạn: GĐ1 — Dữ liệu
Actions Android gần nhất: run #4 — SUCCESS.

## Mục tiêu phiên
Đối soát phiên trước; xác minh lại cách chạy Planetiler OpenMapTiles v3.16, digest Docker, tùy chọn giới hạn vùng/zoom và thiết kế benchmark Việt Nam nhỏ có thể tái lập.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật (chủ dự án xác nhận).
- GĐ1: ĐANG TRIỂN KHAI — mới khảo sát nguồn và công cụ; chưa tạo MBTiles.

## Đã làm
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
- Chưa tải PBF vào Actions, chưa chạy Planetiler.
- Chưa đo peak RAM/disk, thời gian, MBTiles size, tile coverage.
- Chưa xác minh PBF có dữ liệu mong muốn cho Hoàng Sa, Trường Sa, Biển Đông và nhãn tiếng Việt.
- Chưa chốt profile/schema hoặc cách phân vùng.

## Việc tiếp theo
1. Lấy Docker manifest digest đầy đủ cho `openmaptiles/planetiler-openmaptiles:3.16` (linux/amd64), xác minh README tại tag v3.16 và các tham số profile.
2. Chọn nguồn PBF vùng benchmark nhỏ của Việt Nam (ưu tiên custom extract có URL/checksum ổn định hoặc cắt từ Geofabrik Vietnam bằng công cụ pin phiên bản); kiểm tra license và giới hạn địa lý.
3. Thiết kế benchmark manual-only với zoom thấp, quyền tối thiểu, timeout/concurrency; ghi input checksum, tool digest, runner, thời gian, peak RAM/disk, output MBTiles.
4. Tạo workflow `.github/workflows/build-data-benchmark.yml`, không publish, artifact tạm thời có retention ngắn.
5. Chạy benchmark; xác minh MBTiles metadata/bounds/zoom/tile content, glyph tiếng Việt, attribution và vùng biển/đảo.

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
- Phiên 6: đối soát lại trạng thái; xác minh thêm Docker tag/digest và yêu cầu dung lượng Planetiler; thiết kế benchmark tiếp tục.
- Phiên 2: tạo Android Compose + MapLibre online và CI.
- Phiên 3: xác minh CI build APK.
- Phiên 4: chủ dự án nghiệm thu APK trên Android; mở GĐ1.
- Phiên 5: rà soát Geofabrik, Planetiler và runner; chuẩn bị benchmark.
