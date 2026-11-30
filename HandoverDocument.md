# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO — workflow benchmark toàn quốc đã chuẩn bị; chờ chủ dự án chạy thủ công
Phiên số: 12 · AI/mode: GPT-6 · Ngày: 2026-12-01
Commit Memory mới nhất: f42eeb6e6f883c6000a4245c5a48f6a0f2f7ea55
Commit workflow WIP: bd91693c4662e6a79c1f842a3b8e160c67b7059d; workflow dispatch main: ed726c17169572b393d8ebd6d60fe7ef987b31a0; script benchmark mới nhất: 23aa8990273fc7b248d9c4a4591beafdf6a7dfc8
Giai đoạn: GĐ1 — dữ liệu MBTiles; offline mới được xác nhận trong phạm vi gói thử nghiệm, chưa có độ phủ chi tiết toàn quốc
Actions đã đối soát: Android MBTiles test run #1 SUCCESS (46392968204), Android CI run #14 SUCCESS (46528228949, trên nhánh font WIP), Data benchmark vùng run #1 SUCCESS (46387662243). Workflow benchmark toàn quốc mới được thêm, CHƯA CHẠY.

## Mục tiêu phiên
Điều chỉnh lại bằng chứng thiết bị: chỉ Bắc Giang hiển thị tên đường tiếng Việt; Bắc Ninh và các tỉnh/thành khác chưa hiển thị. Xây dựng workflow benchmark trực tiếp toàn bộ Geofabrik Vietnam PBF bằng Planetiler, zoom 0–11, đo RAM/disk/thời gian/dung lượng và kiểm tra layer `transportation_name` tại các đô thị đại diện. Giữ thay đổi trên nhánh WIP, không đưa PBF/MBTiles vào Git.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build, cài đặt và bản đồ online hiển thị trên Android thật.
- GĐ1: benchmark vùng nhỏ đã tạo MBTiles hợp lệ; dữ liệu đường tiếng Việt chỉ được chủ dự án xác nhận hiển thị ở Bắc Giang, không hiển thị ở Bắc Ninh hay các tỉnh/thành khác. Benchmark toàn quốc zoom 0–11 đã được chuẩn bị nhưng chưa chạy.
- GĐ2: ĐẠT MỘT PHẦN — chủ dự án xác nhận bật chế độ máy bay vẫn mở và xem được bản đồ trên APK MBTiles. Đây là kiểm thử offline thực tế đầu tiên, chỉ trong phạm vi dữ liệu đóng gói.

## Đã làm và bằng chứng
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commit gần nhất và Actions gần nhất.
- Xác minh workflow Android MBTiles test run #1: `46392968204`, commit `3f01b3b6441cb41513885c5e639013e450b096e3`, job `Build APK with regional MBTiles` SUCCESS.
- Chủ dự án xác nhận (2026-11-30): đã tải và cài APK MBTiles; bật chế độ máy bay vẫn mở và xem được bản đồ trong vùng thử nghiệm.
- Chủ dự án đính chính ngày 2026-12-01: tên đường tiếng Việt chỉ hiển thị tại Bắc Giang; Bắc Ninh, Hà Nội, Đà Nẵng, TP. Hồ Chí Minh và các tỉnh/thành khác chưa hiển thị.
- Chưa có ảnh/log thiết bị đính kèm; kết quả hiện dựa trên xác nhận trực tiếp của chủ dự án.
- Không được suy rộng kết quả thành offline toàn Việt Nam hoặc bản đồ dẫn đường đã sẵn sàng.

## Các giới hạn còn lại
- Gói thử nghiệm chỉ có 33 vector tiles ở zoom 0–11 và phạm vi bbox benchmark; ngoài bounds có thể trống. Việc chỉ thấy nhãn đường tại Bắc Giang là quan sát thiết bị, chưa xác định được thiếu feature, thiếu tên trong thuộc tính hay lỗi style.
- Style offline thử nghiệm chỉ vẽ các lớp cơ bản; chưa có nhãn địa danh, glyph tiếng Việt và sprite local.
- Chưa xác minh pan/zoom qua toàn bộ bounds, ranh giới tile, hành vi ngoài vùng phủ, attribution trong mọi trạng thái, hay không có request mạng ở tầng log.
- Chưa kiểm thử file thiếu, checksum sai, metadata lỗi, dung lượng thấp và xử lý phục hồi.
- Chưa có places.db, tìm kiếm offline, GPS, tải/cập nhật dữ liệu hoặc full Vietnam.
- Chưa xác minh Hoàng Sa, Trường Sa, Biển Đông và dữ liệu/nhãn liên quan.

## Việc tiếp theo
1. Chạy workflow **National data benchmark (manual)** trên nhánh `wip/2026-12-01-national-benchmark`; tải artifact và phân tích RAM/disk/time/size, MBTiles integrity và báo cáo city road layers.
2. Nếu workflow thất bại, phân tích log/nguồn tài nguyên; nếu thành công, xác định layer `transportation_name` và tên `name`/`name:vi` ở Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng, TP.HCM.
3. Dựa trên số liệu thực tế, quyết định build zoom 12–14 toàn quốc hay chia vùng có overlap; không hạ chất lượng âm thầm.
4. Nếu tile có tên nhưng app không vẽ, kiểm tra style/font/zoom filter trên Android thật; nếu tile thiếu feature hoặc tên, kiểm tra nguồn OSM/profile trước.
5. Kiểm tra attribution và license; audit Hoàng Sa, Trường Sa, Biển Đông.
6. Hoàn thiện TileRepository, TMS-Y/gzip, glyph/sprite offline, manifest/checksum và xử lý lỗi.
7. Sau khi coverage và renderer được xác minh, kiểm thử offline sâu trên thiết bị.

