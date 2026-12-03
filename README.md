# Navi-Map — Bản đồ Việt Nam

Navi-Map là dự án ứng dụng bản đồ Việt Nam ưu tiên Android, hướng tới hoạt động online và offline. Dự án dùng dữ liệu OpenStreetMap và các thành phần mã nguồn mở; chế độ 3D và iOS được triển khai ở các giai đoạn sau.

## Trạng thái

- Giai đoạn hiện tại: GĐ1 — Dữ liệu; GĐ2 đạt phần lõi offline (xem dưới).
- GĐ0 đạt: Android debug APK build thành công trên GitHub Actions; chủ dự án đã cài trên Android thật và xác nhận bản đồ hiển thị.
- Benchmark dữ liệu: vùng Bắc Giang–Bắc Ninh (MBTiles 700 KiB, 33 tiles) và toàn quốc z0–14 (MBTiles 385.613.824 bytes, 482.712 tiles, 16 lớp vector, SQLite integrity ok) đều thành công.
- Gói dữ liệu Offline quốc gia z0–14 và manifest đã phát hành công khai tại Release `data-latest` (xem mục dưới).
- `places.db` (tìm kiếm địa danh, 3,1 MB) đã phát hành trong cùng Release `data-latest`; **app đọc tệp này**: mục **⚙ Cài đặt → Tìm kiếm địa danh → Tải dữ liệu tìm kiếm (3 MB)**, rồi gõ vào ô **Tìm địa danh** trên bản đồ để gợi ý, chạm gợi ý để ghim và di chuyển camera (có dấu hay không dấu đều được).
- **App trên `main`:** mặc định dùng bản đồ Online (OpenFreeMap); vào **⚙ Cài đặt → Tải bản đồ Offline** để tải gói từ Release (tải nền, tiếp tục khi gián đoạn, kiểm SHA-256), sau đó chọn **Dùng Offline**. APK không chứa MBTiles.
- **Đã kiểm chứng trên Android thật (chủ dự án, 2026-12-03):** cài APK, tải gói Offline thành công, chế độ OFFLINE chạy bình thường ở nhiều mức zoom khi bật chế độ máy bay; thấy nhãn đường tiếng Việt, nhãn Quần đảo Hoàng Sa/Trường Sa và các đảo chính. **Chưa kiểm thử:** tải bị gián đoạn rồi tiếp tục, mất mạng giữa chừng, thiếu dung lượng, hash sai, app bị kill khi đang tải.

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

Workflow **Android Online default + Offline download CI** (và **Android CI**) tự chạy khi `android/**` đổi trên `main`, cũng chạy tay được. Bản này là APK đầy đủ tính năng hiện có.

1. Mở tab **Actions** → **Android Online default + Offline download CI**, mở lần chạy xanh gần nhất (hoặc chạm **Run workflow** → nhánh `main`).
2. Kéo xuống **Artifacts**, tải `navi-map-online-offline-debug-apk`, giải nén và chạm tệp APK. Gỡ bản cũ trước nếu Android báo xung đột chữ ký.
3. Nếu Android hỏi, cho phép cài từ nguồn này rồi quay lại cài tiếp.
4. Mở app (mặc định Online). Muốn dùng Offline: **⚙ Cài đặt → Tải bản đồ Offline** (khoảng 386 MB, nên dùng Wi-Fi), chờ báo xác minh SHA-256 thành công, chọn **Dùng Offline**.
5. Muốn tìm địa danh: **⚙ Cài đặt → Tìm kiếm địa danh → Tải dữ liệu tìm kiếm (3 MB)** (kiểm SHA-256), rồi gõ vào ô **Tìm địa danh** trên bản đồ (gõ "ha noi" cũng ra Hà Nội) và chạm gợi ý để ghim.
6. Đây là bản debug thử nghiệm (không ký phát hành) và artifact chỉ lưu 14 ngày; hết hạn thì chạy lại workflow.

Chi tiết hành vi, an toàn tải và giới hạn: [docs/offline-download-and-island-labels.md](docs/offline-download-and-island-labels.md).

## Benchmark dữ liệu (chạy thủ công)

Workflow **Data benchmark (manual)** dùng Geofabrik Vietnam snapshot và Planetiler OpenMapTiles đã pin digest để dựng MBTiles khu vực Bắc Giang–Bắc Ninh. Workflow **National MBTiles zoom 0-14 benchmark (manual)** dựng MBTiles toàn quốc z0–14. Cả hai không publish dữ liệu và chỉ có quyền đọc repository; artifact benchmark chỉ lưu 3 ngày nên không dùng làm nguồn phân phối — nguồn phân phối là Release `data-latest`.

Chi tiết cấu hình, nguồn dữ liệu và tiêu chí kiểm tra: [docs/data-pipeline-benchmark.md](docs/data-pipeline-benchmark.md).

## places.db — tìm kiếm địa danh

`data-pipeline/scripts/build-places-db.py` dựng `places.db` (SQLite FTS5) với chuẩn hóa tiếng Việt có dấu/không dấu và xếp hạng theo loại địa điểm. Workflow **Build places.db from Geofabrik snapshot (manual)** đã sinh places.db toàn quốc: **22.471 địa danh, 3.117.056 bytes**, SHA-256 `9e239223666b89b45afdfcbeea086f6791ce4d25e96704ca6d0ee5c14e21e694` (artifact `navi-map-places-db`, run 47060429472). Tìm kiếm đã đúng: "ha noi" → Hà Nội, "bac ninh" → Bắc Ninh, "sai gon" → TP. Hồ Chí Minh/Sài Gòn, "da nang", "phu quoc", "đà lạt" đều có kết quả. Workflow **Publish places.db to Release data-latest** đưa file này vào Release để app tải. App chưa đọc places.db. Chi tiết: [docs/places-db.md](docs/places-db.md).

| Asset trong Release `data-latest` | Dung lượng | SHA-256 |
|---|---|---|
| `places.db` | 3.117.056 bytes | `9e239223666b89b45afdfcbeea086f6791ce4d25e96704ca6d0ee5c14e21e694` |
| `places-manifest.json` | 649 bytes | (schema_version 1, place_count 22.471, download_url, license) |
| `places.db.sha256` | 84 bytes | `724c85e7c6e76ed196de8ad70280ad17302f71ef0ee336e22bc785d7373e9b09` |
| `places-db-summary.json` | 3.944 bytes | `160e9a3abe21b2f3a4300571f0f05fa72532de2b8cc50588bdc8406d9a92d794` |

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

Workflow **Android CI** tự chạy khi có thay đổi trong `android/**` hoặc chính workflow đó. CI chạy unit test `:app:testDebugUnitTest` rồi build `:app:assembleDebug` và lưu artifact 14 ngày. Workflow **Test data pipeline** chạy unit test Python cho `data-pipeline/**`.

## Giấy phép

Giấy phép của mã nguồn và dữ liệu sẽ được công bố sau khi rà soát quyền sử dụng từng thành phần. Dữ liệu OpenStreetMap (ODbL 1.0) và các nguồn bên thứ ba có điều khoản riêng.
