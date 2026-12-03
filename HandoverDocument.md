Trạng thái: ĐÃ BÀN GIAO — phiên 39 (2026-12-03). `places.db` toàn quốc đã sinh đúng và đã phát hành vào Release `data-latest` (commit `3bd3359`, CI xanh). PR #1/#2 đã đóng.

Phiên số: 39 · AI/mode: auto · Ngày: 2026-12-03
Main HEAD đầu phiên: `b645fa8`. Commit chính: `b059759` (sửa giải mã OPL), `3bd3359` (phát hành places.db). Bàn giao phiên 1–35: [docs/archive/handover-sessions-1-35.md](docs/archive/handover-sessions-1-35.md). Đối soát chi tiết phiên 36–38 ghi ở Memory.md.

## Việc đã làm (phiên 38–39)

- **Đóng PR #1/#2** theo yêu cầu chủ dự án (nội dung đã ở `main`); 6 nhánh WIP giữ nguyên.
- **Workflow sinh places.db** `.github/workflows/build-places-db.yml` (manual-only): osmium 1.16.0-1build1 → tải `vietnam-261127.osm.pbf` + MD5 → `tags-filter n/place` → `osmium cat -f opl | build-places-db.py` → kiểm integrity/schema/số địa danh/place type → 5 địa danh tự nhất quán (tìm lại đúng `osm_id`) → 7 truy vấn mẫu ghi chẩn đoán, cổng ≥5/7 → artifact `navi-map-places-db` 7 ngày.
- **Sửa lỗi thật**: OPL escape là `%xxxx%` theo **Unicode code point** (1–6 chữ số, dấu cách luôn escape), không phải UTF-8 byte; script cũ dùng `urllib.parse.unquote` nên tên hỏng ("Sài Gòn" → `Sài %Gòn`) và "ha noi" không khớp. Đã thay bằng `decode_opl()` + regex `%([0-9a-fA-F]{1,6})%`, `parse_tags()` giải mã key/value; fixture test đổi sang OPL thật; thêm `DecodeOplTest`.
- **Phát hành** `.github/workflows/publish-places-db.yml` (manual-only): `gh api` tìm run `build-places-db.yml` thành công gần nhất → `gh run download navi-map-places-db` → kiểm integrity/schema/`place_count`/chẩn đoán trong bản publish → `gh release upload data-latest places.db places-db-summary.json places.db.sha256 --clobber` → in asset size/digest.

## Kết quả (bằng chứng)

