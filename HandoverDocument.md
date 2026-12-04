Trạng thái: ĐÃ BÀN GIAO — phiên 42 (2026-12-03). Tìm kiếm địa danh đã chạy (có gợi ý); style bản đồ Offline đã được làm giàu để có nhãn và bớt trống. Hai workflow Android xanh. Cần cài APK mới để xác nhận Offline.

Phiên số: 42 · AI/mode: auto · Ngày: 2026-12-03
Main HEAD đầu phiên: `51eee78`. Commit chính: `84af64c`. Bàn giao phiên 1–35: [docs/archive/handover-sessions-1-35.md](docs/archive/handover-sessions-1-35.md). Chi tiết phiên 36–41 ở Memory.md.

## Việc đã làm (phiên 39–42)

- **Đóng PR #1/#2** (phiên 38); **sinh + phát hành `places.db`** 22.471 địa danh vào Release `data-latest` (phiên 39); **app đọc `places.db`** với ô tìm kiếm, gợi ý, ghim, camera (phiên 40).
- **Sửa lỗi không hiện gợi ý** (phiên 41): nguyên nhân nghi vấn là FTS5 của SQLite Android; nay tìm bằng `search_terms LIKE ? ESCAPE '\'` (đã chuẩn hóa, escape `%`/`_`/`\`), lỗi tìm kiếm hiện thẳng dưới ô. **Chủ dự án xác nhận đã có gợi ý.**
- **Làm giàu style Offline** (phiên 42, sau báo "Offline không có nhãn nào và thiếu rất nhiều"): kiểm MBTiles trên Release vẫn đủ 16 lớp (`place`, `poi`, `boundary`, `building`, `park`, `water_name`…) nên lỗi ở style. Đã thêm:
  - `place-labels` từ z3, gồm cả `country`/`state`/`province`/`region` (trước bị lọc bỏ → zoom xa không có nhãn), cỡ chữ theo zoom;
  - `boundary` (viền ranh giới nét đứt), `park-fill`, `building-fill` (z14+), `poi-labels` (z14+, loại chính: shop, restaurant, hospital, school, airport, park, museum, fuel…), `water_name` ưu tiên `name:vi` rồi `name`.
- Giữ nguyên dữ liệu: MBTiles 385.613.824 bytes, SHA-256 `46f51b…e506`, `places.db` 3.117.056 bytes.

## Kết quả CI (commit `84af64c`)

- **Android CI** run [47247460593](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47247460593) job 144754265303: SUCCESS 1m26s.
- **Android Online default + Offline download CI** run [47247460473](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47247460473) job 144754265224: SUCCESS 1m34s (style JSON hợp lệ — có 6 nhãn đảo, 3 nhãn quần đảo, `road-labels` minzoom 10; unit test PASS; APK có font, không có `places.db`/`.mbtiles`).

## Đang dở

- **Chờ chủ dự án kiểm trên máy** bằng APK của run `47247460473` (artifact `navi-map-online-offline-debug-apk`): bật **Dùng Offline** rồi xem ở zoom xa (z3–6) có nhãn Việt Nam/tỉnh/thành phố không, ở zoom phố (z14+) có nhãn POI và toà nhà không, ranh giới tỉnh có hiện không.
- Style Offline vẫn gọn hơn Online (chưa có housenumber, aeroway, mountain_peak, poi phụ) — nếu cần giống Online hơn thì bổ sung tiếp.
- Ghim mất khi đổi Online↔Offline; `places.db` chỉ có `place` (không có địa chỉ/đường).
- Hình dạng đảo Hoàng Sa/Trường Sa chỉ là nền nước + nhãn điểm; phủ phía đông Trường Sa (bounds đến 114,64°Đ).

## Thao tác chủ dự án

- Không cần gửi mật khẩu/token.
- Báo ngắn: nhãn ở zoom xa/phố có hiện không, còn thiếu gì nhiều không, ranh giới/POI có đúng không.

## Giai đoạn và cổng

- GĐ0: ĐẠT. GĐ1: gần đạt (dữ liệu z0–14 + places.db đã phát hành; app đọc places.db + tìm kiếm đã chạy; còn `terrain.mbtiles`, hình đảo).
- GĐ2: ĐẠT PHẦN LÕI. GĐ3: một phần (tải nền, Range/resume, SHA-256, giữ/xoá gói, search địa danh đã có). GĐ4–GĐ6: chưa.

## Nhật ký 10 phiên gần nhất

- Phiên 42: làm giàu style Offline (boundary, park, building, POI labels, place z3+ có country/state).
- Phiên 41: sửa tìm địa danh bằng LIKE thay FTS5, hiện lỗi tìm kiếm, bố cục ô tìm kiếm — chủ dự án xác nhận có gợi ý.
- Phiên 40: app đọc `places.db` (tải + xoá trong Cài đặt, ô tìm kiếm + ghim + camera).
- Phiên 39: phát hành `places.db` (22.471 địa danh) + `places-manifest.json` vào Release `data-latest`.
- Phiên 38: đóng PR #1/#2; sinh `places.db` toàn quốc; sửa lỗi giải mã OPL `%xxxx%`.
- Phiên 37: chủ dự án xác nhận APK Online/Offline trên Android thật; tích hợp app vào `main`.
- Phiên 36: đối soát ba tệp, sửa workflow tải MBTiles từ Release, thêm pipeline `places.db` + test.
- Phiên 35: phát hành gói Offline `data-latest` (385,6 MB) và manifest.
- Phiên 34: app WIP mặc định Online, tải Offline từ Cài đặt, sáu nhãn đảo; CI xanh.
- Phiên 33: tinh gọn còn ba nhãn biển đảo, build APK quốc gia SUCCESS.
