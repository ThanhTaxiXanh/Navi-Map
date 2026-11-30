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
- Chưa tạo mã nguồn Kotlin/Gradle, workflow hoặc APK; mới có khung thư mục.
- Chưa chạy build/test; không có kết quả thiết bị thật.

## Việc tiếp theo, theo thứ tự ưu tiên
1. Kiểm tra tài liệu chính thức và chọn bộ phiên bản tương thích cho Android Gradle Plugin, Gradle, Kotlin, Compose và MapLibre Native.
2. Khởi tạo Android Gradle project Kotlin DSL + version catalog, chỉ module `:app` trước.
3. Tạo màn hình Compose tối thiểu và tích hợp MapLibre Native/style online.
4. Tạo CI build/test tối thiểu với permissions tối thiểu, pin action bằng SHA và không publish secret.
5. Build APK debug, kiểm tra Actions và hướng dẫn chủ dự án cài trên Android.


## Việc chủ dự án cần làm trên điện thoại
Không có ở bước khởi tạo tài liệu. Khi có APK, chủ dự án sẽ tải từ GitHub Releases/Actions artifact và cài thử theo hướng dẫn.

## Quyết định đang chờ chủ dự án
Không có.

## Đối soát
Phiên đầu tiên; không có Handover trước đó. Trạng thái ban đầu được đối chiếu với GitHub: nhánh main, 1 commit Initial commit, root chỉ README.md, không có workflow run. Sau khởi tạo: 3 tệp nền tảng tồn tại, đọc lại thành công; 3 commit tạo file và 1 commit cập nhật Memory; không có workflow run.

## Nhật ký các phiên trước
- Chưa có.
