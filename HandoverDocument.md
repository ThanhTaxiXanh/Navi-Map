Trạng thái: ĐÃ BÀN GIAO — phiên 37 (2026-12-03). Chủ dự án đã kiểm thử APK nhánh WIP trên Android thật và báo đạt; app Online mặc định + tải Offline từ Release đã được tích hợp vào `main` (commit `f53985f`), CI xanh (Android CI và Android Online default + Offline download CI).

Phiên số: 37 · AI/mode: auto · Ngày: 2026-12-03
Main HEAD đầu phiên: `02aec49`. Commit tích hợp: `f53985f`. Bàn giao phiên 1–35: [docs/archive/handover-sessions-1-35.md](docs/archive/handover-sessions-1-35.md). Đối soát chi tiết phiên 36 (15 commit, 6 nhánh WIP, 88 Actions run, Release) ghi ở Memory.md mục Phiên 36.

## Đối soát phiên 37

- Bằng chứng thiết bị (ảnh chụp chủ dự án gửi, Android thật, biểu tượng máy bay bật): nhãn **OFFLINE** + màn hình Cài đặt; bản đồ chi tiết đường phố khu vực Bắc Ninh với nhãn đường tiếng Việt (zoom cao); nhãn **Quần đảo Hoàng Sa**, **Đảo Phú Lâm**, **Đảo Linh Côn**, nhãn Hoàng Sa phía tây; nhãn **Quần đảo Trường Sa** và **Đảo Nam Yết**. Chủ dự án báo: cài APK thành công, tải bản đồ Offline xong và chạy bình thường ở các mức zoom khác nhau. Đây là kiểm chứng thiết bị cho đường tải Release → chạy offline, nhãn đường và nhãn đảo.
- Điểm cần ghi trung thực: ảnh Hoàng Sa/Trường Sa chỉ có nền nước và nhãn điểm, **không có hình dạng đảo** (đã biết, ghi ở docs). Ảnh không chứng minh được APK nào đã cài (nhánh WIP run 47013903865 hay bản khác); chủ dự án nói "đã cài APK" theo hướng dẫn phiên 36, nên coi là APK WIP `5b30581`. Mã tích hợp vào `main` giống nhánh WIP ở `MainActivity.kt`, `OfflineMbtilesDownloadWorker.kt`, manifest và Gradle (chép nguyên văn từ nhánh WIP).
- Chưa kiểm thử riêng: tải bị gián đoạn rồi tiếp tục (Range), mất mạng giữa chừng, thiếu dung lượng, SHA-256 sai, app bị kill khi đang tải, khởi động lại có nhớ lựa chọn Offline hay không.

## Việc đã làm

- Tích hợp vào `main`: `MainActivity.kt` (Online mặc định, Cài đặt Online/Offline, tải theo manifest schema v1, sáu nhãn đảo, `road-labels` z10–14), `OfflineMbtilesDownloadWorker.kt` (WorkManager foreground, Range resume, kiểm dung lượng 1,2 lần, SHA-256, atomic replace, giữ gói cũ), `AndroidManifest.xml` (foreground service dataSync), `build.gradle.kts` và `libs.versions.toml` (work-runtime-ktx 2.10.5, core-ktx 1.17.0).
- Workflow `android-online-offline-test.yml` nay chạy trên `main` khi `android/**` đổi (thêm kiểm tra APK có font Noto Sans và không chứa `.mbtiles`). Xoá `android-national-mbtiles-test.yml` vì APK không còn đóng gói sẵn MBTiles và không còn đường mã nguồn tương ứng.
- Docs: `docs/offline-download-and-island-labels.md` (hành vi, an toàn tải, release, giới hạn), đồng bộ `docs/sea-island-labels.md` (ba nhãn quần đảo bỏ hậu tố "(Việt Nam)" như bản đã thử), README (hướng dẫn tải APK mới).
- Không thay đổi: SKILL.md, 6 nhánh WIP, PR #1/#2, Release `data-latest`, secrets, quyền, cài đặt repo.

## Kết quả CI (commit `f53985f`)

- `android-build.yml` run (job 144046334614): **SUCCESS** 2 phút 35 giây.
- `android-online-offline-test.yml` run [47046162434](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47046162434) (job 144046334717): **SUCCESS** ~3 phút, head `main` `f53985f`. Cả 11 bước xanh: validate style JSON (nguồn, sáu nhãn đảo, ba nhãn quần đảo, `road-labels` minzoom 10, không có `installBundledOfflineTiles`), font Noto Sans đúng hash, `:app:assembleDebug`, APK có font và không chứa `.mbtiles`, upload artifact `navi-map-online-offline-debug-apk`.
- Giới hạn: CI xanh không thay cho thử thiết bị; APK build từ `main` (commit `f53985f`) chưa được cài trên máy — chủ dự án đã thử APK nhánh WIP, mã tương ứng chép nguyên văn.
- Phiên 36 đã xanh: `test-data-pipeline` 12/12 test, `audit-sea-island-labels` (MBTiles từ Release).

## Đang dở

