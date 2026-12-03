Trạng thái: ĐÃ BÀN GIAO — phiên 40 (2026-12-03). App đã đọc `places.db` để tìm kiếm địa danh; hai workflow Android xanh (có unit test + kiểm APK không chứa dữ liệu). PR #1/#2 đã đóng; `places.db` đã phát hành trong Release `data-latest`.

Phiên số: 40 · AI/mode: auto · Ngày: 2026-12-03
Main HEAD đầu phiên: `e5285eb`. Commit chính: `ca7c4a8` (app đọc places.db), `9009b08` (CI unit test + chặn APK nhúng places.db). Bàn giao phiên 1–35: [docs/archive/handover-sessions-1-35.md](docs/archive/handover-sessions-1-35.md). Chi tiết phiên 36–39 ở Memory.md.

## Việc đã làm (phiên 39–40)

- **Đóng PR #1/#2** theo yêu cầu chủ dự án (nội dung đã ở `main`); 6 nhánh WIP giữ nguyên.
- **Sinh + phát hành `places.db`** (phiên 39): 22.471 địa danh, 3.117.056 bytes; Release `data-latest` có `places.db`, `places-manifest.json`, `places-db-summary.json`, `places.db.sha256`. Sửa lỗi giải mã OPL `%xxxx%` (mã điểm Unicode) — trước đó tên tiếng Việt bị hỏng nên "ha noi" không khớp.
- **App đọc `places.db`** (phiên 40):
  - `PlacesQuery`: chuẩn hóa tiếng Việt (lowercase(ROOT), đ→d, NFD bỏ dấu, gộp khoảng trắng) + `buildMatchQuery` một cụm từ FTS5 an toàn; unit test JVM cho "Hà Nội", "Đà Lạt", "BẮC NINH", "Sài Gòn", "Đảo Phú Lâm" và chuỗi rỗng.
  - `PlacesIndex`: mở read-only, kiểm `schema_version` 1 + `place_count`, tìm FTS5 `ORDER BY rank DESC, name, osm_id LIMIT`, trả `osm_id`/`displayName`/`placeType`/`lat`/`lon`.
  - `PlacesDownload`: hợp đồng Release (`places-manifest.json` → `places.db`, SHA-256, khóa prefs riêng, `UNIQUE_WORK_NAME`).
  - `OfflineMbtilesDownloadWorker`: nhận tên tệp/thư mục/khóa prefs qua `inputData` để dùng lại cho `places.db` (mặc định vẫn là MBTiles → luồng cũ không đổi).
  - `MainActivity`: kiểm `places.db` lúc khởi động (SHA-256 theo prefs + `inspect`), mục **⚙ Cài đặt → Tìm kiếm địa danh** (tải 3 MB, tiến độ, lỗi, xóa), ô **Tìm địa danh** + tối đa 8 gợi ý (delay 150 ms), chạm gợi ý → ghim + camera zoom 13; source/layer `vn-selected-place` (dot + nhãn) cho cả style Online và Offline.
- CI: `:app:testDebugUnitTest` trong **Android CI** và **Android Online default + Offline download CI**; CI chặn APK chứa `places.db` hoặc `.mbtiles`.

## Kết quả (bằng chứng)

- `test-data-pipeline` run [47060355903](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47060355903): SUCCESS 15 test.
- `build-places-db.yml` run [47060429472](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47060429472) attempt 2: SUCCESS 2m38s; places.db 22.471 địa danh/3.117.056 bytes; `ha noi` → "Hà Nội", `sai gon` → "Thành phố Hồ Chí Minh"/"Sài Gòn", `bac ninh`, `da nang`, `phu quoc`, `đà lạt` đều có kết quả; tự nhất quán 5/5.
- `publish-places-db.yml` run 47071857644: SUCCESS 9s; run 47072239671: SUCCESS 6s (thêm `places-manifest.json`); đã tải manifest từ Release để kiểm.
- **Android CI** run [47073392513](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47073392513) job 144138258850: SUCCESS 2m49s (unit test PASS 30s).
- **Android Online default + Offline download CI** run [47073392345](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47073392345) job 144138257876: SUCCESS 2m45s; unit test PASS; APK có font, không có `places.db`/`.mbtiles`.
- Giới hạn: CI xanh không thay cho thử thiết bị; APK này chưa được cài trên máy.

