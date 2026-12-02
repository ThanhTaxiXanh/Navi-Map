# Rà soát sơ bộ candidate có name:vi — phía đông Trường Sa

Ngày rà soát: 2026-12-02  
Nguồn: inventory TSV từ SEA snapshot `sea-261127.osm.pbf`, được trích bằng `osmium extract --bbox=114.65,6.0,117.4,12.5 --strategy=complete_ways`, sau đó lọc `place=island`, `place=islet`, `natural=reef`.  
Phạm vi: rà soát tính nhất quán nội bộ của tags và tên; **không phải xác minh địa danh chính thức, không phải kết luận pháp lý/chủ quyền, không phải phê duyệt hiển thị**.

## Kết quả inventory

- Có 1.028 candidate objects mang tag `place=island`, `place=islet` hoặc `natural=reef`.
- 295 candidate có ít nhất một name tag; 28 candidate có `name:vi`.
- Inventory TSV có nhiều dòng hơn số candidate vì parser cũng ghi các object tham chiếu có tag tên/liên quan; khi phân tích candidate phải lọc đúng ba tag candidate, không dùng tổng dòng TSV làm số candidate.
- Trong 28 object có `name:vi`: 2 node, 15 way, 11 relation; 22 có `natural=reef`, 5 có `natural=coastline`, 1 không có `natural`; 3 có `place=island`, 4 `place=islet`, 1 `place=locality`, 20 không có `place`.
- TSV chưa chứa tọa độ/geometry; trước khi dùng cần trích geometry và kiểm tra object ID/phiên bản trong snapshot gốc.

## Danh sách 28 đối tượng có name:vi

| OSM ID | name:vi | name | name:en | Tags phân loại |
|---|---|---|---|---|
| n302106004 | Đá Én Đất | 安达礁 | Eldad Reef | natural=reef |
| n302106094 | Bãi Đồng Cam | Third Thomas Shoal | — | natural=reef |
| w106606362 | Đá ngầm Dương Minh | Pennsylvania North Reef | Pennsylvania North Reef | natural=reef; wikidata=Q6672433 |
| w106606797 | Bãi Lim | Baker Reef | Montes Reef | natural=reef |
| w126171950 | Đảo Bến Lạc | Likas Island | — | place=islet; natural=coastline; wikidata=Q1932207 |
| w159002344 | Đá Hop | 禄沙礁 | Hoppa Reef | natural=reef; wikidata=Q6743051 |
| w159002399 | Đá Men Di | 蒙自礁 | Menzies Reef | natural=reef; wikidata=Q7212110 |
| w244139480 | Đá ngầm Ngưu Xa Sanh | Boxall Reef | Rajah Soliman Reef | natural=reef |
| w324366342 | Đảo Mĩ Tế Nam | 美济南岛 | — | place=islet; natural=coastline |
| w332529925 | Đảo Bình Nguyên | Patag Island | — | place=islet; natural=coastline; wikidata=Q1005318 |
| w332529933 | Đảo Vĩnh Viễn | Lawak Island | — | place=islet; natural=coastline; wikidata=Q1005345 |
| w428691721 | Đá Núi Trời | 恒礁 | Ganges Reef | place=locality; natural=reef |
| w845732613 | Bãi cạn Nâu Bắc Lớn | Makisig Reef | — | natural=reef |
| w914181780 | Đá Vĩnh Tường | Đá Vĩnh Tường | Vinh Tuong Reef | natural=reef |
| w914181787 | Tam Thanh | 南乐暗沙 | Glasgow Bank | natural=reef |
| w1154328325 | Đảo Tiên Nữ B | Đảo Tiên Nữ B | Tennent Island | place=island; natural=coastline |
| w1274549629 | Đá ngầm Bán Lộ | Hardy Reef | — | natural=reef |
| r3299675 | Bãi đá ngầm Bồng Bột | Bombay Shoal | Bombay Shoal | place=island; natural=reef |
| r4681493 | Đảo Cá Nhám | 火艾礁 Balagtas Reef | Balagtas Reef | natural=reef; wikidata=Q6757370 |
| r6375983 | Cồn san hô Jackson | Jackson Atoll | Jackson Atoll | natural=reef |
| r7160348 | Đảo Sơn Ca | Alicia Annie Reef | — | natural=reef |
| r7160349 | bãi Trăng Khuyết | Half Moon Shoal | Half Moon Shoal | natural=reef; wikidata=Q5641730 |
| r8007974 | Đá Công Đo | Rizal Reef | — | natural=reef |
| r11887493 | Đảo Mĩ Tế Bắc | 美济岛 | Mischief Is. | place=island |
| r12530642 | đá Ba Đầu | Whitsun Reef | — | natural=reef; wikidata=Q11722044 |
| r13805091 | Bãi Thám Hiểm | Investigator Shoal | Investigator Shoal | natural=reef; wikidata=Q5274933 |
| r16228430 | Đá Tiên Nữ | Đá Tiên Nữ | Tennent Reef | natural=reef |
| r18244054 | Đá ngầm Tam Giác | 三角礁 | Livrock Reef | natural=reef; wikidata=Q7264197 |

## Cờ cần xác minh trước khi hiển thị

1. **Tag phân loại không nhất quán với tên tiếng Việt:** `r4681493` có `natural=reef` nhưng `name:vi=Đảo Cá Nhám`; `r7160348` có `natural=reef` nhưng `name:vi=Đảo Sơn Ca`. Không tự động đổi thành đảo.
2. **Nhiều loại địa hình cùng gắn trên một object:** `r3299675` có `place=island` và `natural=reef`; `w428691721` có `place=locality` và `natural=reef`. Cần kiểm tra geometry, object history và nguồn.
3. **Tên/alias đa ngôn ngữ có khả năng xung đột hoặc là tên thay thế:** `w106606797` có name=Baker Reef nhưng name:en=Montes Reef; `w244139480` có name=Boxall Reef nhưng name:en=Rajah Soliman Reef; `w914181787` có name tiếng Trung, name:vi=Tam Thanh, name:en=Glasgow Bank; `r4681493` có name trộn chữ Hán và tiếng Anh.
4. **Các object liên quan có tên gần nhau:** `w1154328325` (Tennent Island) và `r16228430` (Tennent Reef) có thể là những geometry khác nhau thuộc cùng khu vực; không gộp hoặc loại trùng chỉ dựa trên tên.
5. **Các object có coastline:** `w126171950`, `w324366342`, `w332529925`, `w332529933`, `w1154328325` kết hợp place=island/islet với natural=coastline. Cần xác minh geometry đóng/mở và cách profile Planetiler xử lý; tag coastline không đồng nghĩa polygon đất đã hợp lệ.
6. **Tên tiếng Việt không đồng nghĩa tên chuẩn được xác minh:** tất cả 28 giá trị `name:vi` chỉ là nội dung OSM snapshot. Cần nguồn địa danh có thẩm quyền hoặc đối chiếu độc lập trước khi dùng làm nhãn mặc định.

## Quyết định kỹ thuật

- Chưa đưa 28 tên này vào GeoJSON overlay hoặc style mặc định.
- Chưa sửa tags OSM, không tự động chọn `name:vi` để ghi đè `name`.
- Bước tiếp theo: trích lon/lat hoặc geometry, kiểm tra OSM object history/Wikidata và nguồn địa danh có thẩm quyền; phân biệt đảo nổi, bãi cạn, rạn san hô và locality. Giữ attribution ODbL và lưu dấu nguồn cho mọi chỉnh sửa.
- Chỉ sau khi hoàn thành kiểm tra tham chiếu PBF và review nguồn mới lập danh sách tên đủ điều kiện render.
