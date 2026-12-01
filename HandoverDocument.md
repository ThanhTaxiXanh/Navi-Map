# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY — phiên 15, benchmark MBTiles toàn quốc z0–14 và sửa style nhãn offline (WIP)
Phiên số: 15 · AI/mode: GPT-6 · Ngày: 2026-12-01
Nhánh làm việc: `wip/2026-12-01-national-z14-benchmark` (tạo từ main; main và hai WIP cũ giữ nguyên)
Mục tiêu: đo khả năng Planetiler toàn quốc z0–14; kiểm tra dữ liệu tên đường z10–14 tại 5 đô thị; sửa style thiếu symbol layers trên APK thử nghiệm.

## Phiên 15 — tiến độ hiện tại
- [x] Đọc lại SKILL.md, Memory.md, HandoverDocument.md trên main.
- [x] Tải artifact MBTiles quốc gia z0–11 và kiểm tra trực tiếp; xác nhận `transportation_name` cùng feature có tên tồn tại trong tile mẫu các đô thị.
- [x] Xác định MainActivity trước sửa không khai báo `symbol` layers cho địa danh hoặc tên đường; đây là nguyên nhân style trực tiếp làm nhãn không được yêu cầu render.
- [x] Tạo nhánh WIP riêng từ main: `wip/2026-12-01-national-z14-benchmark`.
- [x] Thêm script/ workflow manual-only benchmark toàn quốc z0–14; QA tile z10–14 tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP.HCM.
- [x] Thêm style thử nghiệm `font-faces` Noto Sans, `place-labels`, `road-labels` với ưu tiên `name:vi`, fallback `name`, `name:latin`, `ref`.
- [ ] Chạy workflow benchmark z0–14; kiểm tra dung lượng, thời gian, RAM/disk và độ phủ road labels.
- [ ] Build APK trên nhánh WIP; kiểm tra CI, cài đặt và thử airplane mode trên Android thật.
- [ ] So sánh ảnh cùng tọa độ/zoom với APK trước; chỉ sau đó quyết định tăng zoom hoặc chia vùng.


Trạng thái: ĐANG CHẠY — phiên 14, đối soát repository và đồng bộ tài liệu nền tảng
Phiên số: 14 · AI/mode: GPT-6 · Ngày: 2026-12-01
Nhánh làm việc tài liệu: main
Commit main trước phiên: f7b66ad44e96cc4feca786fcc76f6909a3fc78ff
Commit đầu phiên: f7b66ad44e96cc4feca786fcc76f6909a3fc78ff
Commit Handover khởi tạo phiên: 5bacefca36ec6891779c45d1847837e13356619b
Commit Memory đồng bộ phiên 14: 9fd4599edd7786d44bf6c10e05f869a3a3cfce53
Giai đoạn: GĐ1 — dữ liệu MBTiles; benchmark toàn bộ Geofabrik Vietnam z0–11 đã thành công, APK quốc gia chưa được chạy/kiểm thử thiết bị.
Actions: benchmark toàn quốc run 46539680700 SUCCESS; Android CI run #14 46528228949 SUCCESS; APK national workflow chưa có bằng chứng run. Connector hiện không có thao tác liệt kê toàn bộ Actions runs mới nhất; đã kiểm tra chi tiết các run ID được lưu trong Memory/Handover, không khẳng định đây là danh sách toàn cục đầy đủ.

## Mục tiêu phiên 14
Đối soát Handover với 15 commit gần nhất, nhánh WIP và Actions đã truy cập được; sửa các trạng thái lỗi thời trên main; không gộp hoặc ghi đè hai nhánh WIP đang phân kỳ. Sau đối soát, tiếp tục cổng build APK với MBTiles toàn quốc và kiểm thử offline/nhãn trên Android thật.

## Đối soát repository — 2026-12-01

