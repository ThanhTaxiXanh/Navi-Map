# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY — phiên 17, xác minh artifact z14 và kết quả build APK quốc gia
Phiên số: 17 · AI/mode: GPT-6 · Ngày: 2026-12-01
Nhánh làm việc tài liệu: main
Commit main trước phiên: a68b9cd9ac5baf5f77711d6df67496b572f75ac9
Commit khởi tạo phiên: a68b9cd9ac5baf5f77711d6df67496b572f75ac9
Commit Handover đối soát: 0d91dd3be466ddde638347b1c1427fa4db8bde2
Commit Memory đồng bộ ban đầu: e0fed1385d1a32f762d73b0ac46a8c837dffe8a4; cập nhật số liệu WIP: c4a646cb6a55a9fade4285ee9e5d144355b12536
Giai đoạn: GĐ1 — benchmark dữ liệu quốc gia z0–14 đã tạo artifact; GĐ2 quốc gia chưa nghiệm thu trên Android.

## Mục tiêu phiên 16
Đọc ba tài liệu nền tảng; đối chiếu 15 commit mới nhất, mọi nhánh WIP, PR và bằng chứng GitHub Actions; sửa thông tin lỗi thời giữa SKILL/Memory/Handover. Không gộp/rebase/ghi đè WIP khi chưa kiểm tra tác động. Sau đối soát mới chọn công việc kỹ thuật tiếp theo.

## Mục tiêu phiên 17
Đóng các bước xác minh dữ liệu z0–14 và build APK: đọc log benchmark gốc, lấy danh sách Actions runs thực tế, kiểm tra log tải/hash/size/Gradle, xác định chính xác nguồn code APK; đồng bộ Memory/Handover. Không merge WIP và không tự tuyên bố kiểm thử Android thật.

## Đối soát repository — 2026-12-01

### 1. Tài liệu nền tảng
- Đã đọc đầy đủ SKILL.md, Memory.md và HandoverDocument.md trên main.
- SKILL.md vẫn là quy chuẩn vận hành và kiến trúc đã chốt; không thấy lý do thay đổi. Memory/Handover trước phiên 16 có nhiều trạng thái mâu thuẫn/lỗi thời: vẫn ghi phiên 14/15 đang chạy, nói chưa có z12–14, chưa theo dõi xong run 46580133291 và chưa có artifact MBTiles z14.
- Phiên này không sửa SKILL.md; đồng bộ Memory/Handover với bằng chứng repo mới.

### 2. 15 commit gần nhất trên main (mới nhất trước phiên 16)
1. `a68b9cd9ac5baf5f77711d6df67496b572f75ac9` — Fix workflow comment and retrigger Vietnamese label APK build.
2. `457ab17f36b76405b8d67c5ffc95dda4cc4fc9c0` — Build APK with restored verified Vietnamese labels and hidden boundary lines.
3. `c02deccf02c1d1826a865929e17ead083f3e4296` — Trigger APK rebuild after offline style JSON fix.
4. `a9660a32c25c4a069ec02efa511d7744002df63b` — Rebuild APK after reverting blank-map style regression.
5. `e96c9677861b740fc73f6480cd48f5f28e8359f7` — Trigger APK build with administrative labels restored.
6. `f2648193ba43202a6cb99b7efcc89f750eb3c624` — Rebuild APK with Vietnamese labels restored.
7. `a9ba157ea71626e2ada3ae86b706ec7f6d77d014` — Rebuild APK without disputed maritime boundary overlays.
8. `a1be8b9a529bf7ea6b03d069f846ef8b4b424728` — Hide disputed maritime boundary overlays in offline map.
9. `19384b0843b3c54414179ab5cd73f86c993775ae` — Build Android APK with validated national z14 MBTiles.
10. `49590ce7f70591a91fcad555d0146d3b7c0cdcea` — Update national z14 benchmark handover.
11. `56d2f86d7cf9887e90aec1fb8bd6180c7a79408c` — Record national z14 benchmark results.
12. `28a9a12d30533eee2b17d32669fcf4c211c8cb0b` — Trigger national z14 artifact rebuild after threshold fix.
13. `aee9c243bf27358b937baea7dcc28472b6a1a7ff` — Document autonomous GitHub Actions retry procedure.
14. `28662b9bd5e0ef0e31f028bbd606f08e71f5890c` — Document autonomous GitHub Actions retry procedure.
15. `6c4ec17db220cb42aebae2c3a878dba355884c4f` — [AI:GPT-6] docs: cập nhật Handover phiên 15 benchmark z14.

