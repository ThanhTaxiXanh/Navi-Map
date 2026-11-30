# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY
Phiên số: 8 · AI/mode: GPT-6 · Ngày: 2026-11-30
Commit nền đầu phiên: 3f86cdd32d50ffa367eacac06e1fa2a7f1e18ba0
Giai đoạn: GĐ1 — thử tích hợp MBTiles vào Android
Actions đã đối soát: Android CI run #4 SUCCESS (46361635671); Data benchmark run #1 SUCCESS (46387662243). Hai run này là các run đã biết từ phiên trước; công cụ hiện tại không cung cấp danh sách 10 run mới nhất.

## Mục tiêu phiên
Đọc đủ ba tài liệu chuẩn; đối soát repo; xác minh cách MapLibre Native Android nạp MBTiles; thiết kế và triển khai một thử nghiệm an toàn để hiển thị dữ liệu MBTiles cục bộ, không đưa file MBTiles vào Git.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật theo xác nhận chủ dự án.
- GĐ1: ĐANG TRIỂN KHAI — benchmark vùng Bắc Giang–Bắc Ninh thành công; đang chuẩn bị thử tích hợp MBTiles. Chưa có xác nhận offline trên thiết bị.

## Đối soát đầu phiên
- Đã đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md.
- Nhánh main ở commit nền `3f86cdd32d50ffa367eacac06e1fa2a7f1e18ba0`; 10 commit gần nhất đều thuộc chuỗi hoàn thiện benchmark/docs, không thấy commit mới hơn.
- Đã đọc MainActivity.kt, app/build.gradle.kts, AndroidManifest.xml, version catalog và hai workflow.
- MainActivity hiện chỉ gọi style online `https://tiles.openfreemap.org/styles/liberty`; chưa có source MBTiles hoặc chế độ offline.
- Workflow Android CI #4 và Data benchmark #1 có job kết luận SUCCESS qua API job.
- Không tìm thấy API connector để liệt kê 10 Actions runs gần nhất trong phiên này; không tuyên bố đã kiểm tra được danh sách runs mới nhất.

## Đã làm trong phiên
- Xác minh tài liệu MapLibre Native Android: vector source nhận TileJSON/URI; tài liệu Android examples hiện hỗ trợ PMTiles, trong khi MBTiles qua `mbtiles://` được xác nhận ở tài liệu MapLibre Native/Flutter và trao đổi maintainer. Cần xác minh chính xác phiên bản SDK 13.5.4 và thực nghiệm trước khi coi là tương thích.
- Xác minh MBTiles phải là file thật trên filesystem; tài liệu Compose nói native mở MBTiles bằng SQLite. Asset trong APK cần copy ra filesDir/cache trước khi dùng.
- Xác định MBTiles mẫu là vector MVT OpenMapTiles; style OpenFreeMap hiện tại tải online, do đó không thể gọi app là offline hoàn chỉnh chỉ bằng cách thay tile URL. Glyph/sprite và style cũng cần nguồn local hoặc giải pháp offline.
- Chưa sửa mã trong phiên này.

## Việc chưa làm / chưa xác minh
- Chưa kiểm thử SDK MapLibre Android 13.5.4 đọc MBTiles trực tiếp.
- Chưa có local style dùng source MBTiles; chưa xử lý glyph/sprite offline.
- Chưa kiểm tra airplane mode, pan/zoom, Vietnamese labels hoặc attribution trong app.
- Chưa xác minh coverage Hoàng Sa, Trường Sa, Biển Đông.
- Chưa benchmark vùng lớn hơn hoặc quyết định quy mô dữ liệu toàn quốc.

## Việc tiếp theo
1. Kiểm tra source/API MapLibre Android 13.5.4 cho protocol `mbtiles://`; thiết kế thử nghiệm tối thiểu với file trong `filesDir` và style local đơn giản. Không dùng PMTiles hoặc nâng SDK khi chưa có lý do.
2. Thiết kế workflow thủ công riêng: tái tạo MBTiles nhỏ trong CI, chép vào app trước build, tạo APK artifact thử nghiệm; không commit MBTiles.
3. Thêm kiểm tra metadata/hash trước khi app dùng file; giữ style/attribution có nguồn rõ ràng. Thử lớp vector không có glyph trước, sau đó bổ sung glyph/sprite local để kiểm thử nhãn.
4. Chạy Actions, kiểm tra artifact và hướng dẫn chủ dự án cài APK trên Android.
5. Chủ dự án thử mở app, pan/zoom vùng benchmark và bật chế độ máy bay; chỉ ghi nhận offline đạt sau khi có xác nhận.
6. Sau khi đường nạp MBTiles ổn định, benchmark vùng lớn hơn; không chạy toàn quốc ngay.

## Quyết định
- Ưu tiên thử nghiệm native `mbtiles://` trước LocalTileServer vì MapLibre Native có khả năng đọc MBTiles trực tiếp; nếu SDK 13.5.4 không hỗ trợ hoặc có giới hạn, quay lại thiết kế LocalTileServer localhost theo SKILL.
- Không đưa MBTiles hoặc dữ liệu lớn vào Git.
- Style OpenFreeMap online không được coi là offline. Offline hoàn chỉnh phải xử lý tile, style, glyph, sprite và attribution.
- Chưa đổi phiên bản MapLibre SDK hoặc kiến trúc đã chốt.

## Nguồn khảo sát
- MapLibre Android VectorSource API: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.style.sources/-vector-source/-vector-source.html
- MapLibre Native Android PMTiles example: https://maplibre.org/maplibre-native/android/examples/data/PMTiles/
- MapLibre Native Android MVT example: https://maplibre.org/maplibre-native/android/examples/data/MVT/
- MapLibre MBTiles guide (Flutter wrapper, native protocol): https://maplibre.org/flutter-maplibre-gl/advanced/mbtiles/
- MBTiles Android maintainer discussion: https://github.com/maplibre/maplibre-native/discussions/3650
- Benchmark spec: docs/data-pipeline-benchmark.md

## Việc chủ dự án cần làm
Chưa cần thao tác cho tới khi có APK thử nghiệm mới. Khi có APK, cài từ điện thoại và thử đúng các bước được hướng dẫn; không gửi mật khẩu/token.

## Nhật ký
- Phiên 8: đọc ba tài liệu nền tảng; đối soát commit, mã Android và workflow; xác minh hướng nạp MBTiles; đang nghiên cứu cách triển khai test an toàn.
- Phiên 7: phân tích artifact benchmark do chủ dự án gửi; MBTiles vùng nhỏ hợp lệ; cập nhật docs/Memory/Handover/README.
- Phiên 6: tạo pipeline benchmark Planetiler và hướng dẫn chạy từ điện thoại.
- Phiên 2–4: tạo Android app, CI và nghiệm thu bản đồ online trên thiết bị.