### 1. 15 commit gần nhất trên main (mới nhất trước phiên)
1. `f7b66ad44e96cc4feca786fcc76f6909a3fc78ff` — Add files via upload; chỉ thêm `docs/Pictures.zip`.
2. `a2be7cf6377cda9bb687a2bdbd0c980478dac131` — Document national MBTiles Android test workflow.
3. `1ba49208c87d6a48b580d32bad86db33306abfff` — Fix shell escaping in national MBTiles test workflow.
4. `604dfe0f681b0c0836c872e6adc0f90f9bd132ff` — Add manual national MBTiles Android device-test workflow.
5. `ed726c17169572b393d8ebd6d60fe7ef987b31a0` — checkout benchmark với `persist-credentials: false`.
6. `9811f45053186a4ad888f890905d1a18ba0dc37f` — thêm workflow dispatch benchmark quốc gia trên main.
7. `7e932f30271232c0249b6f4992c20a880e2d0e1b` — khởi tạo phiên 10 glyph offline.
8. `fb2d37afae4656ab1a86e3dc16610d815f8d311e` — cập nhật trạng thái offline đã kiểm chứng.
9. `118c6af6854d1d25bded91e0d4ca7fe011880a8d` — bàn giao kết quả offline trên Android thật.
10. `2457bf674df0cd3739fd82adf4f841bfbe137e50` — ghi nhận kiểm thử MBTiles offline thành công.
11. `3f01b3b6441cb41513885c5e639013e450b096e3` — bàn giao phiên thử MBTiles.
12. `c17591944647b40b939ca828d62bf6fe15265a18` — đối soát commit bàn giao phiên 8.
13. `da93f02ae674b7d65d06010a73d0b44602a9df62` — bàn giao thử nghiệm MBTiles chờ CI.
14. `2178c23be78e1461f9080d4c7daa3a9369f57e26` — ghi nhận tích hợp thử MBTiles.
15. `2ec734e97ae980664d408023493344a224ce909f` — hướng dẫn APK thử MBTiles offline.

### 2. Nhánh WIP và PR
- `wip/2026-11-30-offline-glyphs`: compare với main cho thấy diverged, ahead 20 / behind 6; thay đổi liên quan workflow MBTiles khu vực, MainActivity, font/style và tài liệu. Không merge tự động.
- `wip/2026-12-01-national-benchmark`: diverged, ahead 40 / behind 6; chứa workflow/script benchmark toàn quốc, QA MVT và tài liệu kết quả. Không merge tự động.
- PR #1 “Thử nghiệm font Noto Sans và nhãn tiếng Việt offline”: còn OPEN theo truy vấn PR mở; nội dung PR ghi Draft. Nhánh font không được coi là đã merge.
- PR #2 “Benchmark Planetiler toàn Việt Nam và kiểm tra nhãn đường”: còn OPEN theo truy vấn PR mở; nội dung PR ghi Draft. Benchmark đã chạy thành công nhưng PR chưa được coi là merge.
- Hai nhánh WIP cùng có merge-base `7e932f30271232c0249b6f4992c20a880e2d0e1b`; main có 6 commit sau merge-base. Cần rebase/merge có kiểm tra diff khi có quyết định tích hợp, không làm trong phiên đối soát.

### 3. Actions và bằng chứng
- National data benchmark run `46539680700`: job “Build and inspect Vietnam-wide MBTiles” COMPLETED / SUCCESS; tất cả bước chính thành công, upload MBTiles/evidence thành công, diagnostics-only bị skip.
- Android CI run `46528228949`: job “Build debug APK” COMPLETED / SUCCESS; build và upload APK thành công.
- Regional MBTiles APK run `46392968204`: job “Build APK with regional MBTiles” COMPLETED / SUCCESS.
- Workflow `.github/workflows/android-national-mbtiles-test.yml` có trên main, manual-only. Workflow tải artifact run `46539680700`, kiểm SHA-256 cố định và đóng gói MBTiles quốc gia + Noto Sans vào APK. Chưa có bằng chứng workflow APK này đã chạy; chưa có APK quốc gia được xác minh.
- GitHub connector không cung cấp API liệt kê lịch sử workflow runs của repository. `fetch_commit_workflow_runs` chỉ lọc run theo pull_request event; với head main mới nhất trả danh sách rỗng. Vì vậy không kết luận run 46539680700 là Actions run mới nhất tuyệt đối. Các trạng thái nêu trên là các run được xác minh trực tiếp bằng job/step.
- Commit main mới nhất `f7b66ad...` chỉ thêm `docs/Pictures.zip`; không có thay đổi mã Android. Combined commit status trả danh sách status rỗng, không thay thế kiểm tra Actions run.

