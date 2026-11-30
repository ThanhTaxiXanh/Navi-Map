# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY  
Phiên số: 1 · AI/mode: GPT-6 · Bắt đầu: 2026-11-30 · Kết thúc: Đang thực hiện  
Commit cuối: `4f3fdeb328d1d56c718afaa6c1fbd03dd15fbb86` · Actions: chưa có workflow / chưa chạy

Mục tiêu phiên 2: hoàn tất tài liệu điều hướng AI, README và khung thư mục GĐ0.

## Mục tiêu dự án
Xây dựng ứng dụng bản đồ Việt Nam chạy online và offline, Android trước, iOS sau v1.0.

## Giai đoạn hiện tại và cổng kiểm tra
GĐ0 — Nền móng. Cổng: APK debug build từ GitHub Actions, cài được và mở được trên Android thật. Chưa đạt.

## Đã làm trong phiên này
- Xác nhận repo `ThanhTaxiXanh/Navi-Map` public, nhánh mặc định `main`, tài khoản kết nối có quyền push.
- Kiểm tra lịch sử ban đầu: 1 commit; root ban đầu chỉ có README.md.
- Kiểm tra ban đầu: chưa có GitHub Actions workflow/run.
- Đọc Master Prompt gốc do chủ dự án cung cấp.
- Chủ dự án đồng ý tạo ba tài liệu nền tảng.
- Đã tạo `SKILL.md`, `Memory.md`, `HandoverDocument.md` phiên bản 2.0 trên `main` và đọc lại xác minh nội dung.
- Đã thêm `AGENTS.md`, `CLAUDE.md`, `.github/copilot-instructions.md`, cập nhật `README.md` và tạo khung thư mục Android/web3d/data-pipeline/style/docs/.github.

## Đang dở
- Ba tệp nền tảng đã được tạo và xác minh; chưa tạo mã nguồn hoặc workflow.
- Đã tạo project Android Kotlin DSL, version catalog, module app, Compose MainActivity, MapLibre Native, cấu hình Gradle wrapper và workflow Android CI.
- CI lần đầu thất bại ở bước cài Android SDK do `platforms;android-37` không tồn tại trong sdkmanager. Đã đổi sang SDK 36 và Compose BOM 2026.06.01; cần đợi run mới xác minh.
- Chưa chạy build/test; không có kết quả thiết bị thật.

## Việc tiếp theo, theo thứ tự ưu tiên
1. Theo dõi run GitHub Actions mới nhất (workflow `Android CI`), mở log nếu thất bại và sửa cho tới khi `:app:assembleDebug` thành công.
2. Nếu build thành công, kiểm tra artifact `navi-map-debug-apk` và cập nhật README cách tải APK.
3. Kiểm tra vòng đời MapView, style URL và lỗi runtime; bổ sung test tối thiểu.
4. Hướng dẫn chủ dự án tải APK từ Actions artifact và cài trên Android.
5. Chỉ sau khi GĐ0 qua cổng mới bắt đầu dữ liệu GĐ1.


## Việc chủ dự án cần làm trên điện thoại
Chưa cần thao tác. Chỉ tải và cài APK khi CI tạo artifact thành công.

## Quyết định đang chờ chủ dự án
Không có.

## Đối soát
Phiên đầu tiên; không có Handover trước đó. Trạng thái ban đầu được đối chiếu với GitHub: nhánh main, 1 commit Initial commit, root chỉ README.md, không có workflow run. Sau khởi tạo: 3 tệp nền tảng tồn tại, đọc lại thành công; 3 commit tạo file và 1 commit cập nhật Memory; không có workflow run.

## Nhật ký các phiên trước
- Chưa có.
