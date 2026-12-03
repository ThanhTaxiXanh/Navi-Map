# Nhãn tiếng Việt cho Hoàng Sa, Trường Sa và Biển Đông

## Phạm vi

Bổ sung ba nhãn tổng quan dạng điểm cho bản đồ offline: **Biển Đông**, **Quần đảo Hoàng Sa**, **Quần đảo Trường Sa**. Ưu tiên nhận diện hai quần đảo chính; không đặt mục tiêu kiểm kê/hiển thị đầy đủ các đảo nhỏ, đá và bãi. Điểm neo chỉ là vị trí đặt chữ, không phải đường cơ sở, ranh giới hành chính, đường yêu sách hay mô tả phạm vi chủ quyền. Không bổ sung polygon hoặc đường biên biển.

Ngoài ba nhãn này, app có sáu điểm nhãn đảo chính (Đảo Hoàng Sa, Phú Lâm, Linh Côn, Trường Sa, Song Tử Tây, Nam Yết); xem [offline-download-and-island-labels.md](offline-download-and-island-labels.md).

## Điểm neo và căn cứ

| Nhãn | Điểm neo (kinh độ, vĩ độ) | Cách xác định |
|---|---:|---|
| Biển Đông | 110.0004, 13.5000 | Điểm định vị địa danh trong OpenStreetMap Wiki |
| Quần đảo Hoàng Sa | 112.0350, 16.4170 | Tâm gần đúng của hộp tọa độ cực Bắc/Nam/Đông/Tây được công bố bởi UBND huyện Hoàng Sa, Đà Nẵng |
| Quần đảo Trường Sa | 114.4167, 9.4167 | Tâm gần đúng của phạm vi vĩ độ 6°50'–12°00'N, kinh độ 111°30'–117°20'E được công bố bởi cơ quan du lịch tỉnh Khánh Hòa |

Các tọa độ chỉ nhằm đặt nhãn, được làm tròn; không dùng để suy ra ranh giới hoặc diện tích. Phạm vi MBTiles hiện tại có bounds đến 114.64079°E, nên chưa bao phủ hết phần phía đông của phạm vi Trường Sa được nêu trong nguồn Khánh Hòa. Điểm neo nhãn vẫn nằm trong bounds, nhưng dữ liệu địa hình/đảo phía đông cần được đánh giá riêng.

## Nguồn và giấy phép

1. UBND huyện Hoàng Sa, Cổng thông tin thành phố Đà Nẵng — thông tin các cực địa lý và danh sách đảo: https://danang.gov.vn/vi/web/dng/w/ubnd-huyen-hoang-sa-i
2. Cổng thông tin du lịch tỉnh Khánh Hòa — phạm vi tọa độ quần đảo Trường Sa: https://dulichso.khanhhoa.gov.vn/article/bia-chu-quyen-quan-dao-truong-sa-tai-dao-song-tu-tay-va-dao-nam-yet-980
3. OpenStreetMap Wiki, “Biển Đông” — điểm định vị 13.500°N, 110.0004°E: https://wiki.openstreetmap.org/wiki/Vi:Bi%E1%BB%83n_%C4%90%C3%B4ng
4. Giấy phép nội dung OpenStreetMap Wiki: CC BY-SA 2.0; phải ghi công và chia sẻ tương tự nếu tái sử dụng nội dung được bảo hộ: https://wiki.openstreetmap.org/wiki/Wiki_content_license
5. MBTiles nền vẫn ghi nguồn © OpenMapTiles và © OpenStreetMap contributors; dữ liệu OSM theo ODbL 1.0: https://www.openstreetmap.org/copyright

Không sao chép bản đồ, hình ảnh hoặc đường hình học từ các trang cơ quan nhà nước. Các trang cơ quan nhà nước nêu trên không công bố giấy phép tái sử dụng dữ liệu rõ ràng trong nội dung đã kiểm tra; chỉ sử dụng các thông tin tọa độ/địa lý dạng sự kiện để chọn điểm neo, và ghi nguồn. Nếu sau này muốn phân phối một bộ dữ liệu hình học độc lập hoặc thêm ranh giới, phải làm license audit riêng và xác minh nguồn/giấy phép trước.

## Hiển thị

- water_name chỉ render khi có name:vi, tránh tự động đưa tên ngoại ngữ của các vùng biển tranh chấp lên bản đồ.
- Các nhãn điểm riêng do Navi-Map quản lý luôn dùng tiếng Việt; hai nhãn quần đảo được ưu tiên kích thước lớn hơn nhãn địa danh nền.
- Không bật lớp nhãn đại trà cho mọi đối tượng `place/class=island`; tên đảo nhỏ chỉ xuất hiện nếu có dữ liệu nền phù hợp và không phải mục tiêu bắt buộc.
- Không thay đổi các lớp đường biên; không vẽ đường phân định hoặc đường yêu sách.
