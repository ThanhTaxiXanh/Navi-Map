Trạng thái: ĐÃ BÀN GIAO — phiên 41 (2026-12-03). App đã có tìm kiếm địa danh; cần cài APK mới để xác nhận gợi ý hiện (phiên 40 báo không hiện gợi ý — đã sửa nghi vấn FTS5 + thêm hiển thị lỗi). PR #1/#2 đã đóng; `places.db` đã phát hành trong Release `data-latest`.

Phiên số: 41 · AI/mode: auto · Ngày: 2026-12-03
Main HEAD đầu phiên: `816bea0`. Commit chính: `c4c46da` (tìm bằng LIKE), `b9bfae0` (hiện lỗi tìm kiếm), `34ea04e` (bố cục ô tìm kiếm). Bàn giao phiên 1–35: [docs/archive/handover-sessions-1-35.md](docs/archive/handover-sessions-1-35.md). Chi tiết phiên 36–40 ở Memory.md.

## Việc đã làm (phiên 39–41)

- **Đóng PR #1/#2** (phiên 38) theo yêu cầu chủ dự án; 6 nhánh WIP giữ nguyên.
- **Sinh + phát hành `places.db`** (phiên 39): 22.471 địa danh, 3.117.056 bytes; Release `data-latest` có `places.db`, `places-manifest.json`, `places-db-summary.json`, `places.db.sha256`. Sửa lỗi giải mã OPL `%xxxx%` (mã điểm Unicode) — trước đó tên tiếng Việt bị hỏng.
- **App đọc `places.db`** (phiên 40): `PlacesQuery`/`PlacesIndex`/`PlacesDownload`, dùng lại worker tải, mục Cài đặt tải/xóa, ô tìm địa danh + gợi ý + ghim + camera.
- **Sửa lỗi không hiện gợi ý** (phiên 41, sau ảnh chủ dự án): `inspect()` đọc được DB (22471 địa danh) nhưng `search()` dùng `places_fts MATCH` và lỗi bị nuốt — SQLite của Android không ổn định về FTS5. Nay tìm bằng `search_terms LIKE ? ESCAPE '\'` (đã chuẩn hóa sẵn, escape `%`/`_`/`\`) rồi `ORDER BY rank DESC`; lỗi tìm kiếm hiện thẳng dưới ô ("Lỗi tìm kiếm: …"); ô tìm đặt dưới thanh ONLINE/⚙ Cài đặt để không che nút; chạm gợi ý thì ẩn bàn phím.
- CI: `:app:testDebugUnitTest` trong cả hai workflow Android; chặn APK chứa `places.db`/`.mbtiles`.

## Kết quả (bằng chứng)

- `test-data-pipeline` run 47060355903: SUCCESS 15 test.
- `build-places-db.yml` run 47060429472 attempt 2: SUCCESS 2m38s; places.db 22.471 địa danh/3.117.056 bytes; `ha noi` → "Hà Nội", `sai gon` → "Thành phố Hồ Chí Minh"/"Sài Gòn", `bac ninh`, `da nang`, `phu quoc`, `đà lạt` đều có kết quả.
- `publish-places-db.yml` run 47071857644 (9s) và run 47072239671 (6s, manifest): SUCCESS.
- **Android CI** run [47081088713](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47081088713) job 144165038478: SUCCESS 1m49s (unit test PASS).
- **Android Online default + Offline download CI** run [47081088635](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47081088635) job 144165054797: SUCCESS 1m46s (unit test PASS; APK có font, không có `places.db`/`.mbtiles`).
- Giới hạn: CI xanh không thay cho thử thiết bị; **lỗi gợi ý chưa được xác nhận là đã hết** — chưa có log/màn hình từ máy sau bản sửa phiên 41.

## Đang dở

- **Chờ xác nhận từ máy:** cài APK run `47081088635`, gõ "ha noi"/"bac ninh"/"Hà Nội" xem gợi ý có hiện; nếu không, chụp dòng "Lỗi tìm kiếm: …" (đã hiện dưới ô tìm kiếm) để biết nguyên nhân chính xác.
- Ghim bị mất khi đổi Online↔Offline (lớp `vn-selected-place` được tạo lại theo style).
- `places.db` chỉ có `place` (không có địa chỉ/đường).
- Hình dạng đảo Hoàng Sa/Trường Sa: chỉ nền nước + nhãn điểm; phủ phía đông Trường Sa (bounds đến 114,64°Đ).

## Việc tiếp theo (ưu tiên)

1. **Chủ dự án cài APK** của run [47081088635](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47081088635) (artifact `navi-map-online-offline-debug-apk`), gõ "ha noi", "bac ninh", "Hà Nội", "sai gon": báo có/không có gợi ý và (nếu không) dòng "Lỗi tìm kiếm: …".
2. Nếu vẫn lỗi: xử lý theo thông điệp (ví dụ bỏ cột `display_name` khỏi truy vấn, kiểm quyền/tệp).
3. Giữ ghim khi đổi Online↔Offline: cập nhật lại source `vn-selected-place` sau khi style sẵn sàng.
4. Ô tìm kiếm gọn hơn: ẩn gợi ý khi chạm (đã có), "không có kết quả" (đã có).
5. Rà giấy phép/attribution DEM trước khi làm `terrain.mbtiles`; phủ phía đông Trường Sa.

## Thao tác chủ dự án

- Không cần gửi mật khẩu/token.
- Báo ngắn gọn: gõ gì, có gợi ý không, nếu không thì dòng "Lỗi tìm kiếm: …" là gì.

## Giai đoạn và cổng

- GĐ0: ĐẠT.
- GĐ1: gần đạt — dữ liệu z0–14 và `places.db` (22.471 địa danh) đã phát hành; app đọc places.db + tìm kiếm + ghim + camera **đang chờ xác nhận trên máy**; còn `terrain.mbtiles`, hình đảo.
- GĐ2: ĐẠT PHẦN LÕI — tải gói từ Release rồi chạy offline bằng MBTiles đã được chủ dự án xác nhận trên Android thật (phiên 37).
- GĐ3: một phần — tải nền, Range/resume, SHA-256, giữ gói cũ, xoá gói, search địa danh đã có; offline-only tuyệt đối và GPS/vị trí hiện tại chưa có.
- GĐ4–GĐ6: chưa bắt đầu.

## Nhật ký 10 phiên gần nhất

- Phiên 41: sửa lỗi không hiện gợi ý (tìm bằng LIKE thay FTS5), hiện lỗi tìm kiếm, bố cục ô tìm kiếm.
- Phiên 40: app đọc `places.db` (PlacesQuery/PlacesIndex/PlacesDownload), tải + xóa trong Cài đặt, ô tìm kiếm + ghim + camera.
- Phiên 39: phát hành `places.db` (22.471 địa danh) + `places-manifest.json` vào Release `data-latest`.
- Phiên 38: đóng PR #1/#2; sinh `places.db` toàn quốc; sửa lỗi giải mã OPL `%xxxx%`.
- Phiên 37: chủ dự án xác nhận APK Online/Offline trên Android thật; tích hợp app vào `main`.
- Phiên 36: đối soát ba tệp, sửa workflow tải MBTiles từ Release, thêm pipeline `places.db` + test.
- Phiên 35: phát hành gói Offline `data-latest` (385,6 MB) và manifest.
- Phiên 34: app WIP mặc định Online, tải Offline từ Cài đặt, sáu nhãn đảo; CI xanh.
- Phiên 33: tinh gọn còn ba nhãn biển đảo, build APK quốc gia SUCCESS.
- Phiên 32: audit geometry 64 candidate `name:vi`, sửa exporter.
