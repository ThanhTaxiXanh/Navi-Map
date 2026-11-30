# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO  
Phiên số: 3 · AI/mode: GPT-6 · Ngày: 2026-11-30  
Commit trước phiên: `c49524f64ddede909f4b462b5aaa705a890c4f79`  
Commit cập nhật README: `448def6fe02494b52627573b50d5137641e2fa21`  
Commit cập nhật Memory: `9ebb58972e27d08f24a322e3fef435d80994382a`  
Actions: Android CI run #4 — SUCCESS; artifact APK đã upload.

## Mục tiêu phiên
Xác minh kết quả CI Android, cung cấp đường dẫn tải APK và bàn giao bước kiểm tra trên thiết bị thật.

## Mục tiêu dự án
Xây dựng ứng dụng bản đồ Việt Nam chạy online và offline, Android trước, iOS sau v1.0.

## Giai đoạn và cổng
GĐ0 — Nền móng. Build APK từ Actions: ĐẠT. Cài đặt, mở app và xác nhận bản đồ online trên Android thật: CHƯA XÁC MINH. Chưa qua cổng GĐ0.

## Đã làm
- Đọc lại đầy đủ SKILL.md, Memory.md và HandoverDocument.md.
- Đối soát 15 commit gần nhất và lịch sử Actions.
- Xác minh run #4 (commit `3e3ed009141e3bca86f7bfcbe62858218d956955`) có trạng thái success.
- Job `Build debug APK` thành công; các bước checkout, JDK, Android SDK, Gradle, generate wrapper, assembleDebug và upload artifact đều thành công.
- Artifact `navi-map-debug-apk`, ID `15351266222`, dung lượng ZIP 30,562,716 bytes, SHA-256 `122dd9d8b539238346baeb6121aa4d056f0e68701f7d35d83128f83f4518d3e0`, hết hạn 2026-12-14 05:52 UTC.
- Cập nhật README với hướng dẫn tải/cài APK trên Android.
- Cập nhật Memory với kết quả CI đã xác minh.

## Việc đang dở
- Chưa tải/cài/chạy APK trên thiết bị Android thật.
- Chưa xác minh MapLibre tải style/tile online thực tế.
- Chưa có dữ liệu MBTiles/offline; chưa bắt đầu GĐ1.

## Việc tiếp theo
1. Chờ chủ dự án cài APK theo README; ghi nhận lỗi hoặc xác nhận bản đồ tải được.
2. Nếu app crash/không hiện bản đồ, thu thập ảnh màn hình và xử lý lỗi runtime trước khi mở GĐ1.
3. Khi cổng GĐ0 đạt, bắt đầu benchmark dữ liệu nhỏ Geofabrik + Planetiler; đo RAM, disk, thời gian và kích thước.
4. Rà soát attribution và dữ liệu Hoàng Sa, Trường Sa, Biển Đông trước khi tạo gói.
5. Chỉ sau benchmark mới quyết định phạm vi và cách chia dữ liệu offline.

## Việc chủ dự án cần làm trên điện thoại
- Mở https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46361635671
- Trong mục Artifacts, tải `navi-map-debug-apk`, giải nén ZIP và cài APK.
- Mở app khi có Internet. Xác nhận có thấy bản đồ Việt Nam và có thể phóng to/thu nhỏ; nếu lỗi, gửi ảnh màn hình.

## Quyết định đang chờ
Không có quyết định kiến trúc cần chủ dự án duyệt. Chỉ cần kết quả thử APK trên thiết bị thật.

## Đối soát
So với Handover trước: các run #1–#3 đã kết thúc; run #4 không còn pending mà đã success. APK artifact hiện hữu. README và Memory đã được cập nhật để phản ánh bằng chứng mới. Không coi CI success là xác nhận runtime.

## Nhật ký
- Phiên 2: tạo Android Compose + MapLibre online và workflow CI; sửa SDK 37 sang SDK 36.
- Phiên 3: xác minh CI build APK thành công, cập nhật README/Memory, chờ thử trên Android thật.
