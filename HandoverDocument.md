# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO  
Phiên số: 4 · AI/mode: GPT-6 · Ngày: 2026-11-30  
Commit trước phiên: `9f3e02aab07f1063515a46ef0a475d1c6d5680ad`  
Actions: Android CI run #4 — SUCCESS; artifact debug APK tồn tại.

## Mục tiêu phiên
Ghi nhận xác nhận thử nghiệm trên Android thật và mở GĐ1 — dữ liệu bản đồ offline.

## Mục tiêu dự án
Xây dựng Navi-Map cho Việt Nam, online/offline; Android trước, iOS sau v1.0.

## Giai đoạn và cổng
- GĐ0 — Nền móng: **ĐẠT**. CI build APK debug thành công; chủ dự án xác nhận tải, cài APK thành công trên Android thật và bản đồ hiển thị.
- GĐ1 — Dữ liệu: **ĐANG BẮT ĐẦU**. Chưa có MBTiles, places DB hoặc terrain data.

## Đã làm
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; kiểm tra 10 commit gần nhất.
- Đối chiếu trạng thái cũ: tài liệu trước chưa ghi nhận kiểm thử thiết bị.
- Chủ dự án xác nhận trong hội thoại ngày 2026-11-30: đã tải APK, cài đặt thành công và bản đồ hiển thị.
- Cập nhật trạng thái dự án sang GĐ1; cập nhật README và Memory.

## Việc đang dở / chưa xác minh
- Chưa thử chế độ máy bay; chưa chứng minh offline.
- Chưa đo pan/zoom lâu, GPS, tìm kiếm, độ ổn định hoặc hiệu năng.
- Chưa benchmark Planetiler; chưa tạo dữ liệu bản đồ offline.

## Việc tiếp theo
1. Rà soát phiên bản hiện hành, license và cách lấy extract OSM Việt Nam từ Geofabrik; xác định dữ liệu biên đảo/biển.
2. Rà soát Planetiler, profile OpenMapTiles và khả năng chạy trong GitHub Actions public runner.
3. Thiết kế benchmark nhỏ có thể lặp lại; ghi input checksum, tool version, CPU/RAM/disk/thời gian/output size.
4. Chạy thử một vùng nhỏ; không build toàn quốc trước khi có số liệu.
5. Kiểm tra MBTiles metadata, bounds, zoom, tile coverage, glyph/sprite và attribution.

## Việc chủ dự án cần làm
Hiện chưa cần thao tác điện thoại. Khi có bản APK chứa dữ liệu offline, sẽ hướng dẫn bật chế độ máy bay để nghiệm thu offline.

## Quyết định đang chờ
Không có thay đổi kiến trúc. Mọi nguồn dữ liệu mới phải qua license audit trước khi phân phối.

## Đối soát
So với bàn giao phiên 3: cổng Android thật đã được chủ dự án xác nhận đạt; cập nhật GĐ0 từ chưa xác minh sang hoàn tất. Không suy rộng xác nhận này thành kiểm thử offline hoặc kiểm thử mọi chức năng.

## Nhật ký
- Phiên 2: tạo Android Compose + MapLibre online và workflow CI.
- Phiên 3: xác minh CI build APK, cập nhật hướng dẫn cài.
- Phiên 4: chủ dự án xác nhận APK cài thành công và bản đồ hiển thị; mở GĐ1.