## Đang dở

- Chưa thử trên thiết bị: gõ có dấu/không dấu, gõ sai dấu, ký tự đặc biệt, tải lỗi/mất mạng, ghim còn sau khi đổi Online↔Offline (source tạo lại nên ghim mất), tốc độ FTS trên 22.471 bản ghi.
- `places.db` chỉ có `place` (không có địa chỉ/đường); chưa có tìm theo địa chỉ.
- Hình dạng đảo Hoàng Sa/Trường Sa: chỉ nền nước + nhãn điểm.
- Phủ dữ liệu phía đông Trường Sa (bounds đến 114,64°Đ, mục tiêu 117°20'Đ).

## Việc tiếp theo (ưu tiên)

1. **Chủ dự án cài APK** của run [47073392345](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47073392345) (artifact `navi-map-online-offline-debug-apk`): Cài đặt → Tìm kiếm địa danh → Tải dữ liệu tìm kiếm (3 MB) → gõ "ha noi"/"Hà Nội"/"bac ninh" → chạm gợi ý → kiểm ghim + camera; bật chế độ máy bay để kiểm tìm kiếm offline.
2. Giữ ghim khi đổi Online↔Offline: cập nhật lại source `vn-selected-place` sau khi style sẵn sàng (dùng `selectedPlace` hiện có).
3. Ô tìm kiếm gọn hơn: ẩn gợi ý khi chạm, xóa nhanh, trạng thái "không có kết quả".
4. `places.db` phiên bản hóa theo `data_version`/`created_at`; cân nhắc tìm theo `alt_name`/`official_name` (đã có trong `search_terms`).
5. Rà giấy phép/attribution DEM trước khi làm `terrain.mbtiles`; phủ phía đông Trường Sa.

## Thao tác chủ dự án

- Không cần gửi mật khẩu/token.
- Báo ngắn gọn: gõ gì, ra gợi ý nào, ghim có đúng chỗ không, tìm kiếm khi máy bay có chạy không.

## Giai đoạn và cổng

- GĐ0: ĐẠT.
- GĐ1: gần đạt — dữ liệu z0–14 và `places.db` (22.471 địa danh) đã phát hành; **app đã đọc places.db** (tìm kiếm + ghim + camera); còn `terrain.mbtiles`, hình đảo.
- GĐ2: ĐẠT PHẦN LÕI — tải gói từ Release rồi chạy offline bằng MBTiles đã được chủ dự án xác nhận trên Android thật. Chưa làm `LocalTileServer`/`SourceResolver` theo SKILL §3.3; chưa test các lỗi biên.
- GĐ3: một phần — tải nền, Range/resume, SHA-256, giữ gói cũ, xoá gói, **search địa danh** đã có; offline-only tuyệt đối và GPS/vị trí hiện tại chưa có.
- GĐ4–GĐ6: chưa bắt đầu.

## Nhật ký 10 phiên gần nhất

- Phiên 40: app đọc `places.db` (PlacesQuery/PlacesIndex/PlacesDownload), tải + xóa trong Cài đặt, ô tìm kiếm + ghim + camera; CI unit test + chặn APK nhúng dữ liệu.
- Phiên 39: phát hành `places.db` (22.471 địa danh) + `places-manifest.json` vào Release `data-latest`.
- Phiên 38: đóng PR #1/#2; sinh `places.db` toàn quốc; sửa lỗi giải mã OPL `%xxxx%`.
- Phiên 37: chủ dự án xác nhận APK Online/Offline trên Android thật; tích hợp app vào `main`.
- Phiên 36: đối soát ba tệp, sửa workflow tải MBTiles từ Release, thêm pipeline `places.db` + test.
- Phiên 35: phát hành gói Offline `data-latest` (385,6 MB) và manifest.
- Phiên 34: app WIP mặc định Online, tải Offline từ Cài đặt, sáu nhãn đảo; CI xanh.
- Phiên 33: tinh gọn còn ba nhãn biển đảo, build APK quốc gia SUCCESS.
- Phiên 32: audit geometry 64 candidate `name:vi`, sửa exporter.
- Phiên 31: smart extract + candidate check-refs PASS.
