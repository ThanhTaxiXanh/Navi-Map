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

## Đối chiếu nguồn địa danh độc lập — phiên 32 (2026-12-03)

Phạm vi: kiểm tra chéo tên tiếng Việt của candidate với tài liệu báo chí quốc phòng Việt Nam và Asia Maritime Transparency Initiative (AMTI, CSIS). AMTI là nguồn nghiên cứu độc lập về các thực thể và tên gọi theo bên sử dụng; không phải cơ quan chuẩn hóa địa danh của Việt Nam. QDND là nguồn báo chí chính thức của Quân đội nhân dân, có giá trị xác nhận cách gọi trong ngữ cảnh hoạt động thực tế nhưng không phải gazetteer tọa độ/địa danh đầy đủ. Wikidata/Mapcarta chỉ dùng để truy vết mã/alias, không coi là bằng chứng authoritative nếu thiếu references.

### Candidate được nguồn độc lập hỗ trợ ở cấp thực thể rộng

| OSM object | Tên OSM name:vi | Đối chiếu độc lập | Mức hỗ trợ và giới hạn |
|---|---|---|---|
| w238275873 | Đảo Song Tử Tây | AMTI: Southwest Cay — Đảo Song Tử Tây; QDND ghi Song Tử Tây trong danh sách điểm đảo | Mạnh ở cấp thực thể; kiểm tra polygon/đảo cụ thể sau geometry export |
| w244139917 | Đảo Trường Sa Đông | AMTI: Central Reef — Đảo Trường Sa Đông; QDND ghi đảo Trường Sa Đông | Mạnh ở cấp thực thể |
| w1489841497 | Đảo Sinh Tồn Đông | AMTI: Grierson Reef — Đảo Sinh Tồn Đông; QDND ghi đảo Sinh Tồn Đông | Mạnh ở cấp thực thể |
| w159002379 | Đá Lớn | AMTI: Discovery Great Reef — Đá Lớn; QDND nhắc Đá Lớn | Mạnh ở cấp thực thể |
| r16228430 | Đá Tiên Nữ | AMTI: Tennent Reef — Đá Tiên Nữ; QDND nhắc điểm Tiên Nữ | Mạnh ở cấp tên thực thể; OSM phân loại reef |
| w126171950 | Đảo Bến Lạc | AMTI: West York Island — Đảo Bến Lạc | Mạnh về tên Việt ngữ; AMTI ghi Philippines chiếm đóng, không phải bằng chứng về quản lý của Việt Nam |
| w332529925 | Đảo Bình Nguyên | AMTI: Flat Island — Đảo Bình Nguyên | Mạnh về tên Việt ngữ; AMTI ghi Philippines chiếm đóng |
| w332529933 | Đảo Vĩnh Viễn | AMTI: Nanshan Island — Đảo Vĩnh Viễn | Mạnh về tên Việt ngữ; AMTI ghi Philippines chiếm đóng |
| w332539799 | Đảo Song Tử Đông | AMTI bản tiếng Việt: Northeast Cay — Đảo Song Tử Đông | Mạnh về tên Việt ngữ; không đồng nhất với Song Tử Tây |
| w525384185 | Đảo Loại Ta | AMTI: Loaita Island — Đảo Loại Ta | Mạnh về tên Việt ngữ; phân biệt với Loaita Cay/Đảo Loại Ta Tây |
| r8007974 | Đá Công Đo | AMTI: Commodore Reef — Đá Công Đo; OSM name=Rizal Reef là một tên gọi theo Philippines | Mạnh ở cấp thực thể; giữ phân biệt tên theo ngôn ngữ/bên sử dụng |
| w1396133765 | Đảo Phan Vinh B | AMTI: Pearson Reef — Đảo Phan Vinh; QDND nhắc đảo Phan Vinh | Chỉ xác nhận tên thực thể rộng, chưa xác nhận hậu tố B |
| w1190948446 | Đảo Núi Le C | AMTI: Cornwallis South Reef — Đá Núi Le; QDND nhắc Núi Le và Núi Le B | Chỉ xác nhận tên thực thể rộng, chưa xác nhận hậu tố C |
| w1190948447 | Đảo Tốc Tan A | AMTI: Alison Reef — Bãi Tốc Tan; QDND nhắc Tốc Tan B | Chỉ xác nhận tên thực thể rộng; hậu tố A/B và loại địa vật còn phải kiểm tra |
| w428695500 | Đá Tốc Tan | AMTI: Alison Reef — Bãi Tốc Tan | Tên gốc gần khớp nhưng khác tiền tố Đá/Bãi; giữ trạng thái cần chuẩn hóa theo nguồn |
| w1191582349 | Đảo Thuyền Chài | AMTI: Barque Canada Reef — Bãi Thuyền Chài; QDND nhắc Thuyền Chài và Thuyền Chài D | Chỉ xác nhận tên cụm rộng; geometry đảo D phải xem riêng |

