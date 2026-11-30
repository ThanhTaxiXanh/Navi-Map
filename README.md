# Navi-Map — Bản đồ Việt Nam

Navi-Map là dự án ứng dụng bản đồ Việt Nam ưu tiên Android, hướng tới hoạt động online và offline. Dự án dùng dữ liệu OpenStreetMap và các thành phần mã nguồn mở; chế độ 3D và iOS được triển khai ở các giai đoạn sau.

## Trạng thái
- Giai đoạn hiện tại: GĐ1 — Dữ liệu.
- GĐ0 hoàn tất: Android debug APK build thành công trên GitHub Actions; chủ dự án đã cài thành công trên Android thật và xác nhận bản đồ hiển thị.
- Benchmark dữ liệu vùng Bắc Giang–Bắc Ninh đã chạy thành công: Planetiler tạo MBTiles 700 KiB, 33 vector tiles, SQLite integrity OK.
- APK MBTiles thử nghiệm đã build thành công (Android MBTiles test run #1). Chủ dự án xác nhận cài đặt và mở/xem được bản đồ khi bật chế độ máy bay trên Android thật — offline đã được kiểm chứng trong phạm vi vùng dữ liệu Bắc Giang–Bắc Ninh.
- Dữ liệu chi tiết hiện chỉ phủ vùng benchmark Bắc Giang–Bắc Ninh. Chủ dự án xác nhận tên đường tiếng Việt hiển thị tại vùng này nhưng không hiển thị ở Hà Nội, Đà Nẵng và TP. Hồ Chí Minh; đây là giới hạn dữ liệu MBTiles, chưa phải kết luận lỗi font. Chưa có dữ liệu đường chi tiết toàn quốc, tìm kiếm hoặc điều hướng; không coi đây là bản đồ dẫn đường hoàn chỉnh.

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

## APK thử nghiệm MBTiles + nhãn tiếng Việt (nhánh WIP, chạy thủ công)
Workflow **Android MBTiles + Vietnamese labels test (manual)** sẽ dựng lại MBTiles vùng Bắc Giang–Bắc Ninh, kiểm tra SQLite, tải font Noto Sans có license OFL 1.1 và chép dữ liệu/font vào APK trong lúc build; tạo artifact. File MBTiles không được commit vào Git.

Cách chạy trên điện thoại:
1. Mở tab **Actions** của repository.
2. Chọn workflow **Android MBTiles + Vietnamese labels test (manual)**.
3. Chạm **Run workflow** → chọn nhánh `wip/2026-11-30-offline-glyphs` → **Run workflow**.
4. Chờ job hoàn tất màu xanh. Nếu job đỏ, mở log bước lỗi và gửi ảnh chụp màn hình.
5. Trong run, tải artifact **navi-map-mbtiles-vietnamese-label-test-apk**, giải nén ZIP.
6. Gỡ bản Navi-Map cũ trước khi cài APK thử nghiệm nếu Android báo xung đột chữ ký. Bản debug từ các lần chạy CI khác nhau có thể được ký bằng khóa debug tạm khác nhau.
7. Cài APK mới. Ứng dụng sẽ tự mở dữ liệu cục bộ nếu file và SHA-256 hợp lệ; style thử nghiệm nạp font Noto Sans từ APK assets và vẽ nhãn place/đường. Android CI đã build APK debug thành công ([run #8](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46396835446)). Chủ dự án đã cài APK và xác nhận nhãn đường tiếng Việt hiển thị trong vùng Bắc Giang–Bắc Ninh; tại Hà Nội, Đà Nẵng và TP. Hồ Chí Minh không hiển thị tên đường. Kết quả phù hợp với dữ liệu chi tiết chỉ được tạo trong bbox benchmark, không phải độ phủ toàn quốc.
8. Bật chế độ máy bay trước khi mở ứng dụng; thử kéo bản đồ và phóng to/thu nhỏ quanh Bắc Giang–Bắc Ninh. Chụp ảnh màn hình và báo nếu bản đồ trống hoặc có lỗi.

Bản MBTiles hiện tại đã được chủ dự án xác nhận mở và hiển thị khi bật chế độ máy bay trên Android thật trong phạm vi vùng thử nghiệm. Nhãn đường tiếng Việt đã được xác nhận hiển thị tại Bắc Giang–Bắc Ninh; không hiển thị tại Hà Nội, Đà Nẵng và TP. Hồ Chí Minh do dữ liệu chi tiết ngoài bbox chưa được tạo. Chưa có tìm kiếm, tải dữ liệu hoặc độ phủ toàn quốc. Không dùng làm bản đồ dẫn đường thực tế.

## Thử nghiệm nhãn tiếng Việt offline (đang phát triển trên nhánh WIP)

Nhánh `wip/2026-11-30-offline-glyphs` bổ sung `font-faces` trỏ tới `asset://fonts/NotoSans-Regular.ttf`, các lớp nhãn `place` và `transportation_name`, đồng thời workflow tải font Noto Sans từ commit cố định của `openmaptiles/fonts` và kiểm tra Git blob SHA trước khi đóng gói APK. Font được phân phối theo SIL Open Font License 1.1; bản sao license được đưa vào assets APK. APK thử nghiệm đã được cài trên Android thật và nhãn tiếng Việt được xác nhận hiển thị ở vùng có dữ liệu Bắc Giang–Bắc Ninh. Các đô thị ngoài vùng benchmark chưa có độ phủ đường chi tiết; cần mở rộng dữ liệu trước khi đánh giá tiếp.

Tài liệu: [docs/offline-fonts.md](docs/offline-fonts.md).

## Giấy phép
Giấy phép của mã nguồn và dữ liệu sẽ được công bố sau khi rà soát quyền sử dụng từng thành phần. Dữ liệu OpenStreetMap và các nguồn bên thứ ba có điều khoản riêng.