### 4. Kết quả dữ liệu toàn quốc
- Geofabrik Vietnam snapshot `vietnam-261127.osm.pbf`, 334.653.206 bytes; SHA-256 `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38`.
- Planetiler OpenMapTiles v3.16, zoom 0–11, 4 threads, heap 8 GiB, Docker cap 12 GiB; exit 0 trong 155 giây.
- MBTiles 31.051.776 bytes (~29,6 MiB), 8.386 tiles, SQLite integrity OK, 13 vector layers; SHA-256 `66d51c4a2873d2e1db52d21bccbb60fc40c6093d6982d1c32fe0acaf1491aa7d`.
- Docker memory sample tối đa 2.949 GiB/12 GiB; runner root filesystem 145 GiB, mức used cao nhất ghi nhận 42.501.066.752 bytes. Đây là số đo lấy mẫu/toàn filesystem, không phải peak kernel chính xác hoặc dung lượng riêng Planetiler.
- QA MVT mẫu z10/z11 có feature chứa `name` tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP.HCM; 0 decode errors. Đây chỉ là kiểm tra dữ liệu MVT, không chứng minh app render hoặc offline toàn quốc.
- Chủ dự án đã xác nhận bản đồ toàn Việt Nam và tên địa danh tiếng Việt hiển thị trên Android (2026-12-01), nhưng chưa xác nhận trạng thái Internet lúc kiểm tra. Tên đường tiếng Việt trước đó chỉ thấy tại Bắc Giang; không thấy tại Bắc Ninh, Hà Nội, Đà Nẵng, TP.HCM. Không được dùng quan sát bản đồ online để tuyên bố offline quốc gia.
- Bounds Geofabrik không xác nhận đầy đủ Hoàng Sa, Trường Sa, Biển Đông hoặc ranh giới pháp lý.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK build/cài đặt và bản đồ online hiển thị trên Android thật.
- GĐ1: benchmark vùng nhỏ và benchmark toàn bộ Geofabrik Vietnam z0–11 đều tạo MBTiles hợp lệ. Chưa có gói zoom chi tiết z12–14, places.db, terrain hoặc kiểm chứng đầy đủ đảo/biển.
- GĐ2: ĐẠT MỘT PHẦN — APK MBTiles vùng thử nghiệm chạy được trong airplane mode theo xác nhận chủ dự án. Offline toàn quốc chưa nghiệm thu; APK quốc gia chưa build/kiểm thử.
- GĐ3–GĐ6: chưa triển khai nghiệm thu.

## Việc tiếp theo
1. Chạy workflow **Android national MBTiles + Vietnamese labels test (manual)** trên main; kiểm tra build APK và artifact evidence. Workflow tham chiếu artifact benchmark run 46539680700 (artifact 15435852771), SHA-256 đã pin.
2. Cài APK trên Android thật; bật airplane mode, force stop/reopen; kiểm tra pan/zoom z9–11 tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP.HCM; ghi rõ nhãn đường, nhãn địa danh, coverage và mọi request mạng nếu có.
3. Nếu APK không build, xử lý lỗi workflow trước khi thay đổi mã mới. Nếu build được nhưng thiếu nhãn, kiểm tra style/filter/glyph/zoom và tile thực tế; không mặc định lỗi font.
4. Sau cổng thiết bị mới quyết định benchmark z12–14 hoặc chia vùng; không đưa MBTiles vào Git.
5. Audit Hoàng Sa, Trường Sa, Biển Đông, attribution và license; sau đó mới hoàn thiện manifest/checksum/rollback.
6. Khi tích hợp WIP, xử lý riêng hai nhánh diverged và PR #1/#2; kiểm tra diff sau cập nhật main, không force-push/merge tùy tiện.

## Quyết định đang giữ
- Giữ Kotlin/Compose + MapLibre Native và MBTiles tự dựng; chưa đổi kiến trúc.
- Giữ hai WIP riêng biệt, chưa merge trong phiên này.
- Không đưa MBTiles/PBF lớn, keystore, token hoặc secrets vào Git.
- Không tuyên bố offline quốc gia từ benchmark MVT hoặc xác nhận thiết bị chưa có airplane-mode evidence.
- Ưu tiên chạy APK quốc gia đã chuẩn bị trước khi tăng zoom hoặc thay font/style.