### Mâu thuẫn/nhầm ánh xạ cần ưu tiên

1. **w537200587 — Đảo Chử Bích / Subi Reef.** OSM gắn Wikidata Q1150068 (Subi Reef). AMTI gọi thực thể Subi Reef là **Đá Su Bi**; Mapcarta cũng ghi alias tiếng Việt “Đá Su Bi/Đá Xu Bi”. name:vi “Đảo Chử Bích” không khớp cách gọi được nguồn độc lập hỗ trợ. Ưu tiên kiểm tra lịch sử OSM, vị trí polygon và Wikidata trước khi hiển thị.
2. **w914181775 — Bãi Vũng Mây / Johnson Patch.** AMTI ghép **Bãi Vũng Mây** với Rifleman Bank, trong khi OSM object có name tiếng Anh Johnson Patch. Có thể gắn nhầm tên giữa hai thực thể; không hiển thị mặc định cho tới khi geometry/tọa độ được đối chiếu.
3. **r7160348 — Đảo Sơn Ca / Alicia Annie Reef.** AMTI ghép **Đảo Sơn Ca** với Sand Cay; OSM object có name tiếng Anh Alicia Annie Reef. Cần kiểm tra hai thực thể có đồng nhất không hay tên bị gắn nhầm.
4. **r11887493 — Đảo Mĩ Tế Bắc / Mischief Is.** AMTI ghép Mischief Reef với **Đá Vành Khăn**. name:vi “Đảo Mĩ Tế Bắc” khác cách gọi được AMTI hỗ trợ; cần xem geometry, relation membership và lịch sử tags, không tự sửa.
5. **w435371531 — Đảo Hoa Dương / Huayang Islet.** AMTI ghép Cuarteron Reef với **Bãi Châu Viên**. Có thể đây là đảo nhỏ bên trong rạn lớn, không nhất thiết cùng một đối tượng; cần geometry và quan hệ không gian trước khi kết luận.
6. **w159002347 — Đá Tiểu Nam Huân / Gaven Reefs South.** AMTI ghi Gaven Reefs là **Đá Ga Ven**. Có thể OSM đặt tên một phần phía nam của cụm rạn; chưa đủ căn cứ coi là sai, cần xác minh cấu trúc cụm và tên phân khu.
7. **w159002390 và w159002397 — đá Ninh Hoà.** Hai OSM way khác ID cùng mang name:vi và tên Trung Quốc giống nhau; kiểm tra geometry/bbox để phân biệt hai thực thể hay đối tượng trùng lặp.

### Candidate chưa có đối chiếu độc lập đủ mạnh

Các object còn lại giữ trạng thái UNVERIFIED_NAME cho tới khi có nguồn hỗ trợ trực tiếp: n302106004, n302106094, w106606362, w106606797, w159002342, w159002344, w159002345, w159002349, w159002354, w159002390, w159002392, w159002393, w159002395, w159002397, w238275658, w244138471, w244139480, w244148094, w324366342, w428691721, w704074545, w704074547, w704074549, w704074552, w704402948, w845732613, w914181780, w914181787, w925479369, w1154328325, w1274549629, w1352284997, w1396126463, r3299675, r4681493, r6375983, r7160349, r12530642, r13805091, r18244054. Danh sách tạm thời; sau geometry export cần rà lại từng hàng và loại bỏ ID đã có hỗ trợ trực tiếp.

### Nguồn đã đối chiếu

