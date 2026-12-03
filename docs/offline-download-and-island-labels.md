# Bản đồ Online mặc định, tải Offline và nhãn đảo chính

## Quyết định giao diện và nguồn dữ liệu

- Lần mở đầu và mọi lần mở khi chưa chọn Offline: dùng OpenFreeMap Online.
- Người dùng chủ động vào **Cài đặt → Tải bản đồ Offline**. Không nhúng MBTiles vào APK, không tự tải khi cài ứng dụng.
- Chỉ cho phép chuyển sang Offline sau khi gói tải xong, kích thước đúng và SHA-256 khớp manifest.
- Dữ liệu được lưu trong thư mục app-specific getExternalFilesDir("maps"); không cần quyền truy cập bộ nhớ dùng chung.
- WorkManager chạy tải nền và hiển thị thông báo. Tệp tải tạm có hậu tố .part; gói đang dùng được giữ lại cho đến khi gói mới qua kiểm tra và thay thế nguyên tử.
- Manifest và MBTiles sản phẩm dự kiến là hai asset của GitHub Release tag data-latest. URL manifest cố định:
  https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/manifest.json
- Release asset chưa được phát hành. Vì vậy nút tải trong bản thử nghiệm sẽ báo chưa có gói (HTTP 404) cho tới khi chủ dự án duyệt và phát hành gói dữ liệu. Không dùng Actions artifact làm URL sản phẩm vì artifact tự hết hạn.

## Manifest schema v1

Ví dụ cấu trúc (các giá trị phải được thay bằng metadata thực tế của gói phát hành):

