# Navi-Map — Bản đồ Việt Nam

Navi-Map là dự án ứng dụng bản đồ Việt Nam ưu tiên Android, hướng tới hoạt động online và offline. Dự án dùng dữ liệu OpenStreetMap và các thành phần mã nguồn mở; chế độ 3D và iOS được triển khai ở các giai đoạn sau.

## Trạng thái
- Giai đoạn hiện tại: GĐ1 — Dữ liệu.
- GĐ0 hoàn tất: Android debug APK build thành công trên GitHub Actions; chủ dự án đã cài thành công trên Android thật và xác nhận bản đồ hiển thị.
- Benchmark dữ liệu vùng Bắc Giang–Bắc Ninh đã chạy thành công: Planetiler tạo MBTiles 700 KiB, 33 vector tiles, SQLite integrity OK. Chưa có gói dữ liệu offline tích hợp vào ứng dụng.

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

Có thể khởi chạy bằng điện thoại: mở tab **Actions** → **Data benchmark (manual)** → **Run workflow** → chọn `main` → **Run workflow**. Run #1 đã thành công: [xem kết quả benchmark](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46387662243). Artifact `navi-map-planetiler-benchmark` lưu 3 ngày. Kết quả mới chỉ đại diện vùng thử nghiệm, chưa chứng minh build toàn quốc hoặc chạy offline trên app.

Chi tiết cấu hình, nguồn dữ liệu và tiêu chí kiểm tra: [docs/data-pipeline-benchmark.md](docs/data-pipeline-benchmark.md).

## Giấy phép
Giấy phép của mã nguồn và dữ liệu sẽ được công bố sau khi rà soát quyền sử dụng từng thành phần. Dữ liệu OpenStreetMap và các nguồn bên thứ ba có điều khoản riêng.