- Báo Quân đội nhân dân, “Cử tri Trường Sa và biên cương Tây Bắc gửi trọn niềm tin trong lá phiếu bầu cử” (15-05-2016), liệt kê 21 điểm bỏ phiếu gồm Song Tử Tây, Đá Lớn, Sinh Tồn Đông, Sơn Ca, Trường Sa Đông, Thuyền Chài, Tiên Nữ, Tốc Tan, Phan Vinh, Núi Le và các điểm khác: https://www.qdnd.vn/ho-so-su-kien/bau-cu-dai-bieu-quoc-hoi-va-dai-bieu-hdnd-cac-cap/tin-tuc/cu-tri-truong-sa-va-bien-cuong-tay-bac-gui-tron-niem-tin-trong-la-phieu-bau-cu-474168
- Báo Quân đội nhân dân, “Bài ca Trường Sa vắt qua hai thế kỷ: Bài 3: Trường Sa sâu lắng” (08-08-2024), đề cập đảo Trường Sa Đông, Núi Le, Phan Vinh, Tốc Tan B, Thuyền Chài D: https://www.qdnd.vn/phong-su-dieu-tra/ky-su/bai-ca-truong-sa-vat-qua-hai-the-ky-bai-3-truong-sa-sau-lang-tiep-theo-va-het-788637
- AMTI/CSIS, Vietnam Island Tracker: https://amti.csis.org/island-tracker/vietnam/
- AMTI/CSIS, Philippines Island Tracker (bản tiếng Việt), đối chiếu Bến Lạc, Song Tử Đông, Bình Nguyên, Vĩnh Viễn, Loại Ta và Đá Công Đo: https://amti.csis.org/philippin/?lang=vi
- AMTI/CSIS, trang riêng Đảo Bến Lạc: https://amti.csis.org/west-york-island/
- AMTI/CSIS, trang riêng Đảo Bình Nguyên: https://amti.csis.org/dao-binh-nguyen/?lang=vi
- AMTI/CSIS, trang riêng Đảo Vĩnh Viễn: https://amti.csis.org/dao-vinh-vien/?lang=vi

**Quyết định tạm thời:** không có tên nào được tự động duyệt vào style/overlay. Các mục được nguồn độc lập hỗ trợ chỉ xác nhận tên ở cấp thực thể rộng; hậu tố A/B/C/D/E, geometry nhỏ bên trong rạn và phân loại island/islet/reef vẫn cần review riêng. Các tên mâu thuẫn được gắn cờ chặn hiển thị mặc định cho đến khi hoàn tất geometry/history review.


## Rà soát geometry và vị trí — audit snapshot 261127 (2026-12-03)

### Kết quả export

- Audit run 46996807989 SUCCESS; artifact 15671212174. Candidate PBF qua `osmium check-refs --check-relations`: không thiếu node trong way, node/way trong relation.
- Inventory có 64 object name:vi. Geometry export có 63 object và thiếu geometry cho `r6375983` (Jackson Atoll).
- GeoJSON thô có 114 feature record: 51 way được xuất hai dạng `LineString` và `MultiPolygon` với cùng OSM ID, bbox và số vertex; 10 object khác chỉ có một geometry dạng MultiPolygon; 2 node có Point. Đây là hai biểu diễn của cùng object, không phải 51 cặp đối tượng OSM độc lập.
- Exporter đã được sửa trên WIP commit 509aa7fe để chỉ giữ một geometry/object, ưu tiên Polygon/MultiPolygon hơn đường viền LineString. Test regression mới xác nhận một OSM way có cả LineString + MultiPolygon chỉ xuất một feature MultiPolygon. Test workflow run 47007102388 SUCCESS (3 inventory + 7 overlap + 4 geometry tests). Bản artifact run 46996807989 vẫn là output trước khi sửa; kết quả 63 object/63 feature sau chọn ưu tiên được suy ra từ artifact hiện có, chưa phải artifact audit chạy lại bằng script mới.
- Bbox toàn bộ geometry candidate xuất được: 111.4672603, 7.1613063, 117.4217411, 11.4698678. Bbox center chỉ là locator; không dùng làm điểm điều hướng hay vị trí pháp lý.

### Các vị trí giúp phân biệt đối tượng

