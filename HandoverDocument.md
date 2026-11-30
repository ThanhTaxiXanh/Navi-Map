# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG KIỂM CHỨNG — APK thử nghiệm cài được; bản đồ toàn Việt Nam và nhãn tiếng Việt đã hiển thị trên Android thật; chờ xác minh airplane mode
Phiên số: 10 · AI/mode: GPT-6 · Ngày: 2026-11-30
Commit Memory mới nhất: 47e581db16ec6ea57438067511b5dc9589ed6d24
Commit mã/workflow gần nhất: f921eff83eaf6b70c85bb057d353d46f563640b2
Giai đoạn: GĐ1 — dữ liệu MBTiles; đã có bằng chứng offline thiết bị thật cho vùng thử nghiệm
Actions đã đối soát: PR #1 Android CI run #8 SUCCESS (46396835446); Android MBTiles test run #1 SUCCESS (46392968204); Data benchmark run #1 SUCCESS (46387662243).

## Mục tiêu phiên
Đối soát phản hồi thiết bị ngày 2026-12-01 sau lỗi phân tích gói; cập nhật bằng chứng cài APK và hiển thị nhãn tiếng Việt.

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
- Tạo `docs/offline-fonts.md`; không commit binary font.
- Tạo PR #1 (draft): https://github.com/ThanhTaxiXanh/Navi-Map/pull/1; head `f921eff83eaf6b70c85bb057d353d46f563640b2`.
- Android CI PR run #8 `46396835446` hoàn tất SUCCESS; job `Build debug APK` và artifact `navi-map-debug-apk` upload thành công. Đây chỉ là compile/package; chưa chứng minh font load hoặc nhãn hiển thị.
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commit gần nhất và Actions gần nhất.
- Xác minh workflow Android MBTiles test run #1: `46392968204`, commit `3f01b3b6441cb41513885c5e639013e450b096e3`, job `Build APK with regional MBTiles` SUCCESS.
- Chủ dự án xác nhận (2026-11-30): đã tải và cài APK mới nhất; bật chế độ máy bay vẫn mở và xem được bản đồ.
- Kết luận hợp lệ: MapLibre Native nạp MBTiles local và render được trên thiết bị thật mà không cần Internet, trong vùng MBTiles thử nghiệm Bắc Giang–Bắc Ninh.
- Chưa có ảnh/log thiết bị đính kèm; kết quả hiện dựa trên xác nhận trực tiếp của chủ dự án.
- Không được suy rộng kết quả thành offline toàn Việt Nam hoặc bản đồ dẫn đường đã sẵn sàng.

## Các giới hạn còn lại
- Chủ dự án hiện xác nhận font/nhãn tiếng Việt hiển thị trên thiết bị thật. Cần xác minh riêng các ký tự/dấu tổ hợp và hoạt động khi airplane mode trước khi chốt tính năng offline.
- Chưa biết mọi ký tự tiếng Việt/combining marks đều được render từ Noto Sans qua font-faces; cần thử tên thực tế và dấu tổ hợp.
- Gói thử nghiệm chỉ có 33 vector tiles ở zoom 0–11 và phạm vi bounding box benchmark; ngoài bounds có thể trống.
- Chủ dự án báo bản đồ toàn Việt Nam và tên tiếng Việt hiển thị. Chưa xác minh nguồn dữ liệu cho toàn bộ màn hình là MBTiles local hay có nguồn online; chưa xác minh sprite/glyph offline.
- Chưa xác minh pan/zoom qua toàn bộ bounds, ranh giới tile, hành vi ngoài vùng phủ, attribution trong mọi trạng thái, hay không có request mạng ở tầng log.
- Chưa kiểm thử file thiếu, checksum sai, metadata lỗi, dung lượng thấp và xử lý phục hồi.
- Chưa có places.db, tìm kiếm offline, GPS, tải/cập nhật dữ liệu hoặc full Vietnam.
- Chưa xác minh Hoàng Sa, Trường Sa, Biển Đông và dữ liệu/nhãn liên quan.

