# Navi-Map — Bản đồ Việt Nam

Navi-Map là dự án ứng dụng bản đồ Việt Nam ưu tiên Android, hướng tới hoạt động online và offline. Dự án dùng dữ liệu OpenStreetMap và các thành phần mã nguồn mở; chế độ 3D và iOS được triển khai ở các giai đoạn sau.

## Trạng thái
- Giai đoạn hiện tại: GĐ0 — Nền móng.
- Chưa có APK phát hành hoặc gói dữ liệu offline.
- Chưa có workflow build; hướng dẫn tải APK sẽ được bổ sung khi CI hoạt động.

## Tài liệu dự án
- [SKILL.md](SKILL.md): kiến trúc, quy tắc kỹ thuật và quy trình làm việc.
- [Memory.md](Memory.md): kế hoạch, quyết định và trạng thái task.
- [HandoverDocument.md](HandoverDocument.md): bàn giao phiên gần nhất.

## Công nghệ dự kiến
- Android: Kotlin, Jetpack Compose, MapLibre Native.
- 3D: WebView local, MapLibre GL JS và three.js.
- Dữ liệu: OpenStreetMap, MBTiles, SQLite/FTS5.
- CI: GitHub Actions.

## Nguyên tắc dữ liệu và bảo mật
- Luôn hiển thị attribution theo giấy phép của từng nguồn dữ liệu.
- Không đưa MBTiles, cơ sở dữ liệu lớn, keystore, token hoặc secrets vào Git.
- Ký APK phát hành bằng GitHub Actions Secrets; không lưu keystore trong repository công khai.
- Chỉ phân phối dữ liệu khi đã kiểm tra giấy phép và checksum.

## Build và cài đặt
Chưa áp dụng. Hướng dẫn build tự động, tải APK và cài đặt trên Android sẽ được cập nhật sau khi hoàn thành GĐ0.

## Giấy phép
Giấy phép của mã nguồn và dữ liệu sẽ được công bố sau khi rà soát quyền sử dụng từng thành phần. Dữ liệu OpenStreetMap và các nguồn bên thứ ba có điều khoản riêng.
