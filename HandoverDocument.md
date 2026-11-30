# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO — chờ chạy workflow thử nghiệm
Phiên số: 8 · AI/mode: GPT-6 · Ngày: 2026-11-30
Commit Memory mới nhất: c17591944647b40b939ca828d62bf6fe15265a18
Giai đoạn: GĐ1 — thử tích hợp MBTiles vào Android
Actions đã đối soát: Android CI run #4 SUCCESS (46361635671); Data benchmark run #1 SUCCESS (46387662243). Chưa truy xuất được trạng thái run Android CI mới do connector không cung cấp danh sách runs.

## Mục tiêu phiên
Đọc đủ ba tài liệu chuẩn; đối soát repo; xác minh cách MapLibre Native Android nạp MBTiles; triển khai thử nghiệm đọc dữ liệu cục bộ và workflow đóng gói APK không commit dữ liệu.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật theo xác nhận chủ dự án.
- GĐ1: ĐANG TRIỂN KHAI — benchmark vùng Bắc Giang–Bắc Ninh thành công; đã thêm code thử MBTiles và workflow thủ công. Chưa xác minh APK thử nghiệm hoặc offline trên thiết bị.

## Đã làm trong phiên
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; đối soát 10 commit gần nhất, mã Android, version catalog và hai workflow.
- Xác minh Android CI #4 và Data benchmark #1 có job SUCCESS. Connector hiện không có API liệt kê 10 Actions runs mới nhất; không tuyên bố đã kiểm tra danh sách runs mới nhất.
- Xác minh MapLibre Native có thể đọc MBTiles qua `mbtiles://` từ file trên filesystem; không cần LocalTileServer cho thử nghiệm đầu. Tài liệu Compose yêu cầu copy asset ra filesystem; maintainer xác nhận dùng được trên Android.
- Sửa `MainActivity.kt`: nếu APK có `benchmark.mbtiles` và checksum asset hợp lệ, copy ra `filesDir`, xác minh SHA-256 theo luồng (không nạp cả file lớn vào RAM), rồi dùng style vector local với source `mbtiles://`. Nếu không có asset hợp lệ, app giữ chế độ online cũ.
- Style offline thử nghiệm vẽ background, landcover, landuse, water, waterway, transportation, boundary. Không dùng glyph/sprite và không có nhãn địa danh trong bước đầu.
- Có attribution overlay: `© OpenMapTiles © OpenStreetMap contributors` cho dữ liệu offline; online hiển thị nguồn tương ứng.
- Tạo workflow thủ công `.github/workflows/android-mbtiles-test.yml`: cài Osmium, chạy lại pipeline benchmark cố định, copy MBTiles tạm vào Android assets, tạo SHA-256, build APK debug, upload artifact APK 14 ngày và logs/MBTiles 3 ngày. Không secret, chỉ `contents: read`, không commit file MBTiles.
- Cập nhật README với hướng dẫn chạy workflow và kiểm tra trên Android. Lưu ý gỡ APK cũ nếu cài đè bị xung đột chữ ký debug giữa các runner.
- Commit phiên:
  - `e322c9d`: Handover bắt đầu phiên.
  - `c2ac483`: Memory ghi nhận đối soát và nghiên cứu.
  - `f95a5f4`: MainActivity thử MBTiles.
  - `31f9ec3`: workflow APK thử MBTiles.
  - `e4a1d14`: SHA-256 streaming.
  - `2ec734e`: README hướng dẫn.
  - `2178c23`: Memory trạng thái triển khai.
- `c175919`: đối soát commit bàn giao cuối phiên.

## Chưa xác minh / rủi ro
- Chưa chạy workflow Android MBTiles test; chưa có APK artifact.
- Chưa có bằng chứng build Android sau thay đổi MainActivity. Android CI tự động có thể được kích hoạt theo push, nhưng connector hiện không cho truy xuất danh sách runs mới.
- Chưa xác minh thực nghiệm protocol `mbtiles://` riêng trên dependency MapLibre Android 13.5.4.
- Chưa thử mở app khi bật airplane mode; chưa xác minh tile render, pan/zoom, Vietnamese labels, glyph/sprite.
- Style thử nghiệm không có nhãn; cần xử lý glyph/sprite local trước khi tuyên bố offline hoàn chỉnh.
- Chưa xác minh độ phủ Hoàng Sa, Trường Sa, Biển Đông; chưa benchmark vùng lớn hơn hoặc toàn quốc.
- Workflow test lặp lại benchmark và có thể mất vài phút tải PBF/Docker; job timeout 90 phút.

## Việc tiếp theo
1. Chủ dự án chạy workflow **Android MBTiles test (manual)** từ điện thoại: Actions → workflow → Run workflow → main → Run workflow.
2. Chờ job xanh; tải artifact `navi-map-mbtiles-test-apk`. Nếu đỏ, gửi ảnh/log bước lỗi; không đánh dấu hoàn thành.
3. Gỡ bản Navi-Map cũ nếu Android từ chối cài do chữ ký debug khác runner; cài APK mới.
4. Bật chế độ máy bay trước khi mở app. Xác nhận có nhãn “DỮ LIỆU OFFLINE THỬ NGHIỆM”, bản đồ có lớp đường/nước, thử pan/zoom quanh tâm Bắc Giang (21.3,106.2). Gửi ảnh và mô tả.
5. Nếu tile không hiển thị, xem log MapLibre; kiểm tra MBTiles URL, TMS/XYZ, metadata format=pbf, MVT gzip và source-layer.
6. Sau khi tile local hoạt động, bổ sung glyph/sprite offline, nhãn tiếng Việt, attribution UI và test không mạng đầy đủ.
7. Sau khi ổn định, benchmark vùng lớn hơn; chưa chạy full Vietnam.

## Quyết định
- Ưu tiên thử nghiệm native `mbtiles://` trước LocalTileServer; nếu SDK hiện tại không tương thích hoặc thiếu chức năng, quay lại LocalTileServer localhost theo SKILL.
- Không đưa MBTiles hoặc dữ liệu lớn vào Git.
- Style OpenFreeMap online không được coi là offline. Offline hoàn chỉnh phải xử lý tile, style, glyph, sprite và attribution.
- Chưa đổi phiên bản MapLibre SDK hoặc kiến trúc đã chốt.

## Nguồn khảo sát
- MapLibre Android VectorSource API: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.style.sources/-vector-source/-vector-source.html
- MapLibre Android Style.Builder.fromJson: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-style/-builder/from-json.html
- MapLibre Android setStyle: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-map-libre-map/set-style.html
- MapLibre MBTiles guide: https://maplibre.org/flutter-maplibre-gl/advanced/mbtiles/
- MapLibre maintainer discussion: https://github.com/maplibre/maplibre-native/discussions/3650
- Benchmark spec: docs/data-pipeline-benchmark.md

## Việc chủ dự án cần làm
Chạy workflow **Android MBTiles test (manual)** theo hướng dẫn trong README. Chỉ cần thao tác trên GitHub mobile; không gửi token/mật khẩu.

## Nhật ký
- Phiên 8: thêm chế độ đọc MBTiles cục bộ, workflow APK thử nghiệm và hướng dẫn; chờ build và kiểm tra thiết bị.
- Phiên 7: phân tích artifact benchmark; MBTiles vùng nhỏ hợp lệ; cập nhật docs.
- Phiên 6: tạo pipeline benchmark Planetiler.
- Phiên 2–4: tạo Android app, CI và nghiệm thu bản đồ online trên thiết bị.