| OSM object | Bbox (lon/lat) | Nhận định geometry |
|---|---|---|
| w537200587 — Đảo Chử Bích / Subi Island | 114.0585911–114.1035064E; 10.9062455–10.9451488N | Vị trí trùng khu vực Subi Reef; tranh luận chính là tên tiếng Việt và phân loại đảo/rạn, không phải tọa độ |
| w914181775 — Bãi Vũng Mây / Johnson Patch | 111.5488593–111.5748832E; 7.803666–7.8601604N | Bbox center khoảng 111.5619E, 7.8319N, cách khoảng 12 km so với GPS AMTI công bố cho Rifleman Bank (7°46′06″N, 111°39′10″E). Có thể cùng vùng Bãi Vũng Mây/Rifleman Bank, nhưng OSM name:en=Johnson Patch khiến identity vẫn cần kiểm tra; chưa kết luận nhầm name:vi |
| r7160348 — Đảo Sơn Ca / Alicia Annie Reef | 115.4262506–115.4651754E; 9.3479981–9.418579N | Không trùng Sand Cay/Đảo Sơn Ca (khoảng 10.37N, 114.48E); IBRU mô tả Alicia Annie Reef tại khoảng 9°22′N, 115°27′E và ghi tên Việt “Đá Suối Ngọc”; gắn cờ mismatch mạnh |
| r11887493 — Đảo Mĩ Tế Bắc / Mischief Is. | 115.4979806–115.5793549E; 9.8973596–9.9338421N | Đúng vùng Mischief Reef; chưa đủ cơ sở kết luận “Đảo Mĩ Tế Bắc” sai vì OSM có thể đang mô tả đảo nhân tạo/thực thể con thay vì toàn rạn |
| w435371531 — Đảo Hoa Dương / Huayang Islet | 112.8255987–112.8323525E; 8.8619733–8.8685829N | Nằm đúng khu vực Cuarteron Reef/Bãi Châu Viên; có thể là islet bên trong rạn, không tự động coi là cùng thực thể với toàn reef |
| w159002347 — Đá Tiểu Nam Huân / Gaven Reefs South | 114.2471671–114.2894014E; 10.1528206–10.1697766N | Gần khu vực Gaven Reefs; hậu tố South có thể chỉ phần phía nam, chưa có nguồn đủ xác nhận tên riêng |
| w159002390 — đá Ninh Hoà | 114.4877221–114.4952882E; 9.8475775–9.8555135N | Một polygon riêng |
| w159002397 — đá Ninh Hoà | 114.5064329–114.516746E; 9.8631694–9.8735738N | Polygon khác, cách object trên khoảng vài km; không phải geometry trùng, nhưng dùng cùng name:vi/name tiếng Trung nên cần xác minh tên/quan hệ cụm |

### Đối chiếu tên được củng cố bởi vị trí

- Các cặp Song Tử Tây/Southwest Cay (`w238275873`), Trường Sa Đông/Central Reef (`w244139917`), Sinh Tồn Đông/Grierson Reef (`w1489841497`), Đá Lớn/Discovery Great Reef (`w159002379`), Tiên Nữ/Tennent Reef (`r16228430`), Bến Lạc/West York Island (`w126171950`), Bình Nguyên/Flat Island (`w332529925`), Vĩnh Viễn/Nanshan Island (`w332529933`), Song Tử Đông/Northeast Cay (`w332539799`), Loại Ta/Loaita Island (`w525384185`) và Công Đo/Commodore Reef (`r8007974`) có bbox phù hợp với các đối chiếu độc lập đã ghi ở trên. Đây là xác nhận tương thích vị trí + tên cấp thực thể rộng, không chứng minh mọi hậu tố/loại địa vật.
- `r7160348` không phải Sand Cay: bbox cách xa Sand Cay; IBRU Maritime Briefing mô tả Alicia Annie Reef ở khoảng 9°22'N, 115°27'E và ghi tên Việt “Đá Suối Ngọc”, trong khi Sand Cay ở khoảng 10°22'N, 114°28'E. Giữ `name:vi=Đảo Sơn Ca` ở trạng thái cần sửa/đối chiếu, không render mặc định.
- `w914181775` có bbox center khoảng 111.5619E, 7.8319N; AMTI công bố GPS Rifleman Bank (Bãi Vũng Mây) tại 7°46′06″N, 111°39′10″E, cách khoảng 12 km. Vị trí này tương thích ở cấp vùng rộng và không nên gọi là mismatch chỉ vì OSM name:en=Johnson Patch. Tuy vậy, AMTI xác định Rifleman Bank là feature ngầm rộng, còn OSM way có thể là một reef/patch con; cần xác minh relation/feature identity và history trước khi chuẩn hóa tên.
- `w537200587` có vị trí đúng vùng Subi Reef nhưng name:vi “Đảo Chử Bích” không tương ứng tên Việt AMTI nêu “Đá Su Bi”. Không tự thay tên nếu chưa truy lịch sử và nguồn.
- `r11887493` đúng vùng Mischief Reef; AMTI gọi toàn reef là “Đá Vành Khăn”. Tên OSM “Đảo Mĩ Tế Bắc” có thể phản ánh đảo nhân tạo/đối tượng con; cần phân biệt đối tượng trước khi đánh giá.
- `w435371531` Huayang Islet nằm trong khu Cuarteron Reef; AMTI nêu tên Việt cho toàn reef là “Bãi Châu Viên”, nhưng không phủ định tên riêng của islet. Giữ riêng, không gộp.
- `w159002347` Gaven Reefs South có vị trí ở rìa nam khu Gaven; tên cụm rộng “Đá Ga Ven” không đủ để kết luận tên phần phía nam sai.