## Thao tác chủ dự án
Sau khi workflow APK quốc gia hoàn tất, chủ dự án cần cài APK và thực hiện bài test airplane mode theo mục Việc tiếp theo số 2. Không gửi mật khẩu/token.

## Nhật ký
- Phiên 14: đang đối soát main, hai nhánh WIP, PR và Actions; đồng bộ Memory/Handover với bằng chứng hiện tại.
- Phiên 13: benchmark toàn bộ Geofabrik Vietnam z0–11 thành công; MBTiles 8.386 tiles, ~29,6 MiB; QA MVT 5 đô thị.
- Phiên 12: tạo workflow benchmark toàn quốc và script/QA trên WIP.
- Phiên 11: điều tra thiếu tên đường ở các đô thị; xác định cần kiểm tra coverage MVT trước khi quy lỗi font.
- Phiên 10: thử glyph/font Noto Sans offline.
- Phiên 8–9: tích hợp MBTiles khu vực và xác nhận airplane mode trên Android thật.


## Bổ sung quy trình tự chạy Actions — 2026-12-01
- AI agent tiếp nhận Navi-Map cần tự theo dõi trạng thái workflow và không yêu cầu chủ dự án bấm Run để retry các lượt chạy đã thất bại.
- Khi run thất bại do lỗi transient bên ngoài, đọc job logs, sau đó dùng thao tác GitHub Actions rerun failed jobs nếu có quyền. Kiểm tra lại trạng thái sau khi GitHub chấp nhận yêu cầu.
- Tối đa 2 lần retry tự động cho cùng lỗi hạ tầng; lỗi code/config/data cần sửa nguyên nhân trước, không lặp vô hạn.
- Chỉ báo `SUCCESS` khi GitHub xác nhận run/job completed với conclusion success. Việc API chấp nhận rerun chỉ là `rerun requested`.


## Phiên 15 — kết quả benchmark z0–14 và artifact rebuild (2026-12-01)
- [x] Workflow run 46574069298 attempt 2 SUCCESS; Planetiler z0–14 chạy 221 giây.
- [x] MBTiles tạo thành công: 385.613.824 bytes (~367,7 MiB), 482.712 tiles, SQLite integrity OK, 16 vector layers; SHA-256 46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506.
- [x] QA MVT mẫu 5 đô thị ở z10–14: có road/name features, 0 decode errors; chỉ là kiểm tra mẫu dữ liệu, không thay thế Android render/offline test.
- [x] Xác định upload MBTiles bị skip vì ngưỡng 350 MiB; nâng ngưỡng lên 450 MiB trong script (WIP commit 3047a037b2f911c3156a7e3f82d3773a31cd3f3a), cập nhật benchmark doc (commit 786118100da6690ba6566387870b634344144bd7).
- [x] Sửa workflow main để commit thay đổi workflow có thể tự kích hoạt lần benchmark mới; commit 28a9a12d30533eee2b17d32669fcf4c211c8cb0b.
- [ ] Theo dõi run 46580133291; nếu xanh, tải artifact có MBTiles và kiểm tra checksum/integrity.
- [ ] Chạy Android national MBTiles test/build APK z14; kiểm tra APK cài đặt và airplane mode trên Android thật.

### Số đo benchmark
- Nguồn Geofabrik vietnam-261127.osm.pbf, 334.653.206 bytes; SHA-256 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38.
- Planetiler OpenMapTiles image pin digest, 4 threads, JVM heap 8 GiB, Docker cap 12 GiB; exit 0; 221 giây.
- Docker memory sample max 3,889 GiB/12 GiB. Disk used samples là toàn runner, max khoảng 43,4 GB, không phải riêng Planetiler.
- Artifact diagnostics run 46574069298: ID 15453945951, 19.438 bytes; không chứa MBTiles do ngưỡng cũ. Artifact hết hạn 2026-12-04 UTC.
- Chưa có APK z14; chưa xác nhận nhãn/glyph/offline trên thiết bị. Không suy rộng sample QA thành coverage toàn quốc hoặc ranh giới biển/đảo pháp lý.
