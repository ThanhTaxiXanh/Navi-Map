# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY — phiên 12, benchmark Planetiler toàn Việt Nam zoom 0–11
Phiên số: 12 · AI/mode: GPT-6 · Ngày: 2026-12-01
Commit Memory mới nhất: 2457bf674df0cd3739fd82adf4f841bfbe137e50
Commit nền main: 7e932f30271232c0249b6f4992c20a880e2d0e1b
Giai đoạn: GĐ1 — dữ liệu MBTiles; đã có bằng chứng offline thiết bị thật cho vùng thử nghiệm
Actions đã đối soát: Android MBTiles test run #1 SUCCESS (46392968204), Android CI run (46391207981) SUCCESS, Data benchmark run #1 SUCCESS (46387662243).

## Mục tiêu phiên
Điều chỉnh lại bằng chứng thiết bị: chỉ Bắc Giang hiển thị tên đường tiếng Việt; Bắc Ninh và các tỉnh/thành khác chưa hiển thị. Xây dựng workflow benchmark trực tiếp toàn bộ Geofabrik Vietnam PBF bằng Planetiler, zoom 0–11, đo RAM/disk/thời gian/dung lượng và kiểm tra layer `transportation_name` tại các đô thị đại diện. Giữ thay đổi trên nhánh WIP, không đưa PBF/MBTiles vào Git.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật.
- GĐ1: benchmark vùng Bắc Giang–Bắc Ninh đạt; tạo MBTiles, kiểm tra metadata/SQLite/MVT; APK thử nghiệm tích hợp dữ liệu cục bộ. Chưa đạt độ phủ toàn quốc, nhãn tiếng Việt, glyph/sprite và kiểm tra đảo/biển.
- GĐ2: ĐẠT MỘT PHẦN — chủ dự án xác nhận bật chế độ máy bay vẫn mở và xem được bản đồ trên APK MBTiles. Đây là kiểm thử offline thực tế đầu tiên, chỉ trong phạm vi dữ liệu đóng gói.

## Đã làm và bằng chứng
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commit gần nhất và Actions gần nhất.
- Xác minh workflow Android MBTiles test run #1: `46392968204`, commit `3f01b3b6441cb41513885c5e639013e450b096e3`, job `Build APK with regional MBTiles` SUCCESS.
- Chủ dự án xác nhận (2026-11-30): đã tải và cài APK mới nhất; bật chế độ máy bay vẫn mở và xem được bản đồ.
- Kết luận hợp lệ: MapLibre Native nạp MBTiles local và render được trên thiết bị thật mà không cần Internet, trong vùng MBTiles thử nghiệm Bắc Giang–Bắc Ninh.
- Chưa có ảnh/log thiết bị đính kèm; kết quả hiện dựa trên xác nhận trực tiếp của chủ dự án.
- Không được suy rộng kết quả thành offline toàn Việt Nam hoặc bản đồ dẫn đường đã sẵn sàng.

## Các giới hạn còn lại
- Gói thử nghiệm chỉ có 33 vector tiles ở zoom 0–11 và phạm vi bounding box benchmark; ngoài bounds có thể trống.
- Style offline thử nghiệm chỉ vẽ các lớp cơ bản; chưa có nhãn địa danh, glyph tiếng Việt và sprite local.
- Chưa xác minh pan/zoom qua toàn bộ bounds, ranh giới tile, hành vi ngoài vùng phủ, attribution trong mọi trạng thái, hay không có request mạng ở tầng log.
- Chưa kiểm thử file thiếu, checksum sai, metadata lỗi, dung lượng thấp và xử lý phục hồi.
- Chưa có places.db, tìm kiếm offline, GPS, tải/cập nhật dữ liệu hoặc full Vietnam.
- Chưa xác minh Hoàng Sa, Trường Sa, Biển Đông và dữ liệu/nhãn liên quan.

