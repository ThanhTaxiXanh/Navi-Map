# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY — phiên 10, thử font-face Noto Sans local và nhãn tiếng Việt
Phiên số: 10 · AI/mode: GPT-6 · Ngày: 2026-11-30
Commit Memory mới nhất: f06aa488bb88f839ba9023c99b2d9f3c268906f7
Commit mã/workflow gần nhất: 842160e590a6388e35b967caf34d7a352ee8b218
Giai đoạn: GĐ1 — dữ liệu MBTiles; đã có bằng chứng offline thiết bị thật cho vùng thử nghiệm
Actions đã đối soát: Android MBTiles test run #1 SUCCESS (46392968204), Android CI run (46391207981) SUCCESS, Data benchmark run #1 SUCCESS (46387662243).

## Mục tiêu phiên
Đối soát phiên 9; khảo sát cách MapLibre Native Android 13.5.4 dùng font/glyph local; triển khai thử nghiệm font-face Noto Sans đóng gói trong APK và symbol layers tiếng Việt. Giữ thay đổi trên nhánh WIP, không đưa binary font/dữ liệu lớn vào Git.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật.
- GĐ1: benchmark vùng Bắc Giang–Bắc Ninh đạt; tạo MBTiles, kiểm tra metadata/SQLite/MVT; APK thử nghiệm tích hợp dữ liệu cục bộ. Chưa đạt độ phủ toàn quốc, nhãn tiếng Việt, glyph/sprite và kiểm tra đảo/biển.
- GĐ2: ĐẠT MỘT PHẦN — chủ dự án xác nhận bật chế độ máy bay vẫn mở và xem được bản đồ trên APK MBTiles. Đây là kiểm thử offline thực tế đầu tiên, chỉ trong phạm vi dữ liệu đóng gói.

## Đã làm và bằng chứng
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commits main và 10 Actions gần nhất. HEAD main lúc bắt đầu phiên là `fb2d37afae4656ab1a86e3dc16610d815f8d311e`; không có thay đổi mã sau nghiệm thu offline, chỉ các commit tài liệu.
- Tạo nhánh `wip/2026-11-30-offline-glyphs` từ main.
- Khảo sát MapLibre Style Spec: `font-faces` hỗ trợ Native Android từ 11.13.0; `asset://` đọc APK assets. URI `file:///android_asset` không được MapLibre Native Android hỗ trợ cho glyph resources.
- MainActivity thử `font-faces` Noto Sans Regular (`asset://fonts/NotoSans-Regular.ttf`), nhãn `place` và `transportation_name`, ưu tiên `name:vi`.
- Workflow manual tải font và OFL license từ `openmaptiles/fonts` commit `d48c5fce2fc58b55c98d353558d807cac45e7262`, xác minh Git blob SHA trước đóng gói APK.
- Tạo `docs/offline-fonts.md`; không commit binary font. Các thay đổi mới chưa được CI build hoặc thử trên thiết bị.
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commit gần nhất và Actions gần nhất.
- Xác minh workflow Android MBTiles test run #1: `46392968204`, commit `3f01b3b6441cb41513885c5e639013e450b096e3`, job `Build APK with regional MBTiles` SUCCESS.
- Chủ dự án xác nhận (2026-11-30): đã tải và cài APK mới nhất; bật chế độ máy bay vẫn mở và xem được bản đồ.
- Kết luận hợp lệ: MapLibre Native nạp MBTiles local và render được trên thiết bị thật mà không cần Internet, trong vùng MBTiles thử nghiệm Bắc Giang–Bắc Ninh.
- Chưa có ảnh/log thiết bị đính kèm; kết quả hiện dựa trên xác nhận trực tiếp của chủ dự án.
- Không được suy rộng kết quả thành offline toàn Việt Nam hoặc bản đồ dẫn đường đã sẵn sàng.

