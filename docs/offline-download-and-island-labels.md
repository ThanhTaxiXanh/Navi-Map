# Bản đồ Online mặc định, tải Offline và nhãn đảo chính

Trạng thái: đã tích hợp vào `main` (phiên 37). Chủ dự án đã cài APK và xác nhận trên Android thật: tải gói Offline thành công, chế độ OFFLINE chạy bình thường ở nhiều mức zoom khi bật chế độ máy bay; ảnh chụp cho thấy nhãn đường tiếng Việt, nhãn Quần đảo Hoàng Sa/Trường Sa và nhãn các đảo chính.

## Hành vi

- Mặc định dùng OpenFreeMap Online. APK không chứa MBTiles và không tự tải dữ liệu.
- **Cài đặt → Tải bản đồ Offline** đọc `manifest.json` của Release `data-latest`, rồi tải qua WorkManager (foreground, cần mạng).
- Chỉ cho chuyển sang Offline khi gói đã tải xong, đúng kích thước và SHA-256 khớp manifest. Lựa chọn Online/Offline được nhớ qua lần mở sau.
- Dữ liệu lưu ở `getExternalFilesDir("maps")` (không cần quyền bộ nhớ chung): `vietnam-national.mbtiles`, `.part` khi đang tải, `.previous` khi thay thế.

## Manifest schema v1 và an toàn tải

- Chấp nhận `schema_version = 1`, `min_zoom = 0`, `max_zoom >= 14`, SHA-256 gồm 64 ký tự hex, `size_bytes > 0`.
- `download_url` phải là HTTPS tại `github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/`; nơi khác bị từ chối ở cả `MainActivity` và Worker.
- Kiểm tra dung lượng trống tối thiểu 1,2 lần kích thước gói trước khi tải.
- HTTP Range để tiếp tục từ `.part`; `Content-Range` phải khớp offset, 416 xoá `.part` rồi tải lại; 5xx và lỗi I/O được thử lại tối đa 5 lần; 4xx, sai kích thước hoặc sai SHA-256 là lỗi kết thúc.
- Thay thế gói: đổi tên gói cũ thành `.previous`, đưa `.part` vào vị trí chính, xoá `.previous` sau khi thành công; nếu lỗi thì khôi phục gói cũ.

## Release dữ liệu `data-latest`

| Asset | Dung lượng | SHA-256 |
|---|---|---|
| `vietnam-national-z0-14.mbtiles` | 385.613.824 bytes | `46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506` |
| `manifest.json` | 1.727 bytes | `c253d68f4d0e76c419f2b21dce82e07b39a018dec759b6d7e945f393aef199df` |
| `NOTICE.txt` | 595 bytes | `f76bfd3d9954425109fb108e16b718e9a04feb88daa8af85a77e0995c2c2da9f` |

Nguồn: Geofabrik Vietnam / OpenStreetMap snapshot 2026-11-27; 482.712 tiles, zoom 0–14, 16 lớp vector, `transportation_name` có `name`, `name:vi`, `name:latin`, `ref`; SQLite integrity ok; ODbL 1.0; © OpenStreetMap contributors, © OpenMapTiles.

## Nhãn đường và đảo

- Offline style vẽ `transportation_name` từ zoom 10 đến 14, ưu tiên `name:vi`, rồi `name`, `name:latin`, `ref`.
- Bổ sung lớp cho bản đồ Offline đỡ trống (phiên 42): `boundary` (viền ranh giới, z3+), `park-fill`, `building-fill` (z14+), nhãn `place` từ z3 gồm cả `country`/`state`/`province`/`region` (trước đây lọc bỏ nên zoom xa không có nhãn nào), tên `water_name` ưu tiên `name:vi` rồi `name`, và nhãn `poi` (z14+, các loại chính: shop, restaurant, hospital, school, airport, park, museum, fuel…). Style Offline vẫn gọn hơn style Online của OpenFreeMap (không có đủ lớp như housenumber, aeroway, mountain_peak).
- Ba nhãn tổng quan: Biển Đông, Quần đảo Hoàng Sa, Quần đảo Trường Sa. Sáu điểm nhãn đảo chính:

| Quần đảo | Nhãn | Kinh độ, vĩ độ |
|---|---|---|
| Hoàng Sa | Đảo Hoàng Sa | 111.601944, 16.533333 |
| Hoàng Sa | Đảo Phú Lâm | 112.333333, 16.833889 |
| Hoàng Sa | Đảo Linh Côn | 112.718333, 16.667500 |
| Trường Sa | Đảo Trường Sa | 111.931944, 8.641667 |
| Trường Sa | Đảo Song Tử Tây | 114.300000, 11.431944 |
| Trường Sa | Đảo Nam Yết | 114.366667, 10.179167 |

- Nguồn tọa độ: UBND huyện Hoàng Sa (danang.gov.vn), Sở VHTTDL Khánh Hòa (svhttdl.khanhhoa.gov.vn), Báo Chính phủ về bia chủ quyền Song Tử Tây và Nam Yết. Chỉ dùng thông tin tọa độ dạng sự kiện, không sao chép bản đồ.
- Đây là marker và nhãn, **không** phải polygon đảo, đường biên biển hay đường yêu sách. Các tile z14 tại sáu toạ độ này không có đủ polygon đảo; muốn có hình dạng đảo phải bổ sung dữ liệu mở có giấy phép rõ ràng và kiểm chứng riêng.

## Giới hạn đã biết

- Bounds `100.60679,6.21835,114.64079,23.50247` dừng ở khoảng 114,64°Đ, chưa phủ hết phía đông Trường Sa tới 117°20'Đ.
- Chưa kiểm thử riêng trên thiết bị: tải bị gián đoạn rồi tiếp tục, mạng mất giữa chừng, thiếu dung lượng, SHA-256 sai, app bị kill khi đang tải.
- Online dùng font của OpenFreeMap; nhãn Online cho sáu đảo dùng cùng toạ độ như Offline.

## CI

Workflow `Android Online default + Offline download CI` chạy khi `android/**` đổi trên `main`: kiểm tra style JSON (nguồn, sáu nhãn đảo, ba nhãn quần đảo, `road-labels` minzoom 10), tải font Noto Sans đã pin hash, build `:app:assembleDebug`, xác nhận APK có font và không chứa `.mbtiles`.
