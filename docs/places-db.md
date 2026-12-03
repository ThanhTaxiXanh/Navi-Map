# places.db — chỉ mục tìm kiếm địa danh tiếng Việt

Tài liệu này ghi thiết kế và cách dựng `places.db` (hạng mục GĐ1 trong SKILL.md
mục 3.2). Đây là phần **pipeline dữ liệu**: app Android chưa đọc places.db.

## Đầu vào

`data-pipeline/scripts/build-places-db.py` đọc luồng OPL của Osmium. Để tiết kiệm
thời gian, lọc trước bằng `osmium tags-filter`:

```bash
osmium tags-filter vietnam-261127.osm.pbf n/place -o places.osm.pbf
osmium cat -f opl places.osm.pbf \
  | python3 data-pipeline/scripts/build-places-db.py - data-pipeline/out/places.db
```

Chỉ node mang thẻ `place` và có `name` được đưa vào chỉ mục; way/relation bị bỏ
qua vì chưa có toạ độ điểm đại diện đáng tin cậy. Bản ghi cách nhau bằng dòng.

**Giải mã OPL:** chuỗi trong OPL được escape thành `%xxxx%` với `xxxx` là hex của
**Unicode code point** (1–6 chữ số), không phải byte UTF-8 — xem
https://osmcode.org/opl-file-format/. Ví dụ "Hà Nội" là
`H%E0%%20%N%1ED9%i`; dấu cách luôn bị escape nên trường `T` không chứa dấu cách.
`decode_opl()` giải mã từng chuỗi con, `parse_tags()` tách cặp `key=value` bằng dấu
phẩy trước khi giải mã. Dùng `urllib.parse.unquote` (kiểu UTF-8 byte) sẽ làm hỏng
tên tiếng Việt — lỗi này đã xảy ra ở run `47047751572` và được sửa ở `ec47571`.

## Lược đồ

Bảng `places`: `id`, `osm_type`, `osm_id`, `name`, `name_vi`, `display_name`,
`place_type`, `admin_level`, `lat`, `lon`, `rank`, `search_terms`
(duy nhất theo `osm_type` + `osm_id`).

Bảng ảo `places_fts` (FTS5, external content trỏ về `places`) gồm `name`,
`name_vi`, `search_terms`, tokenizer `unicode61 remove_diacritics 2`.

Bảng `metadata`: `schema_version`, `source`, `created_at`, `place_count`,
`normalization`, `tokenizer`, `rank`.

## Chuẩn hóa tiếng Việt

`normalize_vi()` thực hiện theo thứ tự: Unicode NFC → `casefold()` → `đ`→`d` →
NFD và bỏ dấu tổ hợp → NFC → gộp khoảng trắng. Nhờ vậy "Hà Nội", "HÀ NỘI",
"Ha\u0300 No\u0323\u0302i" và "ha noi" tìm ra cùng một kết quả; tên gốc vẫn được
lưu nguyên trong cột `name`/`name_vi`.

Các khóa tên được đưa vào `search_terms`: `name`, `name:vi`, `name:latin`,
`official_name`, `short_name`, `alt_name`, `old_name`, `loc_name`.

## Xếp hạng

`rank = trọng số theo place + max(0, 10 - admin_level) * 25`. Trọng số nằm trong
`PLACE_WEIGHTS` (city 1000, town 800, village 600, island 700, …). Kết quả tìm
kiếm sắp xếp theo `rank` giảm dần, rồi theo tên.

## Truy vấn

`build_match_query()` chuẩn hóa câu tìm kiếm và đóng thành một cụm FTS5, tránh
lỗi cú pháp khi người dùng gõ ký tự đặc biệt; `search()` trả về tối đa `limit`
bản ghi. Hai hàm này là điểm vào để app dùng lại cùng quy tắc.

## Kiểm thử

`data-pipeline/tests/test_build_places_db.py` chạy bằng workflow
`.github/workflows/test-data-pipeline.yml` (Python 3.12, không cần mạng): chuẩn
hóa có dấu/không dấu/NFD/chữ hoa, lọc đúng node hợp lệ, metadata, tìm theo cụm
một phần, thứ tự theo `rank`, truy vấn rỗng và dựng lại tệp.

## Chạy trong GitHub Actions

Workflow `.github/workflows/build-places-db.yml` (manual-only) làm toàn bộ chuỗi:

1. Cài `osmium-tool 1.16.0-1build1`, chạy unit test và `py_compile` trước khi tải dữ liệu.
2. Tải `vietnam-261127.osm.pbf` cùng sidecar `.md5` từ Geofabrik (retry 8 lần, kiểm md5 và ghi SHA-256).
3. `osmium tags-filter vietnam-261127.osm.pbf n/place -o places-nodes.osm.pbf`, ghi `fileinfo`.
4. `osmium cat -f opl places-nodes.osm.pbf | build-places-db.py - places.db`.
5. Kiểm `PRAGMA integrity_check`, `schema_version`, số địa danh, phân bố `place`, rồi chạy truy vấn mẫu (`ha noi`, `Hà Nội`, `da nang`, `bac ninh`, `sai gon`, `phu quoc`, `đà lạt`) qua chính hàm `search()` của script.
6. Upload artifact `navi-map-places-db` (places.db, `places-db-summary.json`, các tệp SHA-256/MD5/fileinfo) giữ 7 ngày.

