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


## Cập nhật sau audit smart extract — inventory mở rộng (2026-12-03)

**Phần inventory 28 đối tượng phía trên là kết quả của extract complete_ways cũ và đã được thay thế cho mục đích rà soát coverage.** Audit mới trên cùng snapshot SEA 261127 dùng strategy smart mặc định multipolygon, sau đó lọc đúng các candidate tags place=island, place=islet, natural=reef. Candidate PBF mới có 340.395 nodes, 3.235 ways, 148 relations; check-refs -r PASS, mọi node/way/relation member được tham chiếu đều hiện diện.

- Summary mới đếm 1.486 object mang candidate tags, 495 object có name tags; inventory TSV có 3.045 hàng vì bao gồm cả object tham chiếu có tags liên quan.
- Sau khi lọc đúng ba candidate tags, có **64 candidate object có name:vi** (tăng từ 28 trong lần extract trước). Không được dùng tổng 3.045 hàng như số feature, cũng không được coi 64 tên là đã xác minh authoritative.
- 28 object cũ vẫn có mặt; 36 candidate mới phát hiện được khi dùng smart extract:

| OSM ID | name:vi | name | name:en | place | natural | Wikidata |
|---|---|---|---|---|---|---|
| w159002342 | đá Sơn Hà | Gent Reef | — | — | reef | — |
| w159002345 | đá Đức Hòa | Empire Reef | — | — | reef | — |
| w159002347 | Đá Tiểu Nam Huân | 小南熏礁 | Gaven Reefs South | — | reef | Q5528048 |
| w159002349 | đá An Bình | Ross Reef | — | — | reef | Q6775366 |
| w159002354 | Đá ngầm Trường Tuyến | Holiday Reef | — | — | reef | — |
| w159002379 | Đá Lớn | Discovery Great Reef | Discovery Great Reef | — | reef | — |
| w159002390 | đá Ninh Hoà | 扁参礁 | Tetley Reef | — | reef | — |
| w159002392 | Đá Nhỏ | Discovery Small Reef | — | — | reef | — |
| w159002393 | đá Văn Nguyên | 漳溪礁 | Jones Reef | — | reef | — |
| w159002395 | đá Bia | 龙虾礁 | — | — | reef | Q6646978 |
| w159002397 | đá Ninh Hoà | 扁参礁 | — | — | reef | — |
| w238275658 | Bãi Cống Sĩ | North Reef | North Reef | — | reef | — |
| w238275873 | Đảo Song Tử Tây | Đảo Song Tử Tây | Southwest Cay | islet | coastline | Q3137837 |
| w244138471 | đá Bình Khê | Edmund Reef | — | — | reef | — |
| w244139917 | Đảo Trường Sa Đông | Đảo Trường Sa Đông | Central London Reef | islet | coastline | Q6856755 |
| w244148094 | Đá An Lạc | 安乐礁 | Hallet Reef | — | reef | Q6821860 |
| w332539799 | Đảo Song Tử Đông | Parola Island | — | islet | coastline | Q1005307 |
| w428695500 | Đá Tốc Tan | Đá Tốc Tan | Alison Reef | — | reef | — |
| w435371531 | Đảo Hoa Dương | 华阳岛 | Huayang Islet | islet | coastline | — |
| w457119861 | đá Phúc Sĩ （đá Hi Ghen） | Higgens Reef | — | — | reef | — |
| w525384185 | Đảo Loại Ta | Kota Island | — | islet | coastline | Q1006110 |
| w537200587 | Đảo Chử Bích | 渚碧岛 | Subi Island | island | coastline | Q1150068 |
| w704074545 | Bãi Kim Phụng | Bãi Kim Phụng | — | — | reef | — |
| w704074547 | Bãi Ngự Bình | Bãi Ngự Bình | — | — | reef | — |
| w704074549 | Chim Biển | Owen Shoal | Owen Shoal | — | reef | Q6825336 |
| w704074552 | Đá Ba Kè | Đá Ba Kè | Bombay Castle | locality | reef | Q17151732 |
| w704402948 | Mỹ Hải (bãi ngầm) | Jubilee Bank | Jubilee Bank | — | reef | Q6785326 |
| w914181775 | Bãi Vũng Mây | Bãi Vũng Mây | Johnson Patch | — | reef | Q11060514 |
| w925479369 | đá An Nhơn | Lankiam Cay | — | islet | coastline | Q1089441 |
| w1190948446 | Đảo Núi Le C | Đảo Núi Le C | Cornwallis South Reef C Island | island | coastline | — |
| w1190948447 | Đảo Tốc Tan A | Đảo Tốc Tan A | Alison Reef A Island | islet | coastline | — |
| w1191582349 | Đảo Thuyền Chài | Đảo Thuyền Chài D | Barque Canada Reef D Island | island | coastline | — |
| w1352284997 | Đá Thanh Kỳ | Đá Thanh Kỳ | Ardasier Breakers Reef | — | reef | — |
| w1396126463 | Đảo Thuyền Chài E | Đảo Thuyền Chài E | Barque Canada Reef E Island | island | — | — |
| w1396133765 | Đảo Phan Vinh B | Đảo Phan Vinh B | Pearson Reef B Island | island | — | — |
| w1489841497 | Đảo Sinh Tồn Đông | Đảo Sinh Tồn Đông | Sin Cowe East Island | island | coastline | Q6775326 |

### Cờ review bổ sung

- Nhiều object cùng một khu vực/feature family có thể biểu diễn rạn san hô và các thực thể đảo/đá phụ (ví dụ Song Tử, Tốc Tan, Thuyền Chài, Tiên Nữ). Không gộp theo chuỗi tên; cần geometry và relation membership.
- Có các giá trị trùng hoặc gần trùng nhưng tên gốc khác nhau, ví dụ w159002390 và w159002397 cùng name tiếng Trung 扁参礁 và name:vi “đá Ninh Hoà”; cần kiểm tra geometry/duplicate mapping.
- Một số tên dùng chữ thường hoặc có biến thể trong ngoặc; giữ nguyên source values khi audit, không tự chuẩn hoá thành nhãn UI.
- Tag place/natural khác nhau: island/islet + coastline là mapping OSM cần xem geometry và profile; không kết luận chỉ từ tag.
- Wikidata ID là liên kết hỗ trợ tra cứu, không phải bằng chứng độc lập về tên tiếng Việt. Cần đối chiếu item, nguồn tham khảo, lịch sử sửa đổi OSM và nguồn địa danh đáng tin cậy.
- Tập candidate đã qua referential integrity nhưng điều đó không chứng minh tên đúng, địa vật hiện hữu, hoặc phù hợp làm nhãn mặc định.

Run evidence: Actions 46987616497 attempt 2 SUCCESS; artifact 15667312998, ZIP SHA-256 920a0fd41c3c56f437f5f284901626ca1711fa5a2efe99c5c7c113af1629be7f. Snapshot overlap QA PASS; chưa merge PBF, chưa chạy Planetiler, chưa tạo MBTiles/APK.
