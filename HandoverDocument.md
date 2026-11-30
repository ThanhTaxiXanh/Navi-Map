# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG KIỂM CHỨNG — nhãn đường tiếng Việt chỉ được xác nhận trong vùng MBTiles Bắc Giang–Bắc Ninh; các đô thị ngoài vùng chưa có dữ liệu đường chi tiết
Phiên số: 11 · AI/mode: GPT-6 · Ngày: 2026-12-01
Commit Memory mới nhất: af19602352c5fc92fd44a6d08e4d3c7f2a92645b
Commit bàn giao/tài liệu mới nhất: a9e8f623ed4045e590282519327b638b0352d6ce (không đổi mã)
Giai đoạn: GĐ1 — dữ liệu MBTiles; đã có bằng chứng offline thiết bị thật cho vùng thử nghiệm
Actions đã đối soát: Android CI run #14 SUCCESS (46528228949); PR #1 Android CI run #8 SUCCESS (46396835446); Android MBTiles test run #1 SUCCESS (46392968204); Data benchmark run #1 SUCCESS (46387662243).

## Mục tiêu phiên
Đối soát phản hồi thiết bị mới nhất: tên đường tiếng Việt chỉ xuất hiện tại Bắc Giang–Bắc Ninh; Hà Nội, Đà Nẵng và TP. Hồ Chí Minh không hiển thị tên đường.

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
- Chủ dự án xác nhận nhãn đường tiếng Việt hiển thị trên Android thật trong vùng Bắc Giang–Bắc Ninh; không hiển thị tại Hà Nội, Đà Nẵng và TP. Hồ Chí Minh.
- Chưa biết mọi ký tự tiếng Việt/combining marks đều được render từ Noto Sans qua font-faces; cần thử tên thực tế và dấu tổ hợp.
- Gói thử nghiệm chỉ có 33 vector tiles ở zoom 0–11 và phạm vi bounding box benchmark; ngoài bounds có thể trống.
- Bản đồ overview toàn Việt Nam không đồng nghĩa dữ liệu đường chi tiết toàn quốc. MBTiles benchmark chỉ có bbox `105.9,21.0,106.5,21.6` và tile chi tiết zoom 9–11 trong vùng Bắc Giang–Bắc Ninh; ngoài vùng, thiếu vector features đường là nguyên nhân phù hợp nhất với kết quả quan sát.
- Chưa xác minh pan/zoom qua toàn bộ bounds, ranh giới tile, hành vi ngoài vùng phủ, attribution trong mọi trạng thái, hay không có request mạng ở tầng log.
- Chưa kiểm thử file thiếu, checksum sai, metadata lỗi, dung lượng thấp và xử lý phục hồi.
- Chưa có places.db, tìm kiếm offline, GPS, tải/cập nhật dữ liệu hoặc full Vietnam.
- Chưa xác minh Hoàng Sa, Trường Sa, Biển Đông và dữ liệu/nhãn liên quan.

## Việc tiếp theo
1. Đã ghi nhận kiểm tra thiết bị: tên đường tiếng Việt có ở Bắc Giang–Bắc Ninh, không có ở Hà Nội, Đà Nẵng, TP. Hồ Chí Minh.
2. Trước khi sửa font/style, kiểm tra coverage của MBTiles: bounds, tile matrix và layer `transportation_name`; đối chiếu các tọa độ đô thị ngoài vùng benchmark.
3. Tạo benchmark dữ liệu riêng cho Hà Nội, Đà Nẵng và TP. Hồ Chí Minh (hoặc các vùng bao phủ liên tục), đo RAM/disk/thời gian/kích thước; không build toàn quốc đột ngột.
4. Sau khi có tile đô thị, build APK thử nghiệm và kiểm tra nhãn tiếng Việt có dấu trên Android thật, cả online-offline nếu mục tiêu là offline.
5. Kiểm tra attribution luôn hiển thị và rà soát license từng nguồn.
6. Hoàn thiện TileRepository/LocalTileServer theo kiến trúc đã chốt, TMS-Y, gzip và xử lý lỗi file/metadata.
7. Audit dữ liệu Hoàng Sa, Trường Sa, Biển Đông trước khi mở rộng gói Việt Nam.

## Quyết định
- Giữ thử nghiệm native `mbtiles://` vì đã qua kiểm thử offline đầu tiên trên SDK hiện dùng; chưa thay kiến trúc.
- Không đưa MBTiles hoặc dữ liệu lớn vào Git; chỉ dùng artifact/release phù hợp.
- Kết quả offline hiện chỉ áp dụng cho vùng thử nghiệm; không tuyên bố phủ toàn quốc.
- Ưu tiên mở rộng độ phủ vector tiles trước khi thay font/style: kết quả hiện tại chỉ ra giới hạn dữ liệu đường ngoài bbox, không phải bằng chứng font lỗi.

## Thao tác chủ dự án
Hiện chưa cần thao tác mới trên điện thoại. PR #1 tiếp tục ở trạng thái draft; không merge cho tới khi coverage ngoài vùng benchmark được mở rộng và kiểm tra lại trên thiết bị.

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
- PR #1 vẫn draft, head `a9e8f623ed4045e590282519327b638b0352d6ce`; chưa merge.


## Phiên 11 — đối soát nhãn đường theo khu vực (2026-12-01)
- Chủ dự án xác nhận: tên đường tiếng Việt chỉ hiển thị tại Bắc Giang–Bắc Ninh; Hà Nội, Đà Nẵng và TP. Hồ Chí Minh không hiển thị tên đường tiếng Việt.
- Benchmark MBTiles hiện dùng bbox `105.9,21.0,106.5,21.6` (W,S,E,N); tile chi tiết z9–11 chỉ được sinh trong vùng này. z0–8 là mức overview, không chứng minh độ phủ đường chi tiết toàn quốc.
- Kết luận tạm thời: thiếu dữ liệu `transportation_name`/vector tiles ngoài vùng benchmark là lời giải thích phù hợp nhất. Chưa có căn cứ quy lỗi cho Noto Sans hoặc `font-faces`; không thay font/style trước khi kiểm tra coverage.
- Đã cập nhật `Memory.md`, `README.md`, `docs/offline-fonts.md` và mô tả PR để phản ánh giới hạn thực tế.
- PR #1 vẫn OPEN + DRAFT, chưa merge. Nhánh WIP ahead main 19 commits, behind 0 tại thời điểm đối soát.
- Android CI run #14 `46528228949` SUCCESS; đây là build CI, không thay thế kiểm thử thiết bị hoặc xác minh coverage.
