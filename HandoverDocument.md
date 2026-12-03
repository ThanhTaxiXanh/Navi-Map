Trạng thái: ĐÃ BÀN GIAO — phiên 36 (2026-12-03). Đã đối soát ba tệp nền tảng với repo, sửa các chỗ lệch, sửa hai workflow phụ thuộc artifact sắp hết hạn (đã chứng minh bằng run xanh), thêm pipeline places.db. Build APK quốc gia từ `main` chạy lại SUCCESS với dữ liệu tải từ Release.

Phiên số: 36 · AI/mode: auto · Ngày: 2026-12-03
Main HEAD đầu phiên: `b00df26` (working tree sạch, `origin/main` trùng). Bản bàn giao của phiên 1–35 đã chuyển nguyên văn sang [docs/archive/handover-sessions-1-35.md](docs/archive/handover-sessions-1-35.md).
Giai đoạn: GĐ1 (dữ liệu) đang làm; GĐ2/GĐ3 mới có một phần trên nhánh WIP.

## Đối soát phiên 36

Nguồn kiểm chứng: git (log/branch/diff), GitHub API (Actions runs, artifacts, release), đọc trực tiếp mã và workflow trên `main`.

1. **Commit.** 15 commit gần nhất trên `main` (`b00df26` … `63b974a`) đều thuộc phiên 32–35 và chỉ sửa tài liệu/CI; không có thay đổi mã ứng dụng sau commit `87a348c` (phiên 20). Handover cũ ghi main HEAD đầu phiên 35 là `4ae3ce7` — đúng tại thời điểm đó, hiện đã tiến 2 commit tài liệu.
2. **Nhánh.** Có **6 nhánh WIP** cộng `main`, không phải "7 nhánh WIP" như Handover phiên 35 ghi:
   - `wip/2026-11-30-offline-glyphs` @ `03ca88d`
   - `wip/2026-12-01-eastern-spratlys-audit` @ `276b3f8`
   - `wip/2026-12-01-national-benchmark` @ `64499a2`
   - `wip/2026-12-01-national-z14-benchmark` @ `29ec0e1`
   - `wip/2026-12-01-sea-island-labels` @ `12d9e45`
   - `wip/2026-12-03-online-offline-islands` @ `c9e0ce5`
   PR #1 và #2 vẫn OPEN (draft). Không nhánh nào bị merge/rebase/force-push trong phiên này.
3. **Actions.** API trả 88 run. Run mới nhất là `47017579748` (publish `data-latest`) SUCCESS lúc 2026-12-03T02:10Z; hai run publish trước đó FAILURE (`47017333305`, `47017388570`) — khớp mô tả phiên 35. Android CI (`android-build.yml`) chạy thành công gần nhất `46648124812` trên `main` @ `87a348c`; các commit sau chỉ sửa tài liệu nên chưa có run mới. Workflow quốc gia có 14 run, gần nhất `47008012479` SUCCESS nhưng dựng từ nhánh WIP `sea-island-labels`; lần cuối dựng từ mã nguồn `main` là `46648177401` SUCCESS.
4. **Release.** `data-latest` tồn tại thật (API): MBTiles 385.613.824 bytes `46f51ba6…e506`, `manifest.json` 1.727 bytes `c253d68f…99df`, `NOTICE.txt` 595 bytes `f76bfd3d…2da9`, published 2026-12-03T02:10:57Z. Nội dung manifest đúng `schema_version: 1` với các trường app đọc (`download_url`, `sha256`, `size_bytes`, `min_zoom`, `max_zoom`).
5. **Lệch đã sửa.**
   - `.github/workflows/android-online-offline-test.yml` nằm trên `main` nhưng bước kiểm tra đọc mã nguồn chỉ có ở nhánh WIP (`OFFLINE_STYLE_JSON`, sáu nhãn đảo, `road-labels` minzoom 10, không có `installBundledOfflineTiles`). Chạy từ `main` chắc chắn FAIL → xoá khỏi `main`; nhánh WIP vẫn giữ bản giống hệt đã chạy xanh.
   - `android-national-mbtiles-test.yml` và `audit-sea-island-labels.yml` trên `main` tải MBTiles từ artifact CI `15455433626` của run `46580133291`, **hết hạn 2026-12-04T05:24Z** (retention 3 ngày). Sau hạn này cả hai workflow sẽ đỏ. Đổi sang tải trực tiếp từ Release `data-latest` (vĩnh viễn), kiểm SHA-256, đối chiếu `manifest.json`, và bỏ quyền `actions: read` không còn dùng.
   - `README.md` ghi sai run/artifact của workflow quốc gia (`46539680700`, `navi-map-national-mbtiles-vietnamese-label-test-apk`), ghi "Workflow này chưa được chạy" trong khi đã chạy xanh nhiều lần, và không có thông tin Release `data-latest` cũng như trạng thái tính năng tải Offline (chỉ có trên WIP). Đã viết lại theo trạng thái thật.
   - `HandoverDocument.md` gộp 35 phiên, vượt mẫu "nhật ký tối đa 10 phiên" của SKILL §12 và lẫn mục cũ/mới. Đã chuyển nguyên văn sang `docs/archive/` và lập bàn giao mới theo mẫu.
   - `Memory.md`: các mục GĐ3 đánh dấu chưa làm, trong khi tải nền/Range/resume/hash/rollback đã có trên nhánh WIP; ghi rõ lại trạng thái để không hiểu nhầm là đã tích hợp.