## Việc tiếp theo
1. Tiếp tục mở rộng dữ liệu theo từng vùng/zoom sau benchmark; trước mắt chuẩn bị benchmark vùng lớn hơn và đo tài nguyên, không chạy full Vietnam đột ngột.
2. Bổ sung glyph/font và sprite offline; tạo style local có nhãn tiếng Việt dùng `name:vi` ưu tiên, fallback hợp lý.
3. Kiểm tra attribution luôn hiển thị và rà soát license của từng nguồn.
4. Thiết kế/hoàn thiện TileRepository, xác minh protocol MBTiles/TMS-Y/gzip và kiểm thử ranh giới tile; chỉ thêm LocalTileServer khi cần theo kiến trúc đã chốt.
5. Kiểm thử thiết bị: pan/zoom ở nhiều mức, di chuyển ra ngoài bounds rồi quay lại, đóng/mở app khi airplane mode, kiểm tra không request mạng.
6. Xây dựng quy trình vùng dữ liệu/manifest/checksum và sau đó mới triển khai quản lý tải, cập nhật, rollback.
7. Audit dữ liệu Hoàng Sa, Trường Sa, Biển Đông trước khi mở rộng thành gói Việt Nam.

## Quyết định
- Giữ thử nghiệm native `mbtiles://` vì đã qua kiểm thử offline đầu tiên trên SDK hiện dùng; chưa thay kiến trúc.
- Không đưa MBTiles hoặc dữ liệu lớn vào Git; chỉ dùng artifact/release phù hợp.
- Kết quả offline hiện chỉ áp dụng cho vùng thử nghiệm; không tuyên bố phủ toàn quốc.
- Ưu tiên hoàn thiện glyph/sprite/style và benchmark vùng lớn hơn trước khi xây pipeline phát hành dữ liệu rộng.

## Thao tác chủ dự án
Hiện chưa cần thao tác mới. Khi có APK kiểm thử glyph/style hoặc vùng dữ liệu mở rộng, sẽ gửi workflow và các bước test ngắn qua GitHub mobile.

## Nguồn khảo sát
- MapLibre Android VectorSource API: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.style.sources/-vector-source/-vector-source.html
- MapLibre Android Style.Builder.fromJson: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-style/-builder/from-json.html
- MapLibre Android setStyle: https://maplibre.org/maplibre-native/android/api/-maplibre%20-native%20-android/org.maplibre.android.maps/-map-libre-map/set-style.html
- MapLibre MBTiles guide: https://maplibre.org/flutter-maplibre-gl/advanced/mbtiles/
- MapLibre maintainer discussion: https://github.com/maplibre/maplibre-native/discussions/3650
- Benchmark spec: docs/data-pipeline-benchmark.md

## Nhật ký
- Phiên 10: ĐANG CHẠY — khảo sát font-faces/glyphs, chưa sửa mã.
- Phiên 9: xác nhận offline trên Android thật theo phản hồi chủ dự án; cập nhật trạng thái nghiệm thu một phần, kế hoạch glyph/style và vùng dữ liệu lớn hơn.
- Phiên 8: thêm chế độ đọc MBTiles cục bộ, workflow APK thử nghiệm và hướng dẫn.
- Phiên 7: phân tích artifact benchmark; MBTiles vùng nhỏ hợp lệ; cập nhật docs.
- Phiên 6: tạo pipeline benchmark Planetiler.
- Phiên 2–4: tạo Android app, CI và nghiệm thu bản đồ online trên thiết bị.


## Phiên 12 — bắt đầu benchmark toàn quốc (2026-12-01)
- Chủ dự án đính chính: chỉ Bắc Giang hiển thị tên đường tiếng Việt; Bắc Ninh cũng chưa hiển thị. Hà Nội, Đà Nẵng, TP. Hồ Chí Minh và các tỉnh thành còn lại chưa hiển thị.
- Không dùng kết quả quan sát cũ để kết luận Bắc Ninh đã có nhãn đường. Cần đối chiếu trực tiếp tile data theo tọa độ.
- Quyết định triển khai benchmark toàn bộ Vietnam PBF, không cắt vùng Osmium. Lần đầu giữ zoom 0–11 để đo an toàn trên standard GitHub runner 4 vCPU/16 GB RAM; sau khi có số liệu mới quyết định zoom 12–14.
- Cần xác minh layer `transportation_name`, số feature có `name`, `name:vi` tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP.HCM.