### Geometry không xuất được: r6375983 — Jackson Atoll

- OSM inventory: `natural=reef`, `name:vi=Cồn san hô Jackson`, `name=Jackson Atoll`; candidate relation qua `check-refs -r` nhưng `osmium export` không tạo geometry. Đây có thể là relation dùng để nhóm các thực thể hoặc loại relation không được exporter chuyển thành polygon; chưa biết type/member roles do artifact hiện tại không lưu relation XML/OPL đầy đủ.
- NUS Centre for International Law công bố tọa độ tham khảo Jackson Atoll khoảng 10°29′52.82″N, 115°44′54.36″E và bản đồ bathymetry/reef flats. Đây chỉ là locator từ nguồn ngoài, không thay thế geometry của OSM relation và không được dùng tự tạo polygon.
- Việc tiếp theo nếu cần hiển thị: xuất OPL/XML riêng cho relation và member roles từ candidate PBF ở một lượt audit sau; xác định type, members, geometry semantics và nguồn trước khi quyết định.

### Nguồn bổ sung

- AMTI/CSIS Chinese-occupied features tracker: https://amti.csis.org/island-tracker/spratlyscn/ (crosswalk Subi Reef = Đá Su Bi; Mischief Reef = Đá Vành Khăn; Cuarteron Reef = Bãi Châu Viên; Gaven Reefs = Đá Ga Ven).
- International Boundaries Research Unit, *A Briefing on the Spratly Islands*, Maritime Briefing (1995/1996), bảng tên đa ngữ và vị trí; bản PDF: https://www.dur.ac.uk/media/durham-university/research-/research-centres/ibru-centre-for-borders-research/maps-and-databases/publications-database/Maritime-Briefings-%28Vol.-2-no.-1%29.pdf
- National University of Singapore, Centre for International Law, *Jackson Atoll* (2017), tọa độ và bathymetry: https://cil.nus.edu.sg/wp-content/uploads/2017/08/Jackson-Atoll-Final.pdf

**Quyết định sau geometry review:** không tự động đưa bất kỳ tên nào vào style/overlay. Tạm chặn nhãn mặc định của `r7160348` do mismatch mạnh; giữ `w914181775` ở trạng thái NEEDS_FEATURE_IDENTITY_REVIEW (tọa độ tương thích vùng Rifleman Bank nhưng OSM English name khác); tiếp tục điều tra `w537200587`; giữ `r11887493`, `w435371531`, `w159002347` ở trạng thái phân biệt thực thể con/cụm. `r6375983` không có geometry OSM xuất được. Không sửa OSM tags, không thêm polygon/đường biên và không suy luận chủ quyền từ nhãn.


### Đính chính sau kiểm tra GPS AMTI cho Bãi Vũng Mây

AMTI công bố GPS Rifleman Bank/Bãi Vũng Mây là 7°46′06″N, 111°39′10″E. Bbox center của OSM way `w914181775` (Johnson Patch / name:vi=Bãi Vũng Mây) khoảng 7.8319N, 111.5619E, cách GPS trên khoảng 12.3 km. Vì vậy kết luận trước rằng tọa độ không khớp Bãi Vũng Mây là quá mạnh; vị trí thực tế có thể thuộc cùng vùng feature rộng. IBRU còn liệt kê tên Bãi Vũng Mây/Cô Lin cho Collins/Johnson North ở một vị trí khác, nên các nguồn có thể đang mô tả những feature khác nhau trong khu vực. Trạng thái sửa thành NEEDS_FEATURE_IDENTITY_REVIEW, không phải CONFIRMED_MISMATCH và không chặn name:vi chỉ dựa trên khoảng cách. AMTI GPS reference: https://amti.csis.org/rifleman-bank/ và https://amti.csis.org/bai-vung-may/?lang=vi.