## Quyết định
- Giữ thử nghiệm native `mbtiles://` vì đã qua kiểm thử offline đầu tiên trên SDK hiện dùng; chưa thay kiến trúc.
- Không đưa MBTiles hoặc dữ liệu lớn vào Git; chỉ dùng artifact/release phù hợp.
- Kết quả offline hiện chỉ áp dụng cho gói thử nghiệm; không tuyên bố phủ toàn quốc.
- Đã được chủ dự án đồng ý mở rộng benchmark trực tiếp toàn bộ Vietnam PBF ở zoom 0–11 trước; chỉ nâng zoom sau khi có số đo tài nguyên.
- Không thay font/style chỉ dựa trên việc tên đường vắng mặt ở đô thị; trước tiên xác minh dữ liệu `transportation_name` và thuộc tính tên trong MBTiles.

## Thao tác chủ dự án
Chủ dự án cần chạy workflow bằng GitHub mobile: Actions → **National data benchmark (manual)** → Run workflow → chọn branch `main` → giữ input `source_ref` là `wip/2026-12-01-national-benchmark` → Run workflow. Lý do: GitHub chỉ nhận workflow_dispatch nếu file tồn tại trên default branch. Chờ tối đa theo job (timeout 180 phút), tải artifact `navi-map-national-benchmark` nếu được tạo; gửi lại ZIP hoặc ảnh/log nếu không tải được. Workflow chưa được chạy.

## Nguồn khảo sát
- MapLibre Android VectorSource API: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.style.sources/-vector-source/-vector-source.html
- MapLibre Android Style.Builder.fromJson: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-style/-builder/from-json.html
- MapLibre Android setStyle: https://maplibre.org/maplibre-native/android/api/-maplibre%20-native%20-android/org.maplibre.android.maps/-map-libre-map/set-style.html
- MapLibre MBTiles guide: https://maplibre.org/flutter-maplibre-gl/advanced/mbtiles/
- MapLibre maintainer discussion: https://github.com/maplibre/maplibre-native/discussions/3650
- Benchmark spec: docs/data-pipeline-benchmark.md

## Nhật ký
- Phiên 12: chuẩn bị benchmark Planetiler toàn Việt Nam z0–11; workflow manual dispatch đặt trên main theo yêu cầu GitHub, script/QA trên WIP; chờ chủ dự án chạy.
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


## Phiên 12 — chuẩn bị benchmark toàn quốc (2026-12-01)
- Đính chính thiết bị: chỉ Bắc Giang có tên đường tiếng Việt; Bắc Ninh cũng không hiển thị. Không dùng kết luận cũ rằng Bắc Ninh có nhãn.
- Tạo nhánh `wip/2026-12-01-national-benchmark` từ main, tách biệt PR font Noto Sans #1.
- Thêm script benchmark trực tiếp Geofabrik Vietnam PBF, bounds đọc từ dữ liệu thực, không cắt vùng; Planetiler OpenMapTiles v3.16, z0–11, 4 threads, heap 8 GiB, container 12 GiB, timeout 180 phút.
- Thêm QA giải mã MVT, kiểm tra SQLite/metadata và đếm layer `transportation_name`/feature có `name`/`name:vi` trong cửa sổ 3×3 z10/z11 quanh 5 đô thị.
- Thêm workflow manual-only, quyền `contents: read`, không secrets/publish. MBTiles chỉ upload nếu <=350 MiB; diagnostics luôn upload nếu job fail hoặc vượt ngưỡng.
- Cập nhật README, Memory và docs benchmark. Không có MBTiles quốc gia nào được tạo trong phiên này; chưa chạy workflow.

- PR #2 benchmark toàn quốc OPEN + DRAFT, hiện mergeable: https://github.com/ThanhTaxiXanh/Navi-Map/pull/2. PR #1 font Noto Sans vẫn là Draft riêng, chưa merge.
- Kiểm tra tĩnh script Bash, Python và YAML thành công trong môi trường làm việc; chưa chạy GitHub Actions benchmark và chưa có MBTiles toàn quốc.

- Đã thêm bản workflow dispatch manual-only lên `main` (commit `9811f45053186a4ad888f890905d1a18ba0dc37f`) vì GitHub yêu cầu file `workflow_dispatch` nằm trên default branch; input `source_ref` trỏ tới nhánh WIP chứa script. Bản WIP được đồng bộ ở commit `78e41a1eaae754c53fe30fa8c6d98e4388e9fb95`.

- Lưu ý dispatch: chọn branch `main`, input `source_ref=wip/2026-12-01-national-benchmark`; trigger trên default branch checkout mã benchmark ở WIP. Không cần merge PR #2 để chạy.