## Việc tiếp theo
1. Chủ dự án đã cài APK thử nghiệm và xác nhận bản đồ toàn Việt Nam cùng tên tiếng Việt hiển thị trên Android thật (2026-12-01). Lỗi phân tích gói trước đó được khắc phục bằng tải lại APK.
2. Cần chủ dự án bật airplane mode (Wi-Fi và dữ liệu di động tắt), buộc đóng app rồi mở lại; kiểm tra zoom/pan ở nhiều vùng, nhất là ngoài Bắc Giang–Bắc Ninh. Ghi rõ khu vực/zoom nào còn nhãn.
3. Nếu bản đồ/nhãn toàn quốc vẫn hiện trong airplane mode, thu thập thêm bằng chứng phạm vi MBTiles và xác minh nguồn dữ liệu. Nếu chỉ hiện khi có mạng, cần phân tách rõ online style với offline MBTiles và không tuyên bố offline toàn quốc.
4. Mở rộng benchmark theo từng vùng/zoom, đo tài nguyên thực tế; không chạy full Vietnam đột ngột.
5. Kiểm tra attribution luôn hiển thị và rà soát license từng nguồn.
6. Hoàn thiện TileRepository/LocalTileServer theo kiến trúc đã chốt, TMS-Y, gzip và xử lý lỗi file/metadata.
7. Audit dữ liệu Hoàng Sa, Trường Sa, Biển Đông trước khi mở rộng gói Việt Nam.

## Quyết định
- Giữ thử nghiệm native `mbtiles://` vì đã qua kiểm thử offline đầu tiên trên SDK hiện dùng; chưa thay kiến trúc.
- Không đưa MBTiles hoặc dữ liệu lớn vào Git; chỉ dùng artifact/release phù hợp.
- Kết quả offline hiện chỉ áp dụng cho vùng thử nghiệm; không tuyên bố phủ toàn quốc.
- Ưu tiên hoàn thiện glyph/sprite/style và benchmark vùng lớn hơn trước khi xây pipeline phát hành dữ liệu rộng.

## Thao tác chủ dự án
Cần chủ dự án thao tác trên GitHub mobile: Actions → Android MBTiles + Vietnamese labels test (manual) → Run workflow → chọn nhánh `wip/2026-11-30-offline-glyphs` → Run workflow. Chờ job xanh, tải artifact `navi-map-mbtiles-vietnamese-label-test-apk`; cài và kiểm tra nhãn ở chế độ máy bay. Không merge PR trước khi kiểm thử thiết bị.

## Nguồn khảo sát
- MapLibre Android VectorSource API: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.style.sources/-vector-source/-vector-source.html
- MapLibre Android Style.Builder.fromJson: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-style/-builder/from-json.html
- MapLibre Android setStyle: https://maplibre.org/maplibre-native/android/api/-maplibre%20-native%20-android/org.maplibre.android.maps/-map-libre-map/set-style.html
- MapLibre MBTiles guide: https://maplibre.org/flutter-maplibre-gl/advanced/mbtiles/
- MapLibre maintainer discussion: https://github.com/maplibre/maplibre-native/discussions/3650
- Benchmark spec: docs/data-pipeline-benchmark.md

## Nhật ký
- Phiên 10: thử font-face Noto Sans local và symbol layers; Android CI xanh, chờ manual build + kiểm thử thiết bị.
- Phiên 9: xác nhận offline trên Android thật theo phản hồi chủ dự án; cập nhật trạng thái nghiệm thu một phần, kế hoạch glyph/style và vùng dữ liệu lớn hơn.
- Phiên 8: thêm chế độ đọc MBTiles cục bộ, workflow APK thử nghiệm và hướng dẫn.
- Phiên 7: phân tích artifact benchmark; MBTiles vùng nhỏ hợp lệ; cập nhật docs.
- Phiên 6: tạo pipeline benchmark Planetiler.
- Phiên 2–4: tạo Android app, CI và nghiệm thu bản đồ online trên thiết bị.


## Bổ sung xác minh thiết bị — 2026-12-01
- Chủ dự án báo đã tải lại APK và cài đặt thành công sau lỗi “Đã xảy ra sự cố khi phân tích cú pháp gói”.
- Xác nhận trực tiếp: bản đồ hiển thị toàn Việt Nam và tên địa danh tiếng Việt trên Android thật.
- Chưa xác nhận trạng thái kết nối Internet khi chụp/quan sát; do MBTiles thử nghiệm chỉ có phạm vi Bắc Giang–Bắc Ninh, không được suy luận rằng toàn bộ Việt Nam đã chạy offline. Cổng kiểm thử tiếp theo là airplane mode + force stop/reopen + pan/zoom ngoài vùng thử nghiệm.
- PR #1 vẫn draft, head `6c6f7e224f6a164fb4a4fa101954d62c3731a7a8`; chưa merge.
