# Audit nguồn mở rộng coverage MBTiles phía đông Trường Sa

Ngày rà soát: 2026-12-01

## Kết luận hiện tại

- MBTiles quốc gia hiện có bounds `100.60679,6.21835,114.64079,23.50247`; không thể hiện đầy đủ phần phía đông của phạm vi tọa độ Trường Sa được tài liệu Khánh Hòa nêu tới `117°20'E`.
- Nguyên nhân kỹ thuật có khả năng cao nằm ở **ranh giới cắt của Geofabrik Vietnam extract**, không phải do trường `bounds` của MBTiles bị khai báo thiếu. File `vietnam.poly` hiện hành kết thúc phía đông khoảng `114.6423°E` ở vĩ độ khoảng `11.35°N`; đây là clipping polygon của extract, không phải đường biên quốc gia hay ranh giới chủ quyền.
- Nguồn OSM mở rộng đáng kiểm tra là Geofabrik **South-East Asia** PBF. Snapshot `sea-261127.osm.pbf` được liệt kê ở mức khoảng 3.4 GB, cùng ngày snapshot với `vietnam-261127.osm.pbf` dùng trong benchmark z0–14. Clipping polygon `sea.poly` bao gồm điểm `117.333333°E, 9.4°N` và vùng kiểm tra `114.65–117.4°E, 6–12.5°N`.
- Đây mới là xác minh **phạm vi extract nguồn và tính sẵn có của snapshot**, chưa phải bằng chứng rằng PBF thực sự chứa đủ đảo/địa vật tại mọi điểm. Cần chạy audit PBF trước khi build MBTiles mới.

## Kết quả audit PBF — Actions run 46650344560 (2026-12-01)

Lần chạy đầu thất bại do runner không kết nối được `download.geofabrik.de`; lần chạy lại attempt 2 hoàn tất **SUCCESS**. Các bước cài Osmium, tải, xác minh MD5, đọc header, extract và lọc ứng viên đều thành công.

| Chỉ số | SEA snapshot | Vietnam snapshot |
|---|---:|---:|
| File | `sea-261127.osm.pbf` | `vietnam-261127.osm.pbf` |
| Kích thước | 3.698.183.742 bytes | 334.653.206 bytes |
| SHA-256 | `e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33` | `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38` |
| MD5 sidecar | PASS | PASS |
| Replication sequence | 398 | 4983 |
| Replication timestamp | `2026-11-27T21:21:21Z` | `2026-11-27T21:21:21Z` |

Hai PBF có replication timestamp khớp chính xác. Đây là điều kiện cần cho bước merge thử nghiệm; chưa tự nó chứng minh mọi object trùng ID đều tương thích.

Extract SEA với bbox xử lý `114.65,6.0,117.4,12.5`, strategy `complete_ways`, tạo PBF 5.993.687 bytes, gồm 906.346 nodes, 49.226 ways và 1.048 relations. Bounding box thực tế của extract là `110.8313771,4.1036667,127,22.6193592`; phạm vi rộng hơn bbox đầu vào do strategy hoàn thiện ways và tham chiếu, không phải bounds chính xác của vùng mục tiêu.

Bộ lọc `place=island`, `place=islet`, `natural=reef` tạo candidate PBF 531.052 bytes, gồm 87.249 nodes, 1.439 ways và 148 relations; bounding box candidate là `114.5853639,5.9916827,117.5129746,11.9935921`. File `known-name-hits.txt` có 0 dòng khớp danh sách tên tìm kiếm (Song Tử, Nam Yết, An Bang, Đá Tây, Spratly, Trường Sa). Kết quả này chỉ nói rằng bộ grep theo danh sách tên hiện tại không tìm thấy hit; chưa chứng minh không có địa danh phù hợp vì chưa kiểm tra toàn bộ tags/name variants bằng inventory độc lập.

Artifact log: [navi-map-eastern-spratlys-osm-source-audit, ID 15500402099](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46650344560/artifacts/15500402099), ZIP 6.424 bytes, SHA-256 `89f3b0b64ad7d89741de5688e6ff5f023d1652e369c1d908ed0964f059cb8a17`, hết hạn 2026-12-08 14:45 UTC.

**Chưa thực hiện:** merge hai PBF; `osmium check-refs` trên PBF hợp nhất; Planetiler; MBTiles; APK; kiểm thử Android. Không thay đổi MBTiles bounds hiện tại và không thêm polygon/đường biên biển hay khẳng định chủ quyền.