## Các giới hạn còn lại
- Font-face local TTF là thử nghiệm chưa được kiểm chứng trên MapLibre Android 13.5.4 thực tế; CI compile không chứng minh renderer tải asset/font thành công.
- Chưa biết mọi ký tự tiếng Việt/combining marks đều được render từ Noto Sans qua font-faces; cần thử tên thực tế và dấu tổ hợp.
- Gói thử nghiệm chỉ có 33 vector tiles ở zoom 0–11 và phạm vi bounding box benchmark; ngoài bounds có thể trống.
- Style offline thử nghiệm chỉ vẽ các lớp cơ bản; chưa có nhãn địa danh, glyph tiếng Việt và sprite local.
- Chưa xác minh pan/zoom qua toàn bộ bounds, ranh giới tile, hành vi ngoài vùng phủ, attribution trong mọi trạng thái, hay không có request mạng ở tầng log.
- Chưa kiểm thử file thiếu, checksum sai, metadata lỗi, dung lượng thấp và xử lý phục hồi.
- Chưa có places.db, tìm kiếm offline, GPS, tải/cập nhật dữ liệu hoặc full Vietnam.
- Chưa xác minh Hoàng Sa, Trường Sa, Biển Đông và dữ liệu/nhãn liên quan.

## Việc tiếp theo
1. Tạo PR từ nhánh `wip/2026-11-30-offline-glyphs`; chờ Android CI và chạy workflow Android MBTiles + Vietnamese labels test trên nhánh WIP. Nếu CI đỏ, sửa trước khi yêu cầu chủ dự án tải APK.
2. Chủ dự án cài APK từ artifact `navi-map-mbtiles-vietnamese-label-test-apk`, bật airplane mode, kiểm tra nhãn địa danh/đường có dấu tiếng Việt. Nếu không có nhãn, lấy logcat/error style và chuyển sang glyph PBF local qua `asset://` hoặc LocalTileServer.
3. Nếu nhãn đạt, kiểm tra mật độ nhãn, pan/zoom và bounds; sau đó mới mở rộng benchmark vùng lớn hơn, không chạy full Vietnam đột ngột.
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
Sau khi PR/CI sẵn sàng: GitHub mobile → Actions → Android MBTiles + Vietnamese labels test (manual) → Run workflow → chọn nhánh `wip/2026-11-30-offline-glyphs` → Run workflow. Tải artifact `navi-map-mbtiles-vietnamese-label-test-apk`; cài và kiểm tra nhãn ở chế độ máy bay. Chưa yêu cầu thao tác trước khi CI xanh.

## Nguồn khảo sát
- MapLibre Android VectorSource API: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.style.sources/-vector-source/-vector-source.html
- MapLibre Android Style.Builder.fromJson: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-style/-builder/from-json.html
- MapLibre Android setStyle: https://maplibre.org/maplibre-native/android/api/-maplibre%20-native%20-android/org.maplibre.android.maps/-map-libre-map/set-style.html
- MapLibre MBTiles guide: https://maplibre.org/flutter-maplibre-gl/advanced/mbtiles/
- MapLibre maintainer discussion: https://github.com/maplibre/maplibre-native/discussions/3650
- Benchmark spec: docs/data-pipeline-benchmark.md

## Nhật ký
- Phiên 10: thử font-face Noto Sans local và symbol layers; chờ CI/thiết bị.
- Phiên 9: xác nhận offline trên Android thật theo phản hồi chủ dự án; cập nhật trạng thái nghiệm thu một phần, kế hoạch glyph/style và vùng dữ liệu lớn hơn.
- Phiên 8: thêm chế độ đọc MBTiles cục bộ, workflow APK thử nghiệm và hướng dẫn.
- Phiên 7: phân tích artifact benchmark; MBTiles vùng nhỏ hợp lệ; cập nhật docs.
- Phiên 6: tạo pipeline benchmark Planetiler.
- Phiên 2–4: tạo Android app, CI và nghiệm thu bản đồ online trên thiết bị.