- Xác nhận CI `f53985f`: ĐÃ XONG, xanh (xem Kết quả CI).
- `places.db` toàn quốc chưa sinh trong Actions; app chưa đọc places.db, chưa có màn hình tìm kiếm.
- Hình dạng đảo Hoàng Sa/Trường Sa: nền chỉ có nước; cần nguồn dữ liệu mở có giấy phép rõ ràng.
- Phủ dữ liệu phía đông Trường Sa (bounds đến 114,64°Đ, mục tiêu 117°20'Đ).

## Việc tiếp theo (ưu tiên)

1. **Chủ dự án cài APK build từ `main`** (artifact `navi-map-online-offline-debug-apk` của run mới nhất trong **Android Online default + Offline download CI**) để xác nhận bản `main` hoạt động giống bản WIP đã thử (tuỳ chọn).
2. **Tải và kiểm artifact `places.db`** của run [47060429472](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47060429472): đường dẫn này sinh places.db toàn quốc (22.471 địa danh ở lần chạy trước) sau khi sửa lỗi giải mã OPL `%xxxx%`; kiểm `places-db-summary.json` (đặc biệt `self_checks`, `query_diagnostics`, số địa danh) và SHA-256.
3. Sinh `places.db` toàn quốc chưa xong: **chưa phát hành gói**; cần quyết định gói riêng trong Release `data-latest` (đề xuất) sau khi run xanh.
4. Đọc `places.db` trong app (`feature:search`) và kiểm tìm kiếm có dấu/không dấu trên thiết bị.
5. Rà giấy phép/attribution DEM trước khi làm `terrain.mbtiles`.
6. Giữ 6 nhánh WIP; PR #1/#2 đã đóng (phiên 38).
2. **Sinh `places.db` toàn quốc trong Actions**: workflow thủ công tải `vietnam-261127.osm.pbf` (Geofabrik, MD5 sidecar), `osmium tags-filter ... n/place`, `osmium cat -f opl | python3 data-pipeline/scripts/build-places-db.py - places.db`; ghi số bản ghi, kích thước, `PRAGMA integrity_check`, thử vài truy vấn ("ha noi", "Đà Nẵng", "bac ninh"); upload artifact 3 ngày (không commit).
3. Đọc `places.db` trong app (`feature:search`/màn hình tìm kiếm), kiểm có dấu/không dấu trên thiết bị; quyết định gói `places.db` riêng trong Release (đề xuất).
4. Phủ phía đông Trường Sa: dùng SEA extract bbox `114.65,6.0,117.4,12.5` đã audit (smart extract, check-refs -r PASS) để thử Planetiler, đo bounds/tile/kích thước; không merge PBF mù quáng.
5. Hình dạng đảo từ nguồn mở có giấy phép rõ ràng; license audit riêng.
6. DEM/`terrain.mbtiles` sau license audit; sau đó GĐ4 (3D).
7. Xử lý PR #1/#2 và 6 nhánh WIP đã lỗi thời (đề xuất đóng PR #1/#2 vì nội dung đã vào `main`; xoá nhánh chỉ khi chủ dự án đồng ý).

## Thao tác chủ dự án

- Tuỳ chọn, để nghiệm thu bền vững: thử tải Offline khi mạng yếu hoặc ngắt Wi-Fi giữa chừng rồi bật lại, kiểm tra tải có tiếp tục; xoá dữ liệu Offline rồi tải lại; tắt hẳn app rồi mở lại xem còn ở chế độ Offline. Báo kết quả ngắn gọn.
- Không cần gửi mật khẩu/token.

## Quyết định đang chờ

1. Đóng PR #1/#2 (đề xuất: đóng vì đã thay bằng mã trên `main`) — thao tác nhìn thấy với người khác nên cần chủ dự án đồng ý.
2. Gói `places.db` phát hành riêng trong Release `data-latest` hay kèm MBTiles (đề xuất: riêng). PR #1/#2 đã đóng ở phiên 38.

## Giai đoạn và cổng

- GĐ0: ĐẠT.
- GĐ1: đang làm — dữ liệu z0–14 đã phát hành; `places.db` có pipeline + test, chưa sinh toàn quốc; `terrain.mbtiles` chưa có; hình đảo chưa có.
- GĐ2: ĐẠT PHẦN LÕI — tải gói từ Release rồi chạy offline bằng MBTiles đã được chủ dự án xác nhận trên Android thật (airplane mode, nhiều mức zoom). Chưa làm `LocalTileServer`/`SourceResolver` theo SKILL §3.3 (app dùng `mbtiles://` của MapLibre Native); chưa test các lỗi biên.
- GĐ3: một phần — tải nền, Range/resume, SHA-256, giữ gói cũ, xoá gói, offline-only chưa có (chế độ Offline vẫn gọi manifest khi bấm tải); search/GPS/địa điểm lưu chưa có.
- GĐ4–GĐ6: chưa bắt đầu.

## Nhật ký 10 phiên gần nhất

- Phiên 37: chủ dự án xác nhận APK Online/Offline trên Android thật; tích hợp app vào `main`.
- Phiên 36: đối soát ba tệp, sửa workflow tải MBTiles từ Release, thêm pipeline `places.db` + test.
- Phiên 35: phát hành gói Offline `data-latest` (385,6 MB) và manifest.
- Phiên 34: app WIP mặc định Online, tải Offline từ Cài đặt, sáu nhãn đảo; CI xanh.
- Phiên 33: tinh gọn còn ba nhãn biển đảo, build APK quốc gia SUCCESS.
- Phiên 32: audit geometry 64 candidate `name:vi`, sửa exporter.
- Phiên 31: smart extract + candidate check-refs PASS.
- Phiên 30: khôi phục kết nối Geofabrik, audit chạy lại.
- Phiên 29: rà 28 candidate, thêm `check-refs -r` cho nguồn.
- Phiên 28: overlap QA SEA/Vietnam PASS, gia cố comparator.
