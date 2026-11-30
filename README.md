# Navi-Map — Bản đồ Việt Nam

Navi-Map là dự án ứng dụng bản đồ Việt Nam ưu tiên Android, hướng tới hoạt động online và offline. Dự án dùng dữ liệu OpenStreetMap và các thành phần mã nguồn mở; chế độ 3D và iOS được triển khai ở các giai đoạn sau.

## Trạng thái
- Giai đoạn hiện tại: GĐ1 — Dữ liệu.
- GĐ0 hoàn tất: Android debug APK build thành công trên GitHub Actions; chủ dự án đã cài thành công trên Android thật và xác nhận bản đồ hiển thị.
- Benchmark dữ liệu vùng Bắc Giang–Bắc Ninh đã chạy thành công: Planetiler tạo MBTiles 700 KiB, 33 vector tiles, SQLite integrity OK.
- APK MBTiles thử nghiệm đã build thành công (Android MBTiles test run #1). Chủ dự án xác nhận cài đặt và mở/xem được bản đồ khi bật chế độ máy bay trên Android thật — offline đã được kiểm chứng trong phạm vi vùng dữ liệu Bắc Giang–Bắc Ninh.
- Chưa có MBTiles chi tiết toàn quốc, nhãn địa danh/glyph/sprite offline hoàn chỉnh, tìm kiếm hoặc điều hướng; không coi đây là bản đồ dẫn đường hoàn chỉnh. Chủ dự án đính chính: tên đường tiếng Việt hiện chỉ hiển thị ở Bắc Giang; Bắc Ninh và các tỉnh/thành khác chưa hiển thị.

## Tải APK thử nghiệm trên điện thoại Android
1. Mở [Android CI — lần build thành công](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46361635671).
2. Đăng nhập GitHub nếu được yêu cầu.
3. Kéo xuống mục **Artifacts**, chọn **navi-map-debug-apk** để tải file ZIP.
4. Mở ứng dụng Tệp trên điện thoại, giải nén ZIP và chạm tệp APK.
5. Nếu Android hỏi, cho phép cài ứng dụng từ nguồn này trong phần cài đặt được mở ra; sau đó quay lại cài APK.
6. Mở Navi-Map khi có Internet để kiểm tra bản đồ. Đây là bản debug thử nghiệm, chưa phải bản phát hành chính thức.

Artifact được lưu 14 ngày kể từ 2026-11-30; nếu hết hạn, cần chạy lại workflow.

## Tài liệu dự án
- [SKILL.md](SKILL.md): kiến trúc, quy tắc kỹ thuật và quy trình làm việc.
- [Memory.md](Memory.md): kế hoạch, quyết định và trạng thái task.
- [HandoverDocument.md](HandoverDocument.md): bàn giao phiên gần nhất.

## Công nghệ
- Android: Kotlin, Jetpack Compose, MapLibre Native.
- 3D: WebView local, MapLibre GL JS và three.js.
- Dữ liệu: OpenStreetMap, MBTiles, SQLite/FTS5.
- CI: GitHub Actions.

## Nguyên tắc dữ liệu và bảo mật
- Luôn hiển thị attribution theo giấy phép của từng nguồn dữ liệu.
- Không đưa MBTiles, cơ sở dữ liệu lớn, keystore, token hoặc secrets vào Git.
- Ký APK phát hành bằng GitHub Actions Secrets; không lưu keystore trong repository công khai.
- Chỉ phân phối dữ liệu khi đã kiểm tra giấy phép và checksum.

## Build Android
Workflow Android CI tự động chạy khi có thay đổi trong `android/**` hoặc workflow Android CI. CI build `:app:assembleDebug` và lưu artifact trong 14 ngày.

## Benchmark dữ liệu (chạy thủ công)
Workflow **Data benchmark (manual)** dùng Geofabrik Vietnam snapshot và Planetiler OpenMapTiles đã pin digest để dựng thử MBTiles khu vực Bắc Giang–Bắc Ninh. Workflow không tự chạy khi push, không publish dữ liệu và chỉ có quyền đọc repository.

Có thể khởi chạy bằng điện thoại: mở tab **Actions** → **Data benchmark (manual)** → **Run workflow** → chọn `main` → **Run workflow**. Run #1 đã thành công: [xem kết quả benchmark](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46387662243). Artifact `navi-map-planetiler-benchmark` lưu 3 ngày. Kết quả mới chỉ đại diện vùng thử nghiệm, chưa chứng minh build toàn quốc.

Chi tiết cấu hình, nguồn dữ liệu và tiêu chí kiểm tra: [docs/data-pipeline-benchmark.md](docs/data-pipeline-benchmark.md).

## APK thử nghiệm MBTiles cục bộ (chạy thủ công)
Workflow **Android MBTiles test (manual)** sẽ dựng lại MBTiles vùng Bắc Giang–Bắc Ninh, kiểm tra SQLite, chép dữ liệu vào APK trong lúc build và tạo artifact. File MBTiles không được commit vào Git.

Cách chạy trên điện thoại:
1. Mở tab **Actions** của repository.
2. Chọn workflow **Android MBTiles test (manual)**.
3. Chạm **Run workflow** → chọn nhánh `main` → **Run workflow**.
4. Chờ job hoàn tất màu xanh. Nếu job đỏ, mở log bước lỗi và gửi ảnh chụp màn hình.
5. Trong run, tải artifact **navi-map-mbtiles-test-apk**, giải nén ZIP.
6. Gỡ bản Navi-Map cũ trước khi cài APK thử nghiệm nếu Android báo xung đột chữ ký. Bản debug từ các lần chạy CI khác nhau có thể được ký bằng khóa debug tạm khác nhau.
7. Cài APK mới. Ứng dụng sẽ tự mở dữ liệu cục bộ nếu file và SHA-256 hợp lệ; màn hình sẽ ghi **DỮ LIỆU OFFLINE THỬ NGHIỆM**.
8. Bật chế độ máy bay trước khi mở ứng dụng; thử kéo bản đồ và phóng to/thu nhỏ quanh Bắc Giang–Bắc Ninh. Chụp ảnh màn hình và báo nếu bản đồ trống hoặc có lỗi.

Bản thử nghiệm chỉ vẽ một số lớp vector cơ bản, chưa có nhãn địa danh/glyph, tìm kiếm, tải dữ liệu hay độ phủ toàn quốc. Chủ dự án đã xác nhận APK mở và hiển thị bản đồ khi bật chế độ máy bay trên Android thật; đây là bằng chứng offline trong phạm vi MBTiles vùng thử nghiệm, không phải bản đồ dẫn đường thực tế.

## Giấy phép
Giấy phép của mã nguồn và dữ liệu sẽ được công bố sau khi rà soát quyền sử dụng từng thành phần. Dữ liệu OpenStreetMap và các nguồn bên thứ ba có điều khoản riêng.


## Benchmark dữ liệu toàn quốc (nhánh WIP, chạy thủ công)

Đã chuẩn bị workflow **National data benchmark (manual)** trên nhánh `wip/2026-12-01-national-benchmark`. Workflow xử lý trực tiếp toàn bộ Geofabrik Vietnam PBF snapshot `vietnam-261127.osm.pbf`, không cắt vùng; Planetiler OpenMapTiles v3.16 tạo MBTiles zoom 0–11 để đo tài nguyên và kiểm tra layer `transportation_name` tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP. Hồ Chí Minh.

**Cách chạy bằng điện thoại:** Actions → **National data benchmark (manual)** → **Run workflow** → chọn branch `main` (workflow phải có trên nhánh mặc định) → giữ input `source_ref` là `wip/2026-12-01-national-benchmark` → **Run workflow**. Workflow chỉ chạy thủ công, quyền đọc repo, không dùng secrets và không publish dữ liệu. Job timeout 180 phút; artifact giữ 3 ngày. Để bảo vệ quota artifact, MBTiles chỉ được đính kèm nếu không vượt 350 MiB; nếu lớn hơn, artifact chỉ có log và báo cáo chẩn đoán.

Lần chạy này chưa được thực thi. Zoom 0–11 là benchmark quốc gia bước đầu; chỉ sau khi có số đo thực tế mới quyết định mở rộng zoom 12–14 hoặc chia vùng có overlap. Xem [tài liệu benchmark](docs/data-pipeline-benchmark.md).
