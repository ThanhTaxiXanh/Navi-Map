# Navi-Map — Bản đồ Việt Nam

Navi-Map là dự án ứng dụng bản đồ Việt Nam ưu tiên Android, hướng tới hoạt động online và offline. Dự án dùng dữ liệu OpenStreetMap và các thành phần mã nguồn mở; chế độ 3D và iOS được triển khai ở các giai đoạn sau.

## Trạng thái

- Giai đoạn hiện tại: GĐ1 — Dữ liệu.
- GĐ0 đạt: Android debug APK build thành công trên GitHub Actions; chủ dự án đã cài trên Android thật và xác nhận bản đồ hiển thị.
- Benchmark dữ liệu: vùng Bắc Giang–Bắc Ninh (MBTiles 700 KiB, 33 tiles) và toàn quốc z0–14 (MBTiles 385.613.824 bytes, 482.712 tiles, 16 lớp vector, SQLite integrity ok) đều thành công.
- Gói dữ liệu Offline quốc gia z0–14 và manifest đã phát hành công khai tại Release `data-latest` (xem mục dưới).
- APK trên `main` hiện **đóng gói sẵn** MBTiles quốc gia (build bằng workflow thủ công). Chủ dự án đã xác nhận nhãn đường/đơn vị hành chính tiếng Việt và bản đồ vẫn chạy khi bật chế độ máy bay.
- Nhánh WIP `wip/2026-12-03-online-offline-islands`: app mặc định dùng bản đồ Online (OpenFreeMap) và tải gói Offline từ Release theo yêu cầu. CI xanh nhưng **chưa merge vào `main`** và **chưa kiểm thử trên thiết bị**.

## Gói dữ liệu Offline (Release `data-latest`)

https://github.com/ThanhTaxiXanh/Navi-Map/releases/tag/data-latest

| Asset | Dung lượng | SHA-256 |
|---|---|---|
| `vietnam-national-z0-14.mbtiles` | 385.613.824 bytes | `46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506` |
| `manifest.json` | 1.727 bytes | `c253d68f4d0e76c419f2b21dce82e07b39a018dec759b6d7e945f393aef199df` |
| `NOTICE.txt` | 595 bytes | `f76bfd3d9954425109fb108e16b718e9a04feb88daa8af85a77e0995c2c2da9f` |

Manifest theo `schema_version: 1` (package_id, data_version, file, size_bytes, sha256, bounds, min/max zoom, vector_layers, license, attribution, download_url). Nguồn: Geofabrik Vietnam / OpenStreetMap snapshot 2026-11-27, bounds `100.60679,6.21835,114.64079,23.50247`.

**Giới hạn độ phủ:** bounds dừng ở khoảng 114,64°Đ nên chưa phủ hết phần phía đông Trường Sa tới 117°20'Đ. Gói dữ liệu không có đường biên biển hay đường yêu sách chủ quyền; nhãn đảo trong app là lớp phủ điểm, không phải hình dạng đảo.

## Tải APK thử nghiệm trên điện thoại Android

1. Mở tab **Actions** của repository.
2. Chọn workflow **Android CI**, mở lần chạy xanh gần nhất.
3. Kéo xuống **Artifacts**, tải `navi-map-debug-apk`, giải nén và chạm tệp APK.
4. Nếu Android hỏi, cho phép cài từ nguồn này rồi quay lại cài tiếp.
5. Đây là bản debug thử nghiệm (không ký phát hành) và artifact chỉ lưu 14 ngày; hết hạn thì chạy lại workflow.

## APK thử nghiệm MBTiles toàn quốc + nhãn tiếng Việt

Workflow **Android national MBTiles + Vietnamese labels test** tải MBTiles trực tiếp từ Release `data-latest`, kiểm SHA-256 và đối chiếu `manifest.json`, đóng gói cùng font Noto Sans (OFL) rồi build APK. Workflow chạy khi `MainActivity.kt` hoặc chính workflow thay đổi trên `main`, và có thể chạy tay. Lần chạy thành công gần nhất từ mã nguồn `main`: [run 46648177401](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46648177401).

