# Navi-Map — Bản đồ Việt Nam

Navi-Map là dự án ứng dụng bản đồ Việt Nam ưu tiên Android, hướng tới hoạt động online và offline. Dự án dùng dữ liệu OpenStreetMap và các thành phần mã nguồn mở; chế độ 3D và iOS được triển khai ở các giai đoạn sau.

## Trạng thái
- Giai đoạn hiện tại: GĐ1 — Dữ liệu.
- GĐ0 hoàn tất: Android debug APK build thành công trên GitHub Actions; chủ dự án đã cài thành công trên Android thật và xác nhận bản đồ hiển thị.
- Benchmark dữ liệu vùng Bắc Giang–Bắc Ninh đã chạy thành công: Planetiler tạo MBTiles 700 KiB, 33 vector tiles, SQLite integrity OK.
- APK MBTiles thử nghiệm đã build thành công (Android MBTiles test run #1). Chủ dự án xác nhận cài đặt và mở/xem được bản đồ khi bật chế độ máy bay trên Android thật — offline đã được kiểm chứng trong phạm vi vùng dữ liệu Bắc Giang–Bắc Ninh.
- Benchmark toàn bộ Geofabrik Vietnam PBF đã thành công: MBTiles z0–11 có 8.386 tiles, ~29,6 MiB; QA xác nhận road features có thuộc tính name tại 5 đô thị. Chưa nghiệm thu hiển thị/offline toàn quốc trên thiết bị; z0–11 chưa đủ điều hướng chi tiết.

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


## APK thử nghiệm MBTiles toàn quốc + nhãn tiếng Việt
Workflow **Android national MBTiles + Vietnamese labels test (manual)** đã được thêm trên nhánh mặc định. Workflow tải MBTiles từ benchmark run [46539680700](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46539680700), kiểm tra SHA-256 rồi đóng gói cùng font Noto Sans vào APK. Dữ liệu không được commit vào Git.

Cách chạy bằng điện thoại:
1. Mở tab **Actions**.
2. Chọn **Android national MBTiles + Vietnamese labels test (manual)**.
3. Chọn **Run workflow** trên nhánh **main**.
4. Chờ job hoàn tất; tải artifact **navi-map-national-mbtiles-vietnamese-label-test-apk**.
5. Giải nén ZIP, cài APK. Có thể cần gỡ bản debug trước nếu Android báo xung đột chữ ký.
6. Bật chế độ máy bay, mở ứng dụng và kiểm tra nhãn đường tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng, TP.HCM ở zoom 9–11.

Workflow này chưa được chạy và artifact MBTiles nguồn có thời hạn lưu 3 ngày. Kết quả benchmark đã xác nhận dữ liệu có tên đường ở các đô thị mẫu, nhưng chỉ kiểm thử thiết bị mới xác nhận được style/font và đọc MBTiles quốc gia có hoạt động offline.