## Mục tiêu phiên

Đối soát ba tệp nền tảng với trạng thái thật; sửa mọi chỗ lệch trước khi làm việc mới; sau đó làm một việc thuộc GĐ1 không phụ thuộc kiểm thử thiết bị.

## Việc đã làm

- Đối soát và sửa lệch như mục trên (workflow, README, Handover, Memory).
- Thêm `data-pipeline/scripts/build-places-db.py`: dựng `places.db` SQLite FTS5 từ luồng OPL của Osmium; chuẩn hóa tiếng Việt (NFC → casefold → `đ`→`d` → NFD bỏ dấu → gộp khoảng trắng), giữ tên gốc, `rank` theo `place` và `admin_level`, `metadata` có `schema_version`.
- Thêm `data-pipeline/tests/test_build_places_db.py` (12 test, không cần mạng) và workflow `.github/workflows/test-data-pipeline.yml` chạy trên `main`.
- Thêm `docs/places-db.md` mô tả lược đồ, quy tắc chuẩn hóa/xếp hạng và giới hạn hiện tại.
- Chưa merge nhánh WIP `online-offline-islands`; không đổi mã app; không publish dữ liệu mới; không đổi secrets/quyền/settings.

## Kết quả CI sau khi push (commit `f081da9`)

- `test-data-pipeline.yml` (run [47031092589](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47031092589), job 143995848341): SUCCESS 6 giây — `bash -n`, `py_compile` và **12/12 unit test PASS** (`Ran 12 tests ... OK`), xác nhận FTS5 có sẵn trên runner và chuẩn hóa/khớp tìm kiếm chạy đúng.
- `audit-sea-island-labels.yml` (run [47031092330](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47031092330), job 143995848380): SUCCESS 28 giây — tải MBTiles trực tiếp từ Release `data-latest`, kiểm SHA-256 rồi giải mã tile. Kết quả giống phiên 19: dữ liệu **không** có nhãn "Biển Đông"/"Quần đảo Hoàng Sa"/"Quần đảo Trường Sa"; có `place` village "Song Tử Tây" và `water_name` "S. Triton Straits". Report artifact `15682668917`, 55.382 bytes.
- `android-national-mbtiles-test.yml` (run [47031092337](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47031092337), job 143995847864, run #15): SUCCESS 1 phút 55 giây, head `main` `f081da9`. Đây là bằng chứng đường tải mới hoạt động: tải MBTiles từ Release `data-latest`, `sha256sum --check` PASS, manifest khớp `sha256`/`size_bytes`/`download_url`, đóng gói `benchmark.mbtiles` + font Noto Sans, parse style JSON với ba nhãn và attribution, `:app:assembleDebug` thành công, artifact APK + evidence đã upload. Chưa cài trên thiết bị.
- `android-build.yml` không chạy vì phiên này không sửa `android/**`.

## Đang dở

- Tích hợp app Online/Offline vào `main` chờ chủ dự án kiểm thử APK WIP.
- `places.db` toàn quốc chưa sinh trong Actions; app chưa đọc places.db, chưa có màn hình tìm kiếm.

## Việc tiếp theo (ưu tiên)

1. **Chủ dự án cài APK từ nhánh WIP và kiểm thử tải Offline.** Mở [run 47013903865](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47013903865) → Artifacts → `navi-map-online-offline-debug-apk` (hết hạn 2026-12-17). Cài, mở app (mặc định Online), vào **⚙ Cài đặt** → **Tải bản đồ Offline** (385 MB, cần Wi-Fi), chờ báo xác minh SHA-256 thành công, chọn **Dùng Offline**, bật chế độ máy bay, rồi pan/zoom Bắc Giang, Hà Nội, Đà Nẵng, TP.HCM ở zoom 9–14 và xem sáu nhãn đảo. Ghi lại: tải được hay lỗi, thời gian, nhãn đường có hiện, app có mở được khi không mạng.
2. Nếu bài test đạt: rà diff WIP `online-offline-islands` theo nhóm tệp (`android/**`, `docs/offline-download-and-island-labels.md`, workflow) rồi tích hợp chọn lọc vào `main`, sau đó build lại APK quốc gia từ `main`.
3. Sinh `places.db` toàn quốc trong Actions từ snapshot Geofabrik (lọc `n/place`, chạy `build-places-db.py`), kiểm số bản ghi/kích thước, upload artifact; chỉ đưa vào gói dữ liệu khi có kiểm chứng.
4. Đọc `places.db` trong app (`feature:search`) và kiểm tìm kiếm có dấu/không dấu trên thiết bị.
5. Rà giấy phép/attribution DEM trước khi làm `terrain.mbtiles`.
6. Giữ 6 nhánh WIP và PR #1/#2; chỉ xử lý PR sau khi `main` đã có app Online/Offline.

## Thao tác chủ dự án

Chỉ cần bước 1 ở trên (cài APK WIP, thử tải Offline + chế độ máy bay). Không cần gửi mật khẩu/token. Nếu artifact đã hết hạn, chạy lại workflow **Android Online default + Offline download CI** trên nhánh `wip/2026-12-03-online-offline-islands`.

## Quyết định đang chờ

1. Tích hợp app Online/Offline vào `main` ngay sau khi CI xanh, hay chờ kết quả kiểm thử thiết bị (đề xuất: chờ kết quả, vì đây là thay đổi hành vi mặc định của app).
2. Có phát hành `places.db` thành gói dữ liệu riêng trong Release `data-latest` hay đóng gói kèm MBTiles (đề xuất: gói riêng, để cập nhật tên địa danh không phải tải lại 385 MB).

## Giai đoạn và cổng

- GĐ0: ĐẠT — APK debug cài được, bản đồ online hiển thị trên Android thật.
- GĐ1: đang làm — dữ liệu z0–14 đã benchmark và phát hành; `places.db` mới có pipeline + test; `terrain.mbtiles` chưa có.
- GĐ2: ĐẠT MỘT PHẦN — offline bằng MBTiles đóng gói đã được chủ dự án xác nhận trên máy thật; tải Offline từ Release mới có trên WIP, chưa kiểm thử thiết bị.
- GĐ3: một phần trên WIP (WorkManager, Range/resume, SHA-256, giữ gói cũ, atomic replace); chưa merge, chưa kiểm thử.
- GĐ4–GĐ6: chưa bắt đầu.

## Nhật ký 10 phiên gần nhất

- Phiên 36: đối soát ba tệp, sửa workflow tải MBTiles từ Release, thêm pipeline `places.db` + test.
- Phiên 35: phát hành gói Offline `data-latest` (385,6 MB) và manifest; WIP chưa merge.
- Phiên 34: app WIP mặc định Online, tải Offline từ Cài đặt, sáu nhãn đảo; CI xanh.
- Phiên 33: tinh gọn còn ba nhãn biển đảo, build APK quốc gia SUCCESS.
- Phiên 32: audit geometry 64 candidate `name:vi`, sửa exporter.
- Phiên 31: smart extract + candidate check-refs PASS, 64 địa danh có `name:vi`.
- Phiên 30: khôi phục kết nối Geofabrik, audit chạy lại.
- Phiên 29: rà 28 candidate, thêm `check-refs -r` cho nguồn.
- Phiên 28: overlap QA SEA/Vietnam PASS, gia cố comparator.
- Phiên 27: comparator streaming đối chiếu hai snapshot.