Commit mới nhất chỉ sửa comment trong workflow `.github/workflows/android-national-mbtiles-test.yml` để comment cuối file hợp lệ; commit diff đã kiểm tra trực tiếp.

### 3. Nhánh WIP và PR
So sánh từng nhánh tại snapshot main `9ce0b22dc9b05d5485857d08fbfb36c8b22b72f4` (sau 3 commit tài liệu đầu tiên của phiên 16; các commit tài liệu đối soát tiếp theo không sửa mã/WIP):
- `wip/2026-11-30-offline-glyphs`: diverged, ahead 20 / behind 29; merge-base `7e932f30271232c0249b6f4992c20a880e2d0e1b`. Khác biệt gồm workflow MBTiles khu vực, MainActivity, font/style và docs.
- `wip/2026-12-01-national-benchmark`: diverged, ahead 40 / behind 29; cùng merge-base `7e932f30271232c0249b6f4992c20a880e2d0e1b`. Khác biệt gồm workflow/script benchmark quốc gia, QA MVT và docs.
- `wip/2026-12-01-national-z14-benchmark`: diverged, ahead 21 / behind 20; merge-base `1f9d9926e7238b64179cd97f60a0adcad5c78a53`. Khác biệt gồm workflow/script z14, QA MVT, MainActivity/style và docs.
- PR #1 (Noto Sans/offline labels) và PR #2 (national benchmark z0–11) vẫn OPEN theo truy vấn PR mở; không merge. Hai PR không đại diện cho nhánh z14 mới.
- Không merge, rebase, force-push hoặc xóa WIP trong phiên đối soát.

### 4. GitHub Actions — trạng thái kiểm chứng
- Run `46580133291` (push, head main commit `28a9a12d...`): job “Benchmark nationwide MBTiles z0-z14” COMPLETED / SUCCESS; bước upload MBTiles/evidence SUCCESS, diagnostics-only SKIPPED. Artifact `15455433626`, tên `navi-map-national-mbtiles-z0-14`, 385.685.685 bytes (ZIP), chưa hết hạn tại thời điểm kiểm tra; digest ZIP `sha256:331def527d5e0711f9a0e65c348ed56f5fbe8a04a0421e265837cbecf3009de2`.
- Run `46574069298`: attempt 2 SUCCESS; lần chạy này upload MBTiles bị SKIPPED do ngưỡng cũ, chỉ có artifact diagnostics `15453945951` (19.438 bytes). Không dùng artifact này thay cho artifact mới.
- Workflow runs liên kết với head main mới nhất qua connector trả danh sách rỗng do endpoint chỉ lọc pull_request event. Công cụ hiện có không liệt kê toàn bộ Actions runs mới nhất của repository; vì vậy không tuyên bố đã biết run mới nhất tuyệt đối.
- 15 commit gần nhất có nhiều lần build APK sau sửa style/nhãn. Tuy nhiên chưa truy xuất được danh sách run/job/artifact tương ứng của workflow Android quốc gia; trạng thái APK build mới nhất và artifact APK vẫn CHƯA XÁC MINH trong phiên này. Commit “Build APK” không tự chứng minh CI xanh.