- `test-data-pipeline` run [47060355903](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47060355903): SUCCESS, 15 test PASS.
- `build-places-db.yml` run [47060429472](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/47060429472) attempt 2 (job 144095532749): SUCCESS 2m38s. places.db: **22.471 địa danh, 3.117.056 bytes**, SHA-256 `9e239223666b89b45afdfcbeea086f6791ce4d25e96704ca6d0ee5c14e21e694`; tự nhất quán 5/5; chẩn đoán: `ha noi` 1 → "Hà Nội", `Hà Nội` 1, `da nang` 3, `bac ninh` 3, `sai gon` 2 → "Thành phố Hồ Chí Minh"/"Sài Gòn", `phu quoc` 1, `đà lạt` 5.
- `publish-places-db.yml` run 47071857644 (job 144133019851): SUCCESS 9s. Release [data-latest](https://github.com/ThanhTaxiXanh/Navi-Map/releases/tag/data-latest) có thêm asset `places.db` 3.117.056 bytes (digest khớp), `places-db-summary.json` 3.944 bytes, `places.db.sha256` 84 bytes; asset cũ `vietnam-national-z0-14.mbtiles` 385.613.824 bytes vẫn nguyên.
- Lỗi hạ tầng đã xử lý: attempt 1 của run 47060429472 đỏ vì `curl: (7) Failed to connect to download.geofabrik.de` (exit 7, sau 8 retry nội bộ) — đã rerun 1 lần, không phải lỗi mã.

## Đang dở

- App **chưa đọc** `places.db`: chưa có module đọc FTS5, chưa có màn hình tìm kiếm/gợi ý.
- Chưa có manifest riêng cho places.db (schema/download_url/sha256) và chưa quyết định app tải từ Release hay đóng gói trong APK (3,1 MB).
- Chưa thử trên thiết bị: tìm kiếm có dấu/không dấu, gõ sai dấu, ký tự đặc biệt.

## Việc tiếp theo (ưu tiên)

1. **Đọc `places.db` trong app** (`android/core/data` + `feature:search`): tải từ Release `data-latest` (hoặc assets) và kiểm SHA-256 theo cách `OfflineMbtilesDownloadWorker` đang làm; thêm test JVM với DB nhỏ; CI Android xanh là bằng chứng, chưa thay thế thử thiết bị.
2. Manifest/gói riêng cho places.db: `places-manifest.json` (schema_version, file, size_bytes, sha256, place_count, source) trong Release `data-latest` để app kiểm trước khi dùng.
3. Ô/thanh tìm kiếm địa danh: gợi ý từ FTS5, chọn gợi ý thì di chuyển camera bản đồ; kiểm tiếng Việt có dấu/không dấu trên máy thật.
4. Rà giấy phép/attribution DEM trước khi làm `terrain.mbtiles`.
5. Giữ 6 nhánh WIP (đã đóng PR #1/#2).

## Thao tác chủ dự án

- Tuỳ chọn: tải `places.db` từ Release `data-latest` về máy, mở bằng một app SQLite để xem nhanh vài địa danh; hoặc đợi bản app đọc DB rồi thử tìm kiếm trên điện thoại.
- Không cần gửi mật khẩu/token.

## Giai đoạn và cổng

- GĐ0: ĐẠT.
- GĐ1: gần đạt — dữ liệu z0–14 đã phát hành; **`places.db` toàn quốc ĐÃ sinh + ĐÃ phát hành** (22.471 địa danh); còn app đọc places.db, `terrain.mbtiles`, hình đảo.
- GĐ2: ĐẠT PHẦN LÕI — tải gói từ Release rồi chạy offline bằng MBTiles đã được chủ dự án xác nhận trên Android thật (airplane mode, nhiều mức zoom). Chưa làm `LocalTileServer`/`SourceResolver` theo SKILL §3.3 (app dùng `mbtiles://` của MapLibre Native); chưa test các lỗi biên.
- GĐ3: một phần — tải nền, Range/resume, SHA-256, giữ gói cũ, xoá gói, offline-only chưa có (chế độ Offline vẫn gọi manifest khi bấm tải); search/GPS/địa điểm lưu chưa có.
- GĐ4–GĐ6: chưa bắt đầu.

## Nhật ký 10 phiên gần nhất

- Phiên 39: phát hành `places.db` (22.471 địa danh) vào Release `data-latest`; xác minh asset qua API.
- Phiên 38: đóng PR #1/#2; sinh `places.db` toàn quốc; tìm ra và sửa lỗi giải mã OPL `%xxxx%`.
- Phiên 37: chủ dự án xác nhận APK Online/Offline trên Android thật; tích hợp app vào `main`.
- Phiên 36: đối soát ba tệp, sửa workflow tải MBTiles từ Release, thêm pipeline `places.db` + test.
- Phiên 35: phát hành gói Offline `data-latest` (385,6 MB) và manifest.
- Phiên 34: app WIP mặc định Online, tải Offline từ Cài đặt, sáu nhãn đảo; CI xanh.
- Phiên 33: tinh gọn còn ba nhãn biển đảo, build APK quốc gia SUCCESS.
- Phiên 32: audit geometry 64 candidate `name:vi`, sửa exporter.
- Phiên 31: smart extract + candidate check-refs PASS.
- Phiên 30: khôi phục kết nối Geofabrik, audit chạy lại.