## Phiên 29 — inventory tên và kiểm tra tham chiếu (2026-12-02)

### Rà soát candidate có tên tiếng Việt

- Tạo báo cáo triage riêng trên WIP: `docs/eastern-spratlys-name-candidate-review.md`. Trong 28 candidate có `name:vi`: 2 node, 15 way, 11 relation; 22 mang `natural=reef`, 5 `natural=coastline`, 1 không có `natural`; 3 có `place=island`, 4 `place=islet`, 1 `place=locality`.
- Có các bất nhất cần xác minh: `r4681493` và `r7160348` có `natural=reef` nhưng name:vi bắt đầu bằng “Đảo”; `r3299675` vừa `place=island` vừa `natural=reef`; `w428691721` vừa `place=locality` vừa `natural=reef`. Không tự động phân loại lại, không đưa 28 tên vào overlay/style.
- Các tên OSM chỉ là dữ liệu do cộng đồng đóng góp; chưa được đối chiếu với nguồn địa danh có thẩm quyền. Báo cáo ghi đầy đủ ID, name/name:en/name:vi, tags và cờ cần kiểm tra.

### Thử nghiệm referential integrity — chưa có kết quả dữ liệu

- Bổ sung lệnh `osmium check-refs --check-relations` cho SEA snapshot, Vietnam snapshot và eastern regional extract; script WIP commit `c5f4199cd6a4acf5365e0cb19fd1a37fabe42e78`. Test run `46904484849` SUCCESS: Bash syntax, Python compile và 10/10 unit tests PASS.
- Audit run `46904591766`, job `143543177892`, checkout chính xác source commit `e2b9feac4a596f323f9b611716a6fe0140f7a2f9`. Setup, checkout, cài Osmium 1.16.0, preflight và 10 unit tests đều SUCCESS. Bước tải SEA PBF thất bại ngay ở URL `download.geofabrik.de`: curl kết thúc exit 7 sau 9 lần thử, mỗi lần báo connection refused. Không tải được PBF trong run này, vì vậy **không có lệnh check-refs nào được thực thi**.
- Artifact log-only ID `15617241742`, 958 bytes, SHA-256 `e4aa90cb1e8e5630c47723b2a60a59851a339b6e18c974a637b8035d495d2bea`, hết hạn 2026-12-09 14:39 UTC. Không chứa PBF.
- Workflow đã được khôi phục về manual-only; WIP head sau các cập nhật tài liệu là `969cd43b38ea0c014666151cc53f9c0ee889f7f9`. Không lặp lại tải ngay khi host từ chối kết nối; chờ nguồn ổn định trước khi chạy lại.

### Lưu ý chiến lược extract