Cách chạy bằng điện thoại: tab **Actions** → **Build places.db from Geofabrik snapshot (manual)** → **Run workflow** → chọn `main` → **Run workflow**.

## Kết quả lần chạy đầu (2026-12-03)

Run `47060429472` (attempt 2, job `144095532749`) SUCCESS:

- places.db: **22.471 địa danh, 3.117.056 bytes**, SHA-256 `9e239223666b89b45afdfcbeea086f6791ce4d25e96704ca6d0ee5c14e21e694`, artifact `navi-map-places-db` (ID 15696239219, giữ 7 ngày).
- Phân bố: village 8.714, neighbourhood 4.417, hamlet 3.251, quarter 3.228, town 1.293, suburb 1.151, city 139, locality 118, square 53, city_block 41.
- Tự nhất quán FTS: 5/5 địa danh lấy từ DB tìm lại đúng `osm_id`.
- `query_diagnostics` (đếm / mẫu): `ha noi` 1 → "Hà Nội"; `Hà Nội` 1; `da nang` 3; `bac ninh` 3; `sai gon` 2 → "Thành phố Hồ Chí Minh", "Sài Gòn"; `phu quoc` 1; `đà lạt` 5.
- Run `47047751572` (attempt 1) đỏ ở cổng tên cố định và run `47060429472` attempt 1 đỏ do Geofabrik từ chối kết nối — cả hai đã được xử lý (cổng tự nhất quán + rerun).
- Phát hành: run `47071857644` (job `144133019851`) SUCCESS 9s, sau đó run `47072239671` (job `144134331422`) SUCCESS 6s bổ sung manifest. Release [`data-latest`](https://github.com/ThanhTaxiXanh/Navi-Map/releases/tag/data-latest) có `places.db` 3.117.056 bytes (digest `sha256:9e2392…e694` khớp), `places-manifest.json` 649 bytes (`schema_version` 1, `place_count` 22.471, `sha256`, `download_url`, `license`, `attribution`), `places-db-summary.json` 3.944 bytes, `places.db.sha256` 84 bytes; asset MBTiles cũ vẫn nguyên.
- Tải: `https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/places.db`; app nên đọc `places-manifest.json` trước, so `sha256`/`size_bytes` với tệp tải rồi mới dùng. Workflow **Publish places.db to Release data-latest** tải artifact của run `build-places-db.yml` thành công gần nhất, kiểm lại trong bản publish, ghi manifest rồi `gh release upload data-latest ... --clobber`.

## Trạng thái và giới hạn (phiên 40)

- Đã có: script dựng places.db, chuẩn hóa, xếp hạng, kiểm thử; workflow sinh places.db toàn quốc; workflow phát hành vào Release `data-latest` + `places-manifest.json`; **app đọc places.db**: `PlacesQuery` (chuẩn hóa + `buildLikePattern`, có unit test JVM), `PlacesIndex` (kiểm schema, tìm theo `search_terms`), `PlacesDownload` (hợp đồng Release), mục **⚙ Cài đặt → Tìm kiếm địa danh** (tải/xóa, tiến độ, lỗi), ô tìm kiếm + gợi ý trên bản đồ, ghim địa danh + camera (source/layer `vn-selected-place`).
- **Vì sao app không dùng `places_fts`:** SQLite của Android không ổn định về module/tokenizer FTS5 (`unicode61 remove_diacritics 2`) — truy vấn `MATCH` trên máy thật trả lỗi và UI im lặng (phiên 41). App tìm bằng `search_terms LIKE '%<truy vấn đã chuẩn hóa>%' ESCAPE '\'` rồi `ORDER BY rank DESC`; bảng FTS5 vẫn giữ trong DB cho công cụ trên máy tính và cho tương lai. Lỗi tìm kiếm nay hiện thẳng dưới ô tìm kiếm ("Lỗi tìm kiếm: …").
- places.db không commit vào Git; app tải từ Release rồi kiểm SHA-256 trước khi dùng (không nhúng APK; CI chặn APK chứa `places.db`/`.mbtiles`).
- Chưa kiểm chứng trên thiết bị: gõ có dấu/không dấu, gõ sai dấu, ký tự đặc biệt, ghim sau khi đổi Online/Offline (ghim bị mất khi đổi style vì source được tạo lại), tải lỗi/mất mạng.
- Dữ liệu OpenStreetMap (ODbL 1.0); app hiển thị attribution © OpenStreetMap contributors.