### 5. Dữ liệu quốc gia và nhãn
- Benchmark z0–14 được ghi nhận trong Memory: MBTiles 385.613.824 bytes, 482.712 tiles, SQLite integrity OK, 16 vector layers; SHA-256 `46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506`; Planetiler chạy 221 giây. QA mẫu z10–14 ở 5 đô thị có road/name features, 0 decode errors. Đây là kết quả benchmark/kiểm tra mẫu MVT, không phải nghiệm thu render/offline toàn quốc.
- Run 46580133291 xác nhận đã upload artifact ZIP MBTiles mới sau khi tăng ngưỡng; SHA-256 của ZIP do GitHub cung cấp là digest riêng, không thay SHA-256 MBTiles bên trong. Chưa tải và kiểm tra lại nội dung artifact trong phiên này.
- Các commit 7–8 loại/ẩn các lớp đường biên biển đang tranh chấp khỏi offline map. Không suy diễn đây là xác minh ranh giới pháp lý hoặc chứng minh đầy đủ Hoàng Sa, Trường Sa, Biển Đông.
- Các commit 2–6, 9 và 1 tiếp tục sửa style/khôi phục nhãn địa danh, nhãn đường và build APK. Cần xác minh workflow artifact và kiểm thử trên điện thoại; không coi commit là bằng chứng hiển thị.
- Xác nhận thiết bị trước đó: bản đồ toàn Việt Nam và tên địa danh tiếng Việt hiển thị trên Android, trạng thái Internet lúc quan sát chưa rõ. Xác nhận offline airplane-mode chỉ áp dụng APK MBTiles vùng thử nghiệm ngày 2026-11-30. Chưa có bằng chứng thiết bị offline quốc gia/z14.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK debug cài được, bản đồ online hiển thị trên Android thật.
- GĐ1: benchmark quốc gia z0–14 thành công và có artifact upload từ run 46580133291; places.db, terrain, license audit và kiểm tra đảo/biển vẫn chưa hoàn tất.
- GĐ2: ĐẠT MỘT PHẦN — offline MBTiles vùng thử nghiệm đã xác nhận trên Android thật; offline toàn quốc/z14 chưa nghiệm thu.
- GĐ3–GĐ6: chưa nghiệm thu.

## Việc tiếp theo (ưu tiên)
1. Truy xuất/kiểm tra artifact `15455433626`: tải ZIP, xác nhận MBTiles bên trong, kích thước, SHA-256, metadata và SQLite integrity. Không commit dữ liệu vào Git.
2. Xác minh run/job/artifact mới nhất của `.github/workflows/android-national-mbtiles-test.yml` nếu có thể; nếu không, ghi rõ giới hạn và dùng run/artifact cụ thể đã kiểm chứng.
3. Cài APK quốc gia mới nhất trên Android thật; force-stop/reopen trong airplane mode; thử pan/zoom, nhãn địa danh/đường và vùng biên tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng, TP.HCM. Ghi rõ phiên bản APK và kết quả.
4. Nếu thiếu nhãn hoặc blank map, đối chiếu style hiện hành, nguồn MBTiles và glyph/font thực tế trước khi sửa code.
5. Audit attribution/license và dữ liệu Hoàng Sa, Trường Sa, Biển Đông; sau đó mới hoàn thiện manifest/hash/rollback.
6. Chỉ tích hợp WIP sau khi lập diff theo từng commit và kiểm tra xung đột; giữ nguyên ba nhánh hiện tại cho tới khi có kế hoạch tích hợp.

## Quyết định đang giữ
- Giữ Kotlin/Compose + MapLibre Native, MBTiles tự dựng; 3D WebView local theo SKILL.
- Không commit MBTiles/PBF, keystore, token hoặc secrets.
- Không coi benchmark MVT, CI xanh hoặc commit “Build APK” là nghiệm thu thiết bị.
- Không tự động merge/rebase/force-push ba nhánh WIP diverged.
- Ưu tiên xác minh artifact z14 và APK quốc gia trước khi mở rộng tính năng.

## Thao tác chủ dự án
Cần cài APK quốc gia sau khi artifact/build được xác minh và làm bài test airplane mode; không gửi mật khẩu/token. Hiện chưa yêu cầu thao tác điện thoại cho đến khi xác định đúng APK artifact.

## Nhật ký
- Phiên 16: đối soát 15 commit, 3 WIP, PR #1/#2, Actions run 46580133291 và cập nhật trạng thái tài liệu.
- Phiên 15: benchmark z0–14, sửa ngưỡng upload MBTiles và tạo lượt rebuild artifact.
- Phiên 14: đối soát main/WIP/Actions và cập nhật tài liệu.
- Phiên 13: benchmark toàn quốc z0–11; 8.386 tiles, ~29,6 MiB.
- Phiên 8–9: tích hợp MBTiles vùng thử nghiệm và xác nhận airplane mode trên Android thật.
