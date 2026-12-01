# Benchmark MBTiles toàn quốc zoom 0–14

## Mục tiêu
Đo tác động khi nâng dữ liệu MBTiles từ z0–11 lên z0–14, không thay thế gói đang dùng và không ghi dữ liệu lớn vào Git.

## Cấu hình
- Nguồn cố định: Geofabrik Vietnam snapshot `vietnam-261127.osm.pbf`, kiểm MD5 sidecar và ghi SHA-256.
- Planetiler OpenMapTiles v3.16, image pin digest, 4 CPU, Docker RAM cap 12 GiB, JVM heap 8 GiB.
- Toàn bộ PBF Việt Nam, không cắt vùng; zoom 0–14.
- Workflow manual-only, timeout 240 phút, permissions chỉ `contents: read`.
- MBTiles chỉ upload artifact nếu không vượt 450 MiB; nếu lớn hơn chỉ upload diagnostics. Ngưỡng được nâng sau lần chạy đầu tạo MBTiles 385.613.824 byte (~367,7 MiB), vượt ngưỡng 350 MiB.

## QA
- Kiểm tra SQLite integrity, metadata bắt buộc, tile count, zoom distribution, vector layers.
- Giải mã mẫu 3×3 tile quanh Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP.HCM tại từng zoom 10–14.
- Đếm tile có `transportation_name`, số road features và số feature có `name:vi`, `name`, `name:latin` hoặc `ref`; lưu tối đa 8 tên mẫu.
- Đây là phép đo độ phủ dữ liệu MVT, không chứng minh Android render, glyph offline hay mọi tuyến đường đều có tên.

## Chạy
Mở GitHub Actions → workflow **National MBTiles zoom 0-14 benchmark (manual)** → chọn nhánh `wip/2026-12-01-national-z14-benchmark` → Run workflow.

## Tiêu chí quyết định
Sau khi có kết quả, so sánh kích thước, thời gian, peak memory sample, disk sample và số named features ở 5 đô thị. Nếu runner thất bại hoặc MBTiles vượt ngưỡng artifact, không hạ zoom âm thầm; xem diagnostics rồi đề xuất chia vùng/zoom nếu cần.

## Trạng thái
Lần chạy thứ 2 (2026-12-01) hoàn tất: Planetiler z0–14 thành công trong 221 giây; MBTiles 385.613.824 byte, SQLite integrity OK, 482.712 tiles. Lấy mẫu 5 đô thị cho thấy dữ liệu đường có tên đến z14. Artifact đầu tiên chỉ chứa diagnostics vì MBTiles vượt ngưỡng 350 MiB; ngưỡng đã được nâng lên 450 MiB để lần chạy kế tiếp lưu cả MBTiles. Chưa có APK z14 và chưa kiểm thử offline trên thiết bị.