Theo [tài liệu chính thức Osmium extract](https://docs.osmcode.org/osmium/latest/osmium-extract.html), `complete_ways` bảo đảm ways có đủ node tham chiếu nhưng **relations không được bảo đảm đầy đủ**. Strategy `smart` hoàn thiện multipolygon relations mặc định; có thể yêu cầu thêm loại relation bằng `-S types=...`, hoặc `-S types=any` để yêu cầu hoàn thiện mọi loại relation (có thể làm extract lớn hơn đáng kể). Vì thế, khi tải nguồn hoạt động trở lại:
1. Kiểm tra referential integrity nguồn SEA đầy đủ và Vietnam PBF riêng.
2. Chạy `check-refs -r` trên extract `complete_ways` như phép đo chẩn đoán; không coi lỗi relation trên extract này là bằng chứng nguồn SEA hỏng.
3. Nếu pipeline downstream cần relation hoàn chỉnh, benchmark extract `smart` với tập type phù hợp; chỉ chọn `types=any` nếu thật sự cần mọi loại relation và runner đủ tài nguyên.
4. Chỉ sau khi kiểm tra PBF/extract và overlap QA đạt mới lập kế hoạch Planetiler. Không merge PBF hoặc tạo MBTiles trong giai đoạn này.

## Phiên 30 — khôi phục kiểm tra Geofabrik (2026-12-02)

- Geofabrik có thông báo sắp xếp lại thư mục download vào tháng 11/2026; tuy nhiên không thể suy luận rằng mọi URL snapshot cũ đều chuyển sang đường dẫn lồng thêm thư mục.
- Workflow probe nhẹ [46905831208](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46905831208), job 143547610543, SUCCESS. HEAD từ GitHub Actions runner:
  - SEA URL hiện tại `https://download.geofabrik.de/asia/sea/sea-261127.osm.pbf`: HTTP 200.
  - Vietnam URL hiện tại `https://download.geofabrik.de/asia/vietnam/vietnam-261127.osm.pbf`: HTTP 200.
  - Hai đường dẫn giả định có thêm một cấp thư mục `/sea/` hoặc `/vietnam/` đều HTTP 404.
  - Không tải byte PBF nào trong probe. Kết luận: giữ nguyên URL snapshot hiện tại; không đổi script theo suy đoán từ ví dụ cấu trúc thư mục mới.
- Sau khi probe xác nhận kết nối, audit đầy đủ được kích hoạt một lần: [run 46905958866](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46905958866), job 143548064171, checkout commit `3302cc310740670bbdfe6f47464e7d9f27420b09`. Setup, checkout, cài Osmium 1.16.0, Bash/Python preflight và 10 unit tests PASS; bước tải/kiểm tra dữ liệu đang chạy tại lần cập nhật này, chưa có kết luận check-refs. Workflow audit và probe đã được khôi phục manual-only sau khi kích hoạt; không có push trigger thường trực.
- Run 46904591766 trước đó thất bại do connection refused; run 46905831208 chứng minh endpoint đã truy cập lại được tại thời điểm probe. Đây không chứng minh mọi lượt tải lớn sẽ thành công; phải chờ audit terminal và kiểm tra artifact.

## Nguồn và giấy phép

| Nguồn | Vai trò | Giấy phép / giới hạn |
|---|---|---|
| [Geofabrik Vietnam PBF](https://download.geofabrik.de/asia/vietnam/) | Nguồn OSM đang dùng | Dữ liệu OSM theo ODbL 1.0; phải ghi công OpenStreetMap và áp dụng share-alike cho cơ sở dữ liệu phái sinh |
| [Geofabrik South-East Asia PBF](https://download.geofabrik.de/asia/sea/) | Nguồn OSM ứng viên để lấy phần ngoài clipping Vietnam | Cùng điều kiện ODbL 1.0; trang tải hiện liệt kê PBF cỡ 3.4 GB |
| [Geofabrik Vietnam clipping polygon](https://download.geofabrik.de/asia/vietnam.poly) | Xác định vùng extract Vietnam hiện tại | Là polygon cắt dữ liệu của Geofabrik, không phải biên giới pháp lý |
| [Geofabrik SEA clipping polygon](https://download.geofabrik.de/asia/sea.poly) | Xác minh extract SEA bao trùm điểm/phạm vi kiểm tra | Polygon OSM produced work theo ODbL 1.0; không dùng làm đường biên hiển thị |
| [Geofabrik technical details](https://download.geofabrik.de/technical.html) | Mô tả cách tạo extract và vai trò file .poly | Geofabrik nêu PBF là dữ liệu OSM raw, không lọc; .poly phản ánh clipping boundary |
| [OpenStreetMap copyright](https://www.openstreetmap.org/copyright) | Điều kiện sử dụng OSM | ODbL 1.0; attribution và share-alike |
| [Thông tin tọa độ Trường Sa — Khánh Hòa](https://dulichso.khanhhoa.gov.vn/article/bia-chu-quyen-quan-dao-truong-sa-tai-dao-song-tu-tay-va-dao-nam-yet-980) | Chỉ làm căn cứ định vị vùng cần audit | Trang không nêu license tái sử dụng dữ liệu rõ ràng; không sao chép hình học/bản đồ từ nguồn này |

## Phát hiện từ kiểm tra polygon

- Vietnam extract polygon có điểm cực đông đã đọc được khoảng `114.6423°E`; điều này phù hợp với bounds MBTiles hiện tại khoảng `114.64079°E`.
- SEA polygon được lấy trực tiếp từ kho clipping polygon công khai của Geofabrik. Kiểm tra point-in-polygon cho kết quả **inside** tại `117.333333°E, 9.4°N`, và bốn góc của bbox thử nghiệm `114.65,6.0,117.4,12.5` đều nằm trong polygon.
- Bbox này chỉ là cửa sổ xử lý dữ liệu để audit, không phải đường biên, vùng biển, hay khẳng định chủ quyền. Cần thu hẹp/cắt chính xác hơn nếu QA cho thấy bbox lấy thừa địa vật ngoài mục tiêu.

## Phương án kỹ thuật đề xuất — chưa chạy

1. Dùng hai snapshot có cùng ngày: `vietnam-261127.osm.pbf` và `sea-261127.osm.pbf`. Tải sidecar MD5, kiểm tra MD5, ghi SHA-256, kích thước và replication timestamp trong header.
2. Trên PBF SEA, tạo extract phụ cho vùng phía đông bằng Osmium, ví dụ bbox thử nghiệm `114.65,6.0,117.4,12.5`, strategy `complete_ways`. Không dùng strategy `simple`, vì ways có thể thiếu node tham chiếu.
3. Chỉ thử `osmium merge` extract phụ với Vietnam PBF nếu xác minh được hai input cùng một snapshot/replication timestamp và object trùng ID/version tương thích. Osmium yêu cầu input đã sort và cảnh báo không merge dữ liệu non-history từ các thời điểm khác nhau. Nếu khác timestamp hoặc phát hiện version xung đột, dừng; không ép merge.
4. Trước Planetiler: kiểm tra `osmium fileinfo --extended`, object ordering, duplicate/version anomalies và `osmium check-refs`; ghi rõ số node/way/relation, bounds thực tế và các đối tượng đảo/đá/rạn có tag trong vùng.
5. Chỉ khi PBF qua kiểm tra mới benchmark Planetiler z0–14 từ **một PBF đã hợp nhất hợp lệ**, tạo một MBTiles duy nhất. Không vá trực tiếp hàng tile MBTiles cũ và không chỉ sửa metadata bounds.
6. QA vector tiles tại các điểm đảo/đá có thật trong PBF, nhiều zoom; xác nhận tile có dữ liệu và decode không lỗi. Sau đó mới build APK và thử render/airplane mode trên Android.
7. Ghi lại dung lượng download 3.4 GB, disk preflight, peak RAM/disk, thời gian, MBTiles size và SHA-256. Nếu runner không đủ tài nguyên hoặc artifact vượt giới hạn, dừng an toàn và thiết kế chia vùng/zoom; không tự giảm zoom.

## Workflow audit nguồn đã chuẩn bị

- Đã tạo nhánh thử nghiệm riêng `wip/2026-12-01-eastern-spratlys-audit` từ main.
- Script `data-pipeline/scripts/audit-eastern-spratlys-osm-source.sh` tải hai snapshot `261127`, kiểm MD5 + SHA-256, lưu `osmium fileinfo --extended`, trích bbox phụ bằng `complete_ways` và thống kê ứng viên `place=island`, `place=islet`, `natural=reef`.
- Workflow `.github/workflows/audit-eastern-spratlys-osm-source.yml` có `workflow_dispatch` và push trigger giới hạn nhánh WIP chuyên biệt, quyền chỉ `contents: read`, timeout 120 phút, upload log nhỏ; không upload PBF và không build/publish MBTiles.
- Actions run `46650344560`, attempt 2 SUCCESS; attempt 1 lỗi kết nối tạm thời đến Geofabrik. Nội dung PBF và replication timestamp đã được kiểm tra như phần kết quả bên trên.

## Rủi ro và cổng quyết định

- Snapshot cùng ngày chưa tự động chứng minh hai file có cùng replication timestamp; phải đọc header trước merge.
- Bbox có thể lấy thêm địa vật ở vùng lân cận. Không thêm đường biên biển hoặc polygon chủ quyền để giới hạn dữ liệu.
- PBF SEA lớn hơn khoảng mười lần PBF Vietnam; tải thành công trên runner Ubuntu 24.04. Thời gian download + audit gần 1 giờ 50 phút trong lần chạy thành công; runner còn khoảng 81 GiB trống sau audit. Đây là số đo của run cụ thể, không bảo đảm lần chạy khác.
- OSM là dữ liệu cộng đồng; không được diễn giải việc có/không có đối tượng trên OSM thành kết luận pháp lý hay tuyên bố về chủ quyền.
- Chưa merge PBF, chưa chạy `osmium check-refs` trên bản hợp nhất, chưa có MBTiles mở rộng, APK mới hoặc kiểm thử thiết bị cho coverage phía đông. Bộ grep tên địa danh đang có 0 hit nên cần kiểm tra inventory tên/tags đầy đủ trước khi quyết định dùng dữ liệu. Trạng thái task: **ĐÃ XÁC MINH SNAPSHOT VÀ EXTRACT ỨNG VIÊN / CHƯA QA MERGE / CHƯA CÓ MBTILES**.

## Tài liệu tham khảo kỹ thuật

- [Osmium extract manual](https://docs.osmcode.org/osmium/latest/osmium-extract.html): bbox/polygon extraction, strategy `complete_ways` và `smart`.
- [Osmium merge manual](https://docs.osmcode.org/osmium/latest/osmium-merge.html): input phải sorted; object trùng được giữ một lần; không merge non-history files từ các thời điểm khác nhau.
- [OSM Foundation attribution guidelines](https://osmfoundation.org/wiki/Licence/Attribution_Guidelines): attribution cho map tương tác và derivative database.


## Phiên 23 — inventory đầy đủ tên/tags (đang chạy)

- Trên nhánh riêng `wip/2026-12-01-eastern-spratlys-audit`, bổ sung `data-pipeline/scripts/inventory-osm-candidate-names.py`. Script đọc OPL của toàn bộ candidate PBF, giải mã percent-encoding và liệt kê object ID/type, `name`, `name:vi`, `name:en`, mọi khóa `name:*`, tên phụ và tag phân loại như `place`, `natural`, `geological`, `reef`, `atoll`, Wikidata/Wikipedia; đồng thời đếm mọi tag key. Kết quả dự kiến là TSV + summary, không chỉ grep một danh sách tên cố định.
- Workflow được chuyển về `workflow_dispatch` manual-only sau khi các push liên tiếp tạo hai run; việc này tránh tự kích hoạt lặp lại cho các lần chỉnh sửa nhỏ tiếp theo. Hai run đã tạo trước khi tắt push trigger vẫn tồn tại:
  - Run `46715370357`, head `1c70ba6c3dfa07ef3ae704d253902845c0ffa6bf`: đang `in_progress` tại bước audit lúc đối soát; checkout đã hoàn tất trước lần sửa mở rộng `name:*`.
  - Run `46715392094`, head `be0f445d4107df8f18bcfb990d0003c939a81e3e`: đang `pending`; do checkout tham chiếu tên nhánh WIP, dự kiến lấy phiên bản script mới nhất khi job bắt đầu, nhưng phải xác minh bằng log checkout và artifact.
- Sau khi run đầu kết thúc, chỉ dùng kết quả của run có inventory mới nhất; không coi run cũ là bằng chứng cho tất cả khóa `name:*`. Chưa có kết quả inventory, chưa merge PBF, chưa chạy `osmium check-refs -r`, chưa chạy Planetiler.
- Các commit WIP của phiên: `23d0d9018acf129d708d10b8232e20669c773304` (script inventory), `1c70ba6c3dfa07ef3ae704d253902845c0ffa6bf` (gắn inventory vào audit), `be0f445d4107df8f18bcfb990d0003c939a81e3e` (thêm path trigger), `a18bad194cbc6ac68ee6361db37f5ff52427f4f7` (manual-only), `62629dae6d1a3b05f22bc1c2b10a05e961ed1259` (bao phủ mọi khóa `name:*`).


## Phiên 26 — parser OPL đã sửa và inventory snapshot 261127 (2026-12-02)

- Phát hiện artifact inventory trước đó không đáng tin cậy: parser cũ dùng URL unquote trong khi Osmium OPL mã hóa ký tự theo %HEX% Unicode code point và các tag được nối trong một trường T. Không sử dụng kết quả parser cũ để kết luận.
- Parser mới data-pipeline/scripts/inventory-osm-candidate-names.py tách tag field trước, parse key/value, giải mã %HEX%, xuất TSV tab-delimited; 3 unit tests PASS (Unicode/special chars, multi-tag/name variants, candidate-tag counts).
- Audit run [46856212456](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46856212456) SUCCESS, job 143373329901; checkout WIP HEAD 1769368ae93003c3b6ce2caa19ef804d1a1e9222; preflight và audit đều PASS. [Artifact 15600892004](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46856212456/artifacts/15600892004), ZIP SHA-256 9fc5c91457b99374eda0fdf943c3eab35256ce8c604094ec0eee41e1a984e7da; TSV SHA-256 4cf4a5aa3757a978d0d05b6ad52165a3058b3f2517e6df7cc54b924a298f4fcb.
- SEA PBF: 3,698,183,742 bytes, MD5 sidecar PASS, SHA-256 e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33. Vietnam PBF: 334,653,206 bytes, MD5 sidecar PASS, SHA-256 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38. Both replication timestamps exactly 2026-11-27T21:21:21Z.
- Inventory: 88,836 PBF objects total including referenced members; 1,028 objects actually tagged candidate (53 place=island, 211 place=islet, 764 natural=reef); 295 candidate objects carry a name; 28 candidate objects carry name:vi. Distinguish total PBF object count from actual candidate-feature count.
- OSM name tags are community data, not proof of legal status/sovereignty. The bbox is a processing window only. No PBF merge, merged-dataset check-refs, Planetiler, MBTiles or APK in this session. Next QA: review 295 named candidates, object IDs/versions and reference compatibility across the matching SEA/Vietnam snapshots before any merge decision.


## Phiên 28 — đối chiếu overlap SEA/Vietnam snapshot hoàn tất (2026-12-02)

### Kết quả kiểm tra hai PBF

- Workflow audit [run 46856212456, attempt 2](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46856212456) hoàn tất **SUCCESS**, job 143447503325. Log checkout chứng minh job dùng WIP HEAD 6e8b224d71b7be4b466e9bbbab4288080215b075 (dù event head SHA của run là 1769368ae93003c3b6ce2caa19ef804d1a1e9222, do workflow checkout theo tên branch WIP). Cả hai unit suites chạy trước download: 3 parser tests + 6 comparator tests PASS.
- Artifact mới nhất: [15608019801](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46856212456/artifacts/15608019801), 28.156 bytes, SHA-256 ZIP 4e110e3388b20593d2452f32ce419e9cacb1d96aca133eb304778c912f536fe0, hết hạn 2026-12-09 13:26 UTC. Artifact chứa logs, JSON QA và TSV inventory; không chứa PBF.
- Hai nguồn Geofabrik snapshot 261127 có MD5 sidecar PASS và SHA-256 không đổi:
  - SEA: 3.698.183.742 bytes; e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33.
  - Vietnam: 334.653.206 bytes; 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38.
  - Replication timestamp của hai snapshot khớp chính xác 2026-11-27T21:21:21Z.
- Vùng trích từ SEA để đối chiếu Vietnam dùng bbox xử lý 100.60,6.20,114.65,23.51, strategy complete_ways; PBF 573.019.100 bytes, 80.286.793 nodes, 8.699.886 ways, 40.751 relations. Bounds dữ liệu thực tế rộng hơn bbox do hoàn thiện ways/references.
- Kết quả snapshot-overlap-qa.json:

| Chỉ số | Kết quả |
|---|---:|
| Shared object IDs | 51.767.453 |
| Version mismatch | 0 |
| Content mismatch | 0 |
| Metadata mismatch | 0 |
| Exact data match | 51.767.453 |
| Right-only (có trong Vietnam nhưng không có trong SEA extract) | 0 |
| Left-only (chỉ có trong SEA extract) | 37.259.977 |
| QA status | PASS |

- Diễn giải: mọi object trong Vietnam PBF đều có mặt trong vùng trích từ SEA và 51,7 triệu object chung khớp version, tags/coordinates/references và metadata. 37,3 triệu object chỉ ở phía SEA phản ánh dữ liệu bổ sung/phạm vi extract rộng hơn; không phải xung đột ID. Đây là kiểm tra bao phủ/tương thích theo object, không phải thao tác merge.
- Candidate inventory giữ nguyên: 1.028 candidate features (53 island, 211 islet, 764 reef), 295 có tên, 28 có name:vi. Cần review nguồn/tính hợp lý từng tên trước khi thêm vào map; OSM tags không phải căn cứ kết luận pháp lý/chủ quyền.

### Gia cố cổng QA sau khi đọc artifact

- Phát hiện comparator cũ ghi nhận metadata_mismatch nhưng không đưa nó vào điều kiện PASS. Đã sửa trên WIP để PASS chỉ khi version_mismatch=0, content_mismatch=0, metadata_mismatch=0 và right_only=0; exact_data_match cũng yêu cầu metadata khớp.
- Thêm regression test chứng minh metadata mismatch và object thiếu từ SEA đều phải REVIEW_REQUIRED.
- WIP commits: cf9a5549e729e74228449ebeb138d449db4c938e, bdcf6a0e3e49d972618ff314475056cbc88a9988, a391ecd199aaf625de9774fffcecc9e8ab8a3dec, 5abc26e63f382a06e63a2c266828e78c77b896d5. WIP HEAD cuối phiên: 5abc26e63f382a06e63a2c266828e78c77b896d5.
- Test workflow [46903501892](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46903501892) SUCCESS trên WIP HEAD cuối: 3 parser tests + 7 comparator tests = **10/10 PASS**.

### Trạng thái và giới hạn

- Kết luận cổng snapshot overlap: **PASS**. Đây là bằng chứng mạnh rằng SEA snapshot có thể thay thế Vietnam snapshot trong vùng đối chiếu mà không làm mất hoặc thay đổi object Vietnam; chưa phải xác nhận merge an toàn toàn cục, vì vùng trích dùng complete_ways và bounds mở rộng theo tham chiếu.
- Chưa chạy osmium merge, chưa chạy osmium check-refs -r trên dữ liệu hợp nhất, chưa chạy Planetiler, chưa tạo MBTiles/APK. Không thay đổi app, không merge WIP vào main, không publish/deploy.
- Bước tiếp theo: kiểm tra referential integrity của input/extract và thiết kế nguồn tile pipeline dùng một snapshot SEA duy nhất hoặc extract phù hợp; chỉ tạo MBTiles mới sau khi review candidate names, check-refs và xác định clipping window chính xác. Không ghép nguyên SEA PBF 3.7 GB với Vietnam PBF một cách mù quáng.


## Phiên 31 — phân loại reference integrity và smart extract (2026-12-03)

### Audit nguồn snapshot 261127 — run 46905958866

- Run [46905958866](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46905958866) kết thúc FAILURE tại commit WIP 3302cc310740670bbdfe6f47464e7d9f27420b09; artifact [15630917962](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46905958866/artifacts/15630917962), ZIP 29.064 bytes, SHA-256 `0e1f9b735e1eddc46b745db13c3095844e714eeb918c7a81a705ea2e3a355921`, hết hạn 2026-12-09 16:21 UTC.
- SEA/Vietnam downloads đều hoàn tất; MD5 sidecar PASS. SHA-256 và size khớp các lần audit trước: SEA 3.698.183.742 bytes, `e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33`; Vietnam 334.653.206 bytes, `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38`.
- `osmium check-refs --check-relations` báo:
  - SEA: thiếu 526 nodes, 74.231 ways, 2.295 relations được tham chiếu từ relations.
  - Vietnam: thiếu 347 nodes, 39.905 ways, 2.190 relations được tham chiếu từ relations.
  - Eastern extract strategy `complete_ways`: thiếu 77 nodes, 13.220 ways, 269 relations được tham chiếu từ relations.
  - **Cả ba file đều có 0 node thiếu trong ways.**
- Snapshot overlap vẫn PASS: 51.767.453 shared IDs; version/content/metadata mismatch đều 0; right_only=0; left_only=37.259.977. Đây là kiểm tra tương thích theo object, không phải merge.
- Diễn giải: [Osmium check-refs manual](https://docs.osmcode.org/osmium/latest/osmium-check-refs.html) quy định không có `-r` chỉ kiểm tra node references trong ways; `-r` mới kiểm tra thêm relation members. [Osmium extract manual](https://docs.osmcode.org/osmium/latest/osmium-extract.html) ghi rõ `complete_ways` làm ways reference-complete nhưng relations không được bảo đảm đầy đủ; referential integrity thường bị phá vỡ ở regional extracts. Do đó không dùng mọi missing relation member trên Geofabrik extracts làm bằng chứng PBF hỏng. Vẫn phải kiểm tra riêng các relation candidate sẽ dùng để tạo geometry.
- Không merge, không chạy Planetiler, không tạo MBTiles/APK.

### Điều chỉnh QA trên WIP và lượt audit tiếp theo

- WIP script commit `2137acd8f47256da61331b508d9e11c025b95fa4`: tách node→way check thành hard gate; relation check trên SEA/Vietnam/eastern extract được giữ như diagnostic; chuyển eastern extract sang `smart` (mặc định hoàn thiện multipolygon relations); thêm `check-refs -r` riêng cho candidate PBF làm hard gate.
- Test run [46987539665](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46987539665) SUCCESS: Bash syntax, Python compile và 10/10 unit tests PASS.
- Audit run [46987616497](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46987616497) được kích hoạt một lần từ WIP source commit `cd34592fcf7687be33b3cdd2650a618f4d9499f9`; setup, checkout, Osmium 1.16.0 và preflight PASS; bước audit dữ liệu đang chạy tại thời điểm ghi nhận.
- Workflow audit đã trở lại manual-only ở WIP commit `dcb27a9063fe033b0667bf0aec6f042bf0742fb2`; không có push trigger thường trực.
- Chưa có kết quả smart extract/candidate relation QA mới; không dùng run đang chạy làm bằng chứng PASS. Bước tiếp theo: theo dõi run 46987616497 đến terminal, đọc candidate check-refs và overlap QA artifact; chỉ khi candidate relation integrity PASS mới cân nhắc pipeline dữ liệu tiếp.


## Phiên 31 — audit smart extract và candidate relation integrity (2026-12-03)

Run [46987616497](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46987616497), attempt 2, job 143848109319, hoàn tất SUCCESS; checkout đúng source SHA `cd34592fcf7687be33b3cdd2650a618f4d9499f9`. Artifact `15667312998`, 43.984 bytes, SHA-256 ZIP `920a0fd41c3c56f437f5f284901626ca1711fa5a2efe99c5c7c113af1629be7f`, hết hạn 2026-12-09T23:33:42Z. Attempt 1 chỉ là lỗi kết nối trước download; không dùng làm kết quả QA.

### Nguồn và snapshot
- SEA PBF: 3.698.183.742 bytes, MD5 sidecar PASS, SHA-256 `e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33`; replication sequence 398.
- Vietnam PBF: 334.653.206 bytes, MD5 sidecar PASS, SHA-256 `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38`; replication sequence 4983.
- Cả hai có replication timestamp chính xác `2026-11-27T21:21:21Z`; node→way integrity PASS (missing nodes in ways = 0).
- `check-refs -r` vẫn báo relation members thiếu ở regional/source extracts: SEA 526 nodes, 74.231 ways, 2.295 relations; Vietnam 347 nodes, 39.905 ways, 2.190 relations. Đây được giữ là PARTIAL_REVIEW/diagnostic, không tự động xem là hỏng nguồn.

### Smart extract và candidate gate
- Eastern bbox audit `114.65,6.0,117.4,12.5`, Osmium 1.16.0 strategy `smart` (default multipolygon relation completion) hoàn tất trong 1 phút 41 giây, peak memory 4.008 MB; output 7.808.283 bytes, 1.207.305 nodes, 53.113 ways, 1.048 relations. Data bbox rộng hơn cửa sổ do các đối tượng hoàn thiện/tham chiếu; không phải ranh giới pháp lý.
- Candidate filter `place=island`, `place=islet`, `natural=reef` tạo PBF 2.056.803 bytes, gồm 340.395 nodes, 3.235 ways, 148 relations. `osmium check-refs -r` trên candidate PBF PASS: missing nodes/ways/relations in relations = 0; nodes in ways missing = 0. Đây là cổng relation integrity cụ thể cho tập ứng viên đã lọc.
- Inventory TSV có 3.045 hàng object được liệt kê; 64 hàng có `name:vi` và thuộc các candidate có tag phù hợp. Summary ghi 1.486 objects mang candidate tags và 495 objects có name tags trong PBF candidate/inventory. Đây là ứng viên OSM cần rà soát từng đối tượng, không phải danh sách địa danh đã xác minh authoritative; không tự động đưa tên vào style/overlay.
- Snapshot overlap QA PASS: 51.767.453 shared object IDs; version/content/metadata mismatch = 0; right_only = 0; left_only = 37.259.977. Chứng minh tính nhất quán của các object trùng trong vùng overlap, không phải thao tác merge PBF.
- Audit status: source extract, candidate inventory, candidate relation integrity và overlap QA đã hoàn tất. Source relation completeness vẫn PARTIAL_REVIEW; smart extract mặc định chỉ hoàn thiện multipolygon, không bảo đảm mọi loại relation. Không merge PBF, không chạy Planetiler, không tạo MBTiles/APK, không publish/deploy.

Artifact logs chỉ chứa log/TSV/JSON, không chứa PBF. Workflow audit đã khôi phục manual-only ở WIP HEAD `dcb27a9063fe033b0667bf0aec6f042bf0742fb2`. Test workflow `46987539665` SUCCESS, 10/10 unit tests PASS; Bash/Python preflight PASS.