Cách chạy bằng điện thoại:

1. Mở tab **Actions** → **Android national MBTiles + Vietnamese labels test**.
2. Chạm **Run workflow** → chọn nhánh `main` → **Run workflow**.
3. Chờ job xanh, tải artifact `navi-map-national-z14-vietnamese-label-test-apk`, giải nén và cài (gỡ bản cũ nếu Android báo xung đột chữ ký).
4. Bật chế độ máy bay, mở app và kiểm tra nhãn đường tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng, TP.HCM ở zoom 9–14, cùng ba nhãn Biển Đông, Quần đảo Hoàng Sa, Quần đảo Trường Sa.

APK này chứa toàn bộ MBTiles quốc gia nên dung lượng lớn; bản app trên nhánh WIP chuyển sang tải dữ liệu theo yêu cầu để APK nhẹ hơn.

## Benchmark dữ liệu (chạy thủ công)

Workflow **Data benchmark (manual)** dùng Geofabrik Vietnam snapshot và Planetiler OpenMapTiles đã pin digest để dựng MBTiles khu vực Bắc Giang–Bắc Ninh. Workflow **National MBTiles zoom 0-14 benchmark (manual)** dựng MBTiles toàn quốc z0–14. Cả hai không publish dữ liệu và chỉ có quyền đọc repository; artifact benchmark chỉ lưu 3 ngày nên không dùng làm nguồn phân phối — nguồn phân phối là Release `data-latest`.

Chi tiết cấu hình, nguồn dữ liệu và tiêu chí kiểm tra: [docs/data-pipeline-benchmark.md](docs/data-pipeline-benchmark.md).

## places.db — tìm kiếm địa danh

`data-pipeline/scripts/build-places-db.py` dựng `places.db` (SQLite FTS5) với chuẩn hóa tiếng Việt có dấu/không dấu và xếp hạng theo loại địa điểm. Pipeline và kiểm thử đã có; app chưa đọc places.db. Chi tiết: [docs/places-db.md](docs/places-db.md).

## Tài liệu dự án

- [SKILL.md](SKILL.md): kiến trúc, quy tắc kỹ thuật và quy trình làm việc.
- [Memory.md](Memory.md): kế hoạch, quyết định và trạng thái task.
- [HandoverDocument.md](HandoverDocument.md): bàn giao phiên gần nhất.
- [docs/sea-island-labels.md](docs/sea-island-labels.md): nguồn và giới hạn của ba nhãn biển đảo.
- [docs/archive/handover-sessions-1-35.md](docs/archive/handover-sessions-1-35.md): bàn giao các phiên 1–35.

## Công nghệ

- Android: Kotlin, Jetpack Compose, MapLibre Native.
- 3D: WebView local, MapLibre GL JS và three.js.
- Dữ liệu: OpenStreetMap, MBTiles, SQLite/FTS5.
- CI: GitHub Actions.

## Nguyên tắc dữ liệu và bảo mật

- Luôn hiển thị attribution theo giấy phép của từng nguồn: © OpenStreetMap contributors, © OpenMapTiles, và OpenFreeMap khi dùng tile online của họ.
- Không đưa MBTiles, cơ sở dữ liệu lớn, keystore, token hoặc secrets vào Git.
- Ký APK phát hành bằng GitHub Actions Secrets; không lưu keystore trong repository công khai.
- Chỉ phân phối dữ liệu khi đã kiểm tra giấy phép và checksum.

## Build Android

Workflow **Android CI** tự chạy khi có thay đổi trong `android/**` hoặc chính workflow đó. CI build `:app:assembleDebug` và lưu artifact 14 ngày. Workflow **Test data pipeline** chạy unit test Python cho `data-pipeline/**`.

## Giấy phép

Giấy phép của mã nguồn và dữ liệu sẽ được công bố sau khi rà soát quyền sử dụng từng thành phần. Dữ liệu OpenStreetMap (ODbL 1.0) và các nguồn bên thứ ba có điều khoản riêng.
