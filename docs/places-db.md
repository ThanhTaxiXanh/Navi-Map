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
qua vì chưa có toạ độ điểm đại diện đáng tin cậy. Bản ghi cách nhau bằng dòng,
dữ liệu OPL percent-encoding được giải mã trước khi lưu.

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

## Trạng thái và giới hạn

- Đã có: script dựng places.db, quy tắc chuẩn hóa, xếp hạng, kiểm thử tự động.
- Chưa có: sinh places.db toàn quốc trong Actions, đóng gói/ký gói dữ liệu,
  đọc places.db trong app, tìm kiếm trên giao diện.
- Dữ liệu là OpenStreetMap (ODbL 1.0); khi phân phối phải kèm attribution
  © OpenStreetMap contributors.
