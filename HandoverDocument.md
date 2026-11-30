# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐANG CHẠY  
Phiên số: 1 · AI/mode: GPT-6 · Bắt đầu: 2026-11-30 · Kết thúc: Chưa kết thúc  
Commit cuối trước phiên: `1d53604b4d73d53c49207acc08b45cee45d28028` · Actions: chưa có workflow / chưa chạy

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
- Đang tạo `SKILL.md`, `Memory.md`, `HandoverDocument.md` phiên bản 2.0; chưa xác nhận commit sau khi tạo.

## Đang dở
- Cần hoàn tất tạo và xác minh ba tệp nền tảng trên nhánh `main`.
- Chưa tạo mã nguồn, cấu trúc thư mục, Gradle, workflow hoặc APK.
- Chưa chạy build/test; không có kết quả thiết bị thật.

## Việc tiếp theo, theo thứ tự ưu tiên
1. Xác minh ba tệp vừa tạo trên `main`, đọc lại toàn bộ để kiểm tra nội dung và lấy commit SHA mới nhất.
2. Tạo `AGENTS.md`, `CLAUDE.md`, `.github/copilot-instructions.md` với chỉ dẫn đọc ba tệp nền tảng.
3. Tạo README và cấu trúc repo mục tiêu; thêm .gitkeep cho thư mục chưa có file.
4. Khởi tạo Android Gradle project Kotlin DSL + version catalog; chọn phiên bản ổn định sau khi kiểm tra tài liệu chính thức.
5. Tạo CI build/test tối thiểu với permissions tối thiểu, pin action bằng SHA và không publish secret.
6. Build APK debug, kiểm tra Actions và hướng dẫn chủ dự án cài trên Android.

## Việc chủ dự án cần làm trên điện thoại
Không có ở bước khởi tạo tài liệu. Khi có APK, chủ dự án sẽ tải từ GitHub Releases/Actions artifact và cài thử theo hướng dẫn.

## Quyết định đang chờ chủ dự án
Không có.

## Đối soát
Phiên đầu tiên; không có Handover trước đó. Trạng thái repo ban đầu được đối chiếu với API GitHub: nhánh main, 1 commit Initial commit, root chỉ README.md, không có workflow run. Chưa có thay đổi mã trước khi chủ dự án đồng ý tạo tài liệu.

## Nhật ký các phiên trước
- Chưa có.