\`\`\`json
{
  "schema_version": 1,
  "data_version": "2026-12-03",
  "file": "vietnam-national-z0-14.mbtiles",
  "size_bytes": 385613824,
  "sha256": "46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506",
  "min_zoom": 0,
  "max_zoom": 14,
  "bounds": "100.60679,6.21835,114.64079,23.50247",
  "source": "Geofabrik Vietnam / OpenStreetMap",
  "license": "Open Database License (ODbL)",
  "attribution": "© OpenStreetMap contributors; © OpenMapTiles",
  "download_url": "https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/vietnam-national-z0-14.mbtiles"
}
\`\`\`

Ứng dụng hiện xác thực download_url HTTPS trên github.com, size_bytes, SHA-256, min_zoom=0, max_zoom>=14. Trước khi phát hành phải đối chiếu lại kích thước, hash, bounds, zoom và giấy phép từ artifact thực tế; không sao chép metadata mẫu nếu gói mới khác.

## MBTiles và chi tiết đường phố

- Gói đang được người dùng thử là z0–11 (31,051,776 bytes); đây là mức zoom quá thấp để cung cấp chi tiết đường phố khi phóng lớn.
- Gói z0–14 đã benchmark ở Actions run 46580133291, MBTiles 385,613,824 bytes, SHA-256 46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506, SQLite integrity OK, 482,712 tiles, 16 vector layers. Artifact 15455433626 chỉ còn hạn đến 2026-12-04T05:24:31Z.
- Style Offline sử dụng source-layer transportation_name, từ zoom 10 đến 14; ưu tiên name:vi, rồi name, name:latin, ref. Tăng cỡ chữ ở zoom 12–14 và lọc các feature có tên hoặc ref.
- Chỉ nâng maxzoom không tạo thêm chi tiết nếu dữ liệu tile không có. Cần xác minh transportation_name ở các tile z12–14, sau đó thử trực quan trên Android thật. Không coi build CI là nghiệm thu hiển thị đường phố.
- Bounds hiện tại kết thúc ở khoảng 114.64°E, chưa bao phủ toàn bộ phía đông Trường Sa đến 117°20'E. Sáu đảo được chọn ở phiên này nằm trong bounds, nhưng vùng biển/đảo xa hơn vẫn có thể thiếu nền chi tiết.

## Các đảo chính được đặt nhãn

Đây là sáu điểm nhãn để người dùng nhận diện các đảo chính; không phải polygon đảo, đường ranh giới biển hay đường bao chủ quyền. Hình dạng đất/đảo phải được thể hiện từ vector tile OSM khi geometry có trong dữ liệu.

| Quần đảo | Nhãn | Tọa độ (kinh độ, vĩ độ) |
|---|---|---|
| Hoàng Sa | Đảo Hoàng Sa | 111.601944, 16.533333 |
| Hoàng Sa | Đảo Phú Lâm | 112.333333, 16.833889 |
| Hoàng Sa | Đảo Linh Côn | 112.718333, 16.667500 |
| Trường Sa | Đảo Trường Sa | 111.931944, 8.641667 |
| Trường Sa | Đảo Song Tử Tây | 114.300000, 11.431944 |
| Trường Sa | Đảo Nam Yết | 114.366667, 10.179167 |

Nguồn tọa độ:
- UBND huyện Hoàng Sa / Cổng thông tin TP Đà Nẵng: danh sách đảo và tọa độ Hoàng Sa, gồm Hoàng Sa, Phú Lâm, Linh Côn: https://danang.gov.vn/vi/web/dng/w/ubnd-huyen-hoang-sa-i
- Sở Văn hóa, Thể thao và Du lịch Khánh Hòa: thông tin tọa độ đảo Trường Sa, bia chủ quyền tại Song Tử Tây và Nam Yết: https://svhttdl.khanhhoa.gov.vn/vi/di-tichdi-san-cap-quoc-gia/bia-chu-quyen-quan-dao-truong-sa-tai-dao-song-tu-tay-va-dao-nam-yet
- Báo Chính phủ: di tích bia chủ quyền tại Song Tử Tây và Nam Yết: https://baochinhphu.vn/le-cong-bo-di-tich-quoc-gia-bia-chu-quyen-truong-sa-102167252.htm

## Cổng kiểm thử

1. CI build APK không chứa MBTiles; lần đầu mở app phải là Online.
2. Cài đặt hiển thị lựa chọn Online/Offline; chưa có release thì báo rõ không tải được, không crash và không tự chuyển Offline.
3. Khi có release: tải nền, hiển thị tiến độ, xác minh kích thước + SHA-256, giữ gói cũ nếu lỗi, khởi động lại vẫn nhớ lựa chọn.
4. Chuyển Online/Offline giữ camera; Offline không gọi manifest hay tile Online.
5. Bật airplane mode sau khi tải xong: pan/zoom, kiểm tra sáu nhãn đảo, ba nhãn quần đảo và tên đường tại zoom 12–14.
6. Kiểm tra trực quan hình dạng đảo trong tile; nếu tile chỉ có marker/label mà thiếu geometry thì phải sửa dữ liệu tile, không giả định điểm nhãn là hình dạng đảo.


## Kết quả kiểm tra trực tiếp artifact z0–14 (run 46580133291)

- Đã tải artifact 15455433626 và mở SQLite MBTiles: PRAGMA integrity_check trả về ok; 482,712 tiles; zoom 0–14; z14 có 359,733 tiles; 16 vector layers.
- Metadata vector_layers xác nhận transportation_name có các trường name, name:vi, name:latin, ref; zoom layer 6–14.
- Đã giải nén và đọc MVT tại các tile z14 mẫu: Hà Nội có 652 feature transportation_name; Bắc Giang 181; Hải Phòng 339; Đà Nẵng 246. Tất cả feature được đếm ở tile mẫu đều có name hoặc ref. Điều này xác nhận dữ liệu đường phố ở mức zoom cao thực sự có trong MBTiles, không chỉ là khai báo layer.
- Kiểm tra tile z14 tại tọa độ sáu đảo: tile trung tâm của các điểm Hoàng Sa, Phú Lâm, Linh Côn, Trường Sa, Song Tử Tây và Nam Yết không cho thấy đủ polygon/landcover đảo; một số tile chỉ có lớp water. Vùng lân cận Song Tử Tây có feature place tên đảo/làng nhưng không đủ để khẳng định polygon đảo được thể hiện. Do đó overlay sáu điểm hiện chỉ là marker + nhãn định vị; chưa nghiệm thu hình dạng địa lý của các đảo.
- Hướng xử lý geometry: cần bổ sung polygon từ một nguồn dữ liệu mở có giấy phép rõ ràng và kiểm chứng đối chiếu với bản đồ/nguồn địa danh đáng tin cậy; không dùng điểm tọa độ làm polygon, không tự vẽ đường bao và không thêm ranh giới biển.


## An toàn tải gói

- Chỉ chấp nhận schema_version=1 và asset HTTPS trong đường dẫn GitHub Release của repository này, tag data-latest.
- WorkManager yêu cầu kết nối mạng; hỗ trợ HTTP Range để tiếp tục từ tệp .part sau gián đoạn, tối đa năm lần thử.
- HTTP 4xx, sai kích thước hoặc sai SHA-256 là lỗi kết thúc; phần tải dở không được cài. Khi mạng/HTTP 5xx gián đoạn, phần tải dở được giữ để thử tiếp.
- Chỉ thay thế tệp MBTiles đang dùng sau khi gói mới đủ kích thước và SHA-256 đúng; nếu thay thế lỗi thì khôi phục bản cũ.


## Build kiểm chứng sau phiên 34

- Run 47013903865 SUCCESS, source commit 5b30581a3bfbf64322636daef6b398d122488f15. APK artifact 15675133227, 31,178,807 bytes (ZIP), hết hạn 2026-12-17T01:45:21Z.
- APK app-debug.apk 62,463,131 bytes; SHA-256 11a0621ecffc0922dba9ab777ccc732274a05b5a284b89484e1ea4c75d0fd221. Kiểm tra ZIP APK: có NotoSans-Regular.ttf + OFL license, không có file .mbtiles.
- Workflow được khôi phục về workflow_dispatch-only sau build.
- Kiểm tra URL manifest data-latest hiện trả HTTP 404 vì chưa phát hành Release asset. Không publish khi chưa được chủ dự án chấp thuận.


## Release dữ liệu Offline đã phát hành — 2026-12-03

- Release công khai: https://github.com/ThanhTaxiXanh/Navi-Map/releases/tag/data-latest
- Manifest URL cố định đã có: https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/manifest.json
- MBTiles URL: https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/vietnam-national-z0-14.mbtiles
- Tệp MBTiles: 385,613,824 bytes; SHA-256 `46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506`.
- Manifest: 1,727 bytes; SHA-256 `c253d68f4d0e76c419f2b21dce82e07b39a018dec759b6d7e945f393aef199df`.
- NOTICE: 595 bytes; SHA-256 `f76bfd3d9954425109fb108e16b718e9a04feb88daa8af85a77e0995c2c2da9f`.
- Nguồn: Geofabrik Vietnam / OpenStreetMap snapshot 2026-11-27; zoom 0–14; 482,712 tiles; 16 vector layers; transportation_name có mặt; SQLite integrity_check=ok; bounds 100.60679,6.21835,114.64079,23.50247.
- Attribution trong metadata: © OpenMapTiles và © OpenStreetMap contributors; NOTICE nêu ODbL 1.0 và liên kết nguồn.
- Release publish run 47017579748 SUCCESS. Workflow đã khôi phục về workflow_dispatch-only ở WIP HEAD 32d23c57eabeae1a1812581dd20f9bbba9346e90; không còn trigger tự động publish.
- Release asset đã được tải ngược bằng GitHub CLI trong cùng workflow; size/hash MBTiles và schema/hash/URL manifest được xác minh lại.
- Giới hạn phủ: bounds kết thúc gần 114.64°E, chưa bao phủ hết phần phía đông Trường Sa. Gói tile không chứa ranh giới biển/chủ quyền; sáu marker/nhãn đảo là lớp overlay riêng trong app.
- App build 47013903865 đã có parser schema v1 và URL đúng. Chưa thử tải trực tiếp trên điện thoại; cần cài APK Online/Offline build trước đó, vào Cài đặt → Tải bản đồ Offline, chờ tải xong, sau đó bật chế độ máy bay để kiểm tra.

