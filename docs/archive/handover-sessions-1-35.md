Trạng thái: ĐÃ BÀN GIAO — phiên 35 (2026-12-03). Đã phát hành thành công gói MBTiles Offline quốc gia zoom 0–14 và manifest tại GitHub Release data-latest theo chấp thuận của chủ dự án.
Main HEAD đầu phiên: 4ae3ce7c7f1f7561ecfb9d4d048fe13e48c2a5aa. Handover mở phiên 35 commit 7f3a92ba005502f79d567b99c1e47b550e436348. Đã đối soát 15 commit, 7 nhánh WIP và Actions.
Release: https://github.com/ThanhTaxiXanh/Navi-Map/releases/tag/data-latest; tag data-latest trỏ main commit 7f3a92ba005502f79d567b99c1e47b550e436348.
Assets: vietnam-national-z0-14.mbtiles 385,613,824 bytes, SHA-256 46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506; manifest.json 1,727 bytes, SHA-256 c253d68f4d0e76c419f2b21dce82e07b39a018dec759b6d7e945f393aef199df; NOTICE.txt 595 bytes, SHA-256 f76bfd3d9954425109fb108e16b718e9a04feb88daa8af85a77e0995c2c2da9f. Release API asset states all uploaded; MBTiles asset digest matches the independently verified source SHA-256.
Nguồn dữ liệu: Geofabrik Vietnam / OpenStreetMap snapshot 2026-11-27; 482,712 tiles, zoom 0–14, 16 vector layers, transportation_name layer present; SQLite integrity_check=ok; bounds 100.60679,6.21835,114.64079,23.50247. Attribution © OpenStreetMap contributors; © OpenMapTiles; NOTICE/manifest include ODbL 1.0/source details.
Publish workflow run 47017579748 COMPLETED/SUCCESS. Workflow restored to workflow_dispatch-only at WIP commit 32d23c57eabeae1a1812581dd20f9bbba9346e90; docs update on WIP commit c9e0ce52be2ddc651f9d8aee8833635b8cf4b31c. No permanent automatic publish trigger. Initial attempts failed before publishing (credential-expression escaping, then incorrect local artifact path); corrected and final run succeeded.
Important coverage limitation: bounds end near 114.64°E and do not cover full eastern extent of Trường Sa to 117°20'E. Package contains no maritime boundary/sovereignty lines. Six island markers/labels are app overlay, not island polygons.
App WIP: wip/2026-12-03-online-offline-islands; previous Android Online/Offline build run 47013903865 SUCCESS, APK SHA-256 11a0621ecffc0922dba9ab777ccc732274a05b5a284b89484e1ea4c75d0fd221; app parser schema v1 matches manifest fields. No new APK build and no physical-device download test in session 35. Next: owner installs that APK, opens Cài đặt → Tải bản đồ Offline, waits for verified download, switches Offline, then tests airplane mode and zoom 12–14 road labels.
No merge of app WIP to main, no APK release, no paid services, no repository settings/secrets/permission changes.

Trạng thái: HOÀN TẤT PHẦN CODE/CI — phiên 34 (2026-12-03). Mục tiêu Online mặc định + tải MBTiles Offline từ Cài đặt, nhãn sáu đảo chính, tăng nhãn đường ở zoom 10–14.
Main HEAD đầu phiên: cedadb33094a31d6fb870d2ec806f6de218aa7b3. Main Handover phiên 34 mở tại commit 6284ae8b6a7f135306796a34e10a4ac08255107b; workflow CI được thêm và khôi phục manual-only.
WIP: wip/2026-12-03-online-offline-islands @ e3fe0c5b6e614d8c0885374ddd1b61d95ca7faca. Không merge vào main, không tạo Release/publish.
Thay đổi: app mặc định OpenFreeMap Online; Cài đặt cho chọn Online/Offline, tải manifest từ GitHub Release data-latest, WorkManager foreground download, Wi-Fi/network constraint, HTTP Range resume, kiểm tra schema v1 + HTTPS repo path + size + SHA-256, giữ file cũ và atomic replace; MBTiles không nhúng APK. Offline style thêm road labels transportation_name từ zoom10–14 và 6 marker/nhãn đảo chính: Hoàng Sa, Phú Lâm, Linh Côn, Trường Sa, Song Tử Tây, Nam Yết. Noto Sans font/OFL đóng gói trong APK.
Build cuối: run 47013903865 SUCCESS, SHA checkout 5b30581a3bfbf64322636daef6b398d122488f15; artifact 15675133227 (31,178,807 bytes ZIP), expires 2026-12-17T01:45:21Z. APK app-debug.apk 62,463,131 bytes; SHA-256 11a0621ecffc0922dba9ab777ccc732274a05b5a284b89484e1ea4c75d0fd221. APK có assets/fonts/NotoSans-Regular.ttf + OFL-1.1.txt, không có MBTiles. Build 47013475830 SUCCESS trước khi bổ sung Range resume; run 47013903865 là build cuối.
MBTiles z0–14 đã kiểm tra từ run 46580133291: SQLite integrity OK, 482,712 tiles, 16 vector layers, transportation_name fields name/name:vi/name:latin/ref; z14 tile samples: Hà Nội 652, Bắc Giang 181, Hải Phòng 339, Đà Nẵng 246 named road features. Bounds 100.60679,6.21835,114.64079,23.50247; eastern extent still incomplete to 117°20'E.
Geometry island caveat: z14 tile center samples at the six island coordinates did not show sufficient island polygons/landcover; some contain only water. Current six GeoJSON points are markers + labels, not physical island shapes. Need add verified open-data polygon geometry before claiming full island outlines.
Release gate: manifest URL https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/manifest.json checked and returns 404; no data package release exists. Do not publish without separate owner approval. Actions workflow restored workflow_dispatch-only. No hardware test; owner should install APK and inspect Online mode, Settings, island markers, road labels, then Offline after package release.

Trạng thái: ĐÃ BÀN GIAO — phiên 33 (2026-12-03). Đã tinh gọn overlay còn ba nhãn tổng quan; Android national MBTiles APK build SUCCESS. Chờ chủ dự án kiểm tra hiển thị thực tế.
Phiên số: 33 · AI/mode: GPT-6 · Ngày: 2026-12-03
Main HEAD đầu phiên: 63b974a8ba852380a479c7e60ea6c8dc21a9bf8f.
WIP nhãn biển đảo: wip/2026-12-01-sea-island-labels @ 12d9e45a08da7ea372f58a3b83e29f35b1316d22. Workflow build đã khôi phục manual-only; không merge WIP. PR #1/#2 vẫn OPEN.

# HandoverDocument.md — Bản bàn giao

Trạng thái: ĐÃ BÀN GIAO — phiên 32 (2026-12-03). Đã hoàn tất audit geometry, sửa exporter và cập nhật review không gian cho 64 candidate name:vi. Không tự động chọn tên hay sửa style/overlay.
Phiên số: 32 · AI/mode: GPT-6 · Ngày: 2026-12-03
Main HEAD đầu phiên: fcd4889040f8223e2f7dd4f8b98cefefc6f69686.
WIP candidate-review HEAD đầu phiên: 6a768986a37c7c6c9a5ba917060d64807d3117a5. WIP HEAD cuối phiên: 276b3f8d2ac4de3df62b1b5d9b57e434c74805ad.
WIP audit workflow manual-only; latest audit run 46987616497 attempt 2 SUCCESS, artifact 15667312998. PR #1/#2 vẫn OPEN; không thay đổi các WIP khác.
Mục tiêu cụ thể: lấy object geometry và OSM metadata cho 64 IDs, xây bảng review có bằng chứng/độ tin cậy; chỉ nguồn công khai và không phát sinh chi phí.
Cập nhật tiến độ: full audit run 46996807989/job 143878314859 checkout 5ad86555fd7caa518a28ae3bcca0a655046f5d01 SUCCESS. Artifact 15671212174 (100.403 bytes; SHA-256 ZIP 8f32a07e12178df824598dafc4a2aa14f1957c64d5af7240a84bbb98e2b49d35; hết hạn 2026-12-10T00:31:59Z). Snapshot overlap PASS; candidate relation integrity PASS; source relation completeness chỉ diagnostic; workflow audit manual-only. Exporter đã sửa dedup ở WIP; test cuối run 47007181722 SUCCESS, 14/14 tests.
WIP candidate report commit dfe4507b55dcfed3f37a37914c4553d930f503ec đã thêm crosswalk QDND/AMTI và các các trường hợp cần review: Subi Island/Đá Chử Bích, Johnson Patch/Bãi Vũng Mây (identity review; tọa độ tương thích vùng Rifleman Bank), Alicia Annie Reef/Đảo Sơn Ca (mismatch mạnh), Mischief Is./Đảo Mĩ Tế Bắc, Huayang Islet/Đảo Hoa Dương, Gaven Reefs South/Đá Tiểu Nam Huân.

Rủi ro: API rate limits/khả năng truy cập OSM; OSM tags/history không tự thân là xác minh authoritative; Wikidata cần kiểm tra references chứ không chỉ ID. Không merge PBF/WIP, không chạy Planetiler/MBTiles/APK, không publish/deploy. Không cần thao tác điện thoại.

## Kết quả geometry audit phiên 32 — run 46996807989

- Run 46996807989 / job 143878314859 SUCCESS, checkout SHA 5ad86555fd7caa518a28ae3bcca0a655046f5d01. Artifact 15671212174, 100.403 bytes, ZIP SHA-256 8f32a07e12178df824598dafc4a2aa14f1957c64d5af7240a84bbb98e2b49d35, expires 2026-12-10T00:31:59Z.
- Snapshot overlap QA PASS: 51.767.453 shared IDs; version/content/metadata mismatch = 0; right_only=0; left_only=37.259.977. SEA/Vietnam/eastern extract node→way checks PASS. Candidate PBF check-refs -r PASS, missing node/way/relation members = 0. Source regional relation completeness remains DIAGNOSTIC_ONLY.
- Smart eastern extract 7.808.283 bytes, 1.207.305 nodes, 53.113 ways, 1.048 relations; candidate PBF 2.056.803 bytes, 340.395 nodes, 3.235 ways, 148 relations.
- Geometry exporter summary: expected 64 candidate objects; 63 exported; missing geometry r6375983; 114 GeoJSON features = 51 LineString + 61 MultiPolygon + 2 Point. 51 IDs had duplicate LineString/MultiPolygon representations. WIP commit 509aa7fe fixed exporter to emit one geometry/object and prefer Polygon/MultiPolygon; local analysis of the artifact yields 63 features (61 MultiPolygon + 2 Point), dropping 51 redundant outlines. This is a deterministic replay/analysis of the old artifact, not a new heavy audit run.
- Spatial checks: w159002390 bbox 114.4877221–114.4952882E, 9.8475775–9.8555135N; w159002397 bbox 114.5064329–114.516746E, 9.8631694–9.8735738N. They are separate nearby geometries, not duplicate same-location features despite same name:vi.
- Priority crosswalk geometry notes: w537200587 Subi Island bbox 114.0585911–114.1035064E, 10.9062455–10.9451488N; w914181775 Johnson Patch bbox 111.5488593–111.5748832E, 7.803666–7.8601604N, bbox center cách GPS AMTI Rifleman Bank khoảng 12.3 km nên chưa thể kết luận sai name:vi; r7160348 Alicia Annie Reef bbox 115.4262506–115.4651754E, 9.3479981–9.418579N, không trùng Sand Cay/Đảo Sơn Ca và IBRU nêu tên Việt Đá Suối Ngọc; r11887493 Mischief Is. bbox 115.4979806–115.5793549E, 9.8973596–9.9338421N; w435371531 Huayang Islet bbox 112.8255987–112.8323525E, 8.8619733–8.8685829N; w159002347 Gaven Reefs South bbox 114.2471671–114.2894014E, 10.1528206–10.1697766N. Geometry locates OSM objects but does not itself verify names.
- Candidate r6375983 Jackson Atoll has valid member references in candidate PBF but no exportable geometry from osmium export; requires inspecting relation type/member roles and source/history. No candidate names have been approved for style/overlay. No PBF merge, Planetiler, MBTiles/APK, or device test.
- Next: if continuing this data branch, export relation OPL/XML and member roles for r6375983, then review OSM history/references and authoritative names. Mismatch r7160348 remains blocked from default labels; w914181775 is NEEDS_FEATURE_IDENTITY_REVIEW, not a confirmed mismatch. No names approved for overlay. Keep WIP branch and manual-only audit workflow.

## Kết quả cuối phiên 31 — smart extract và candidate relation integrity

- Attempt 2 SUCCESS lúc 2026-12-02T23:33:44Z. Setup, checkout, Osmium 1.16.0, preflight, audit và upload logs đều SUCCESS. Attempt 1 lỗi curl connection refused trước khi tải; artifact 15663071901 chỉ log preflight, không phải kết quả dữ liệu.
- SEA/Vietnam MD5 sidecar và SHA-256 PASS; replication timestamp cùng chính xác 2026-11-27T21:21:21Z. Node→way missing=0 ở cả hai nguồn.
- Relation members diagnostic: SEA thiếu 526 nodes, 74.231 ways, 2.295 relations; Vietnam thiếu 347 nodes, 39.905 ways, 2.190 relations. Không gắn nhãn source corrupt; giữ PARTIAL_REVIEW vì regional extracts không đảm bảo mọi relation.
- Eastern extract strategy smart mặc định multipolygon: 7.808.283 bytes; 1.207.305 nodes, 53.113 ways, 1.048 relations; peak RAM 4.008 MB; chạy 1m41s. Relation diagnostic vẫn thiếu 76 nodes, 9.333 ways, 269 relations, nên smart mặc định không có nghĩa là hoàn thiện mọi relation.
- Candidate PBF sau filter island/islet/reef: 2.056.803 bytes; 340.395 nodes, 3.235 ways, 148 relations. Check-refs -r PASS, toàn bộ missing refs = 0. Đây là cổng integrity đạt cho candidate dataset đang xét.
- Inventory: 3.045 object rows; 64 candidate objects có name:vi. Tất cả vẫn cần review từng object/nguồn authoritative; chưa tự động đưa nhãn vào app.
- Overlap QA PASS: 51.767.453 shared IDs; version/content/metadata mismatches=0; right_only=0; left_only=37.259.977. Đây không phải kết quả merge.
- Test workflow 46987539665 SUCCESS: 10/10 tests; Bash/Python preflight PASS. Workflow audit vẫn manual-only ở WIP HEAD dcb27a9063fe033b0667bf0aec6f042bf0742fb2.
- Đã cập nhật docs/eastern-spratlys-coverage-audit.md trên main ở commit 55bc4af036297f80f468f733ff1971a22bf1b8fc.
- Đã mở rộng báo cáo candidate trên WIP, ghi nhận inventory mới 64 name:vi (28 cũ + 36 mới), các cờ trùng tên/geometry và yêu cầu xác minh từng nguồn; commit WIP 6a768986a37c7c6c9a5ba917060d64807d3117a5.
- Chưa merge PBF/WIP, chưa chạy Planetiler, chưa tạo MBTiles/APK, không publish/deploy. Không cần thao tác điện thoại.

## Bước tiếp theo đề xuất

1. Rà soát 64 candidate name:vi theo object ID, geometry, tags, Wikidata/history và nguồn địa danh độc lập; không tự động áp dụng.
2. Nếu pipeline cần relation ngoài multipolygon, thiết kế/benchmark extract với types=any hoặc loại relation cụ thể; cân nhắc RAM/disk trước khi chạy lại.
3. Sau khi candidate names được xác minh và relation needs rõ, thực hiện merge QA trên bản sao thử nghiệm (không sửa PBF gốc), rồi mới đánh giá Planetiler. Giữ main/app ổn định.


## Phiên 31 — mục tiêu và rủi ro
- Đọc ba tài liệu chuẩn; xác minh run, job, checkout SHA, artifact, checksums và QA JSON.
- Run 46905958866: checksum MD5/SHA-256 SEA/Vietnam PASS; check-refs -r báo node-in-way missing = 0 ở cả hai nguồn, nhưng relation members missing ở SEA (526 nodes, 74,231 ways, 2,295 relations) và Vietnam (347 nodes, 39,905 ways, 2,190 relations). Eastern extract complete_ways: node-in-way missing = 0; relation members missing (77 nodes, 13,220 ways, 269 relations). Snapshot overlap PASS: 51,767,453 shared IDs, zero version/content/metadata mismatch, right_only=0.
- Phân tích cổng QA: không được đánh dấu source corrupt chỉ vì relation incompleteness của regional extracts; vẫn phải ghi rõ counts và kiểm tra quan hệ thiết yếu cho các candidate/features cần render. Không bỏ qua relation integrity; phân tách trạng thái ways/nodes và relation members.
- Artifact chứa logs/inventory/QA JSON, không chứa PBF. Không merge, Planetiler, MBTiles/APK.
- Tiếp theo: rà soát workflow/script trên WIP, thiết kế QA metrics có thể tái lập; thêm tests cho parser trạng thái check-refs; cân nhắc smart extract cho multipolygon/boundary nếu tài liệu và benchmark hỗ trợ; chạy test workflow rồi audit lại khi an toàn. WIP workflow phải manual-only sau lượt chạy.
- Thao tác chủ dự án: chưa cần thao tác điện thoại.

## Tiến độ phiên 31 — retry audit do lỗi kết nối (2026-12-03)

- Run 46987616497 attempt 1 FAILURE trước khi download: curl (7) connection refused tới download.geofabrik.de; artifact 15663071901 (980 bytes, SHA-256 d054143f5c5ae983ff77b5d61abb3fafabdcf78db4f97e6a3ac559b45041dabe) chỉ có 3 preflight logs, không có PBF hoặc QA. Không phải lỗi dữ liệu.
- Đã rerun riêng job thất bại. Attempt 2 job 143848109319: setup/checkout/Osmium/preflight 10/10 tests PASS; audit data step IN_PROGRESS. Source commit cd34592fcf7687be33b3cdd2650a618f4d9499f9; không thay đổi code.
- Không khởi chạy thêm job song song. Tiếp tục theo dõi attempt 2; chờ artifact để kiểm tra checksum, smart extract, candidate relations, overlap. Chưa merge, Planetiler, MBTiles hoặc APK.

## Tiến độ phiên 31 — cập nhật sau preflight

- Đã tải artifact run 46905958866 và đọc toàn bộ summary/JSON. Xác nhận checksum cả hai PBF PASS; node-in-way missing=0; relation missing là diagnostic regional-extract, không tự động chứng minh dữ liệu hỏng. Overlap QA PASS.
- WIP script mới commit 2137acd8f47256da61331b508d9e11c025b95fa4; test run 46987539665 COMPLETED/SUCCESS, 10/10 unit tests PASS và shell/Python preflight PASS.
- One-shot audit run 46987616497, job 143845553189, source commit cd34592fcf7687be33b3cdd2650a618f4d9499f9. Setup, checkout, Osmium và preflight SUCCESS; bước audit dữ liệu IN_PROGRESS. Artifact chưa xuất hiện.
- Audit workflow được khôi phục manual-only ở WIP commit dcb27a9063fe033b0667bf0aec6f042bf0742fb2. WIP HEAD hiện tại dcb27a9063fe033b0667bf0aec6f042bf0742fb2. Không có push trigger thường trực.
- Memory phiên 31 đang chạy được ghi ở commit ced2ffb702d136386afadd2583db01245ce58fff; docs audit ghi kết quả run 469059 và phương pháp QA mới ở commit 0fcf0be7aa606f2923e4f7e4681b3cf7ecd62c78.
- Việc tiếp theo ngay: poll run 46987616497 tới terminal; đọc log/artifact, kiểm tra smart extract và candidate relation integrity. Nếu candidate QA PASS, cập nhật kết quả cuối; nếu FAIL, xác định object/rel types thiếu trước khi chọn cách xử lý. Chưa merge PBF/WIP, chưa Planetiler/MBTiles/APK.

## Kết quả phiên 29

- Đã đọc SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commit, 6 nhánh, 15 Actions runs và PR #1/#2. PR #1/#2 vẫn OPEN; các WIP khác giữ nguyên.
- Báo cáo candidate triage: `docs/eastern-spratlys-name-candidate-review.md` trên WIP. 28 đối tượng có name:vi gồm 2 node, 15 way, 11 relation; 22 natural=reef, 5 natural=coastline, 1 không có natural; place tags gồm 3 island, 4 islet, 1 locality. Có bất nhất cần review; không đưa các tên vào style/overlay.
- Script WIP bổ sung `osmium check-refs --check-relations` cho SEA, Vietnam và eastern extract, commit c5f4199cd6a4acf5365e0cb19fd1a37fabe42e78. Test run 46904484849 SUCCESS: Bash/Python preflight và 10/10 unit tests PASS.
- Audit run 46904591766, job 143543177892, checkout SHA e2b9feac4a596f323f9b611716a6fe0140f7a2f9. Setup, checkout, Osmium 1.16.0 và preflight PASS. Download SEA PBF thất bại do connection refused tới download.geofabrik.de sau 9 lần curl, exit 7. Không PBF nào được tải trong run; không có check-refs nào thực thi. Artifact log-only 15617241742, 958 bytes, SHA-256 e4aa90cb1e8e5630c47723b2a60a59851a339b6e18c974a637b8035d495d2bea, expires 2026-12-09 14:39 UTC.
- Workflow đã khôi phục manual-only ở commit bf787e19098b284ab1003758c619509b46280192; WIP head cuối 969cd43b38ea0c014666151cc53f9c0ee889f7f9. Không retry ngay khi upstream từ chối kết nối.
- Main docs audit commit a805f81624cd56bb23c30f5b2eff5829ba6850bc; Memory commit 093d5de0bd259b994fd3aebdad8b37433ea59643; Handover phiên 29 sẽ là commit cuối.
- Lưu ý thiết kế: theo tài liệu Osmium, complete_ways giữ ways đủ node refs nhưng không đảm bảo relation completeness; smart hoàn thiện multipolygon mặc định và cho phép chọn types=any. Chưa có kết quả check-refs thực tế.

## Việc tiếp theo (ưu tiên)

1. Chờ Geofabrik download endpoint hoạt động ổn định; không lặp tải PBF lớn khi vẫn connection refused.
2. Khi có thể tải, chạy check-refs -r riêng trên SEA snapshot đầy đủ và Vietnam snapshot; kiểm tra log/artifact.
3. Chạy check-refs -r trên extract complete_ways như chẩn đoán; nếu relation thiếu, đánh giá extract smart với loại relation cần thiết (multipolygon/boundary hoặc types=any nếu thực sự cần và runner đủ RAM/disk).
4. Chỉ khi PBF/extract qua kiểm tra integrity và overlap QA mới benchmark Planetiler/MBTiles. Không merge PBF mù quáng; không merge WIP vào main nếu chưa được yêu cầu.
5. Tiếp tục xác minh authoritative cho 28 candidate name:vi, lấy geometry/tọa độ và kiểm tra Wikidata/history trước khi cân nhắc hiển thị.

Thao tác chủ dự án: chưa cần thao tác điện thoại.

Trạng thái: HOÀN TẤT PHIÊN 28 — overlap SEA/Vietnam PASS; comparator đã gia cố, 10/10 tests PASS; chưa merge/MBTiles
Phiên số: 28 · AI/mode: GPT-6 · Ngày: 2026-12-02
Main HEAD đầu phiên 28: 7286fda183dd914e9b84478d561406a9ce09fbc3
Mục tiêu phiên 27: xây dựng QA streaming đối chiếu object ID/version/content giữa vùng Việt Nam trích từ SEA snapshot và Vietnam PBF cùng replication timestamp. Chỉ kiểm tra tương thích, không tạo PBF hợp nhất hay MBTiles.
Kết quả: run 46856212456 SUCCESS, job 143373329901, checkout WIP HEAD 1769368ae93003c3b6ce2caa19ef804d1a1e9222; preflight Bash/Python và 3 unit tests PASS; tải cả hai PBF, MD5 PASS, timestamp replication khớp; parser OPL sửa đúng Unicode và tag splitting. Artifact 15600892004, ZIP SHA-256 9fc5c91457b99374eda0fdf943c3eab35256ce8c604094ec0eee41e1a984e7da.
Kết quả inventory: 88.836 đối tượng PBF tổng (bao gồm đối tượng tham chiếu); 1.028 đối tượng mang thẻ island/islet/reef; 295 đối tượng candidate có tên; 28 đối tượng candidate có name:vi. Chưa merge PBF, chưa check-refs trên bản hợp nhất, chưa chạy Planetiler, chưa tạo MBTiles/APK. Không publish/deploy.
Main HEAD đầu phiên 23: dfdae0bd7ba790f6fc1a5016a0f95261b5015237
Mục tiêu phiên: hoàn tất inventory tên và tags trên PBF ứng viên đã trích xuất; đánh giá dữ liệu có đủ căn cứ cho merge QA hay không.
Rủi ro: hai Actions run đã được tạo trước khi workflow chuyển manual-only; run đầu chưa chứa parser name:* mới, run thứ hai cần xác minh checkout HEAD mới nhất. Chưa merge PBF, chưa tạo MBTiles/APK, không thêm ranh giới/claim.
Main HEAD đầu phiên 22: bac1f9f6fe0d5c6db01f097b53ca6d2d999e4685
Main HEAD trước commit bàn giao: 515b78672af07dd4158e200dbb19112b1dcdead3
Run audit nguồn: 46650344560, attempt 2 SUCCESS; artifact log 15500402099
Nhánh làm việc chính: main
Main HEAD đầu phiên: f44245240f5adc40bdf29b7799edb1871350641f
Nhánh thử nghiệm app: wip/2026-12-01-sea-island-labels @ 6684baa1a855f96c0b855fb1744dcab04662f65a (giữ nguyên, không merge)
Mục tiêu phiên: audit nguồn dữ liệu hợp pháp và thiết kế bước kiểm chứng coverage phía đông Trường Sa.
Rủi ro còn lại: MBTiles bounds 114.64079°E chưa bao phủ hết phạm vi phía đông Trường Sa tới 117°20'E; APK main mới build chưa cần cài lại để chứng minh khác biệt hiển thị vì app source trùng với bản WIP đã test, nhưng khuyến nghị cài để xác nhận artifact main.
Commit khởi tạo phiên 19: 8927a4e21bd18468837edfedb2f2e87f5b630fe6
Mục tiêu đã đạt: xác nhận offline trên thiết bị theo phản hồi người dùng; xác định nguyên nhân thiếu nhãn; tạo lớp nhãn riêng, có nguồn và attribution; build APK debug xanh.
Nhánh thử nghiệm app: wip/2026-12-01-sea-island-labels @ 6684baa1a855f96c0b855fb1744dcab04662f65a
Rủi ro còn lại: APK mới chưa được thử trên thiết bị; MBTiles chưa phủ hết phía đông Trường Sa đến 117°20'E. Không merge/rebase/force-push WIP trước khi người dùng xác nhận render và review diff.


## Phiên 25 — rà soát commit be0f445 và khắc phục tải Geofabrik

Trạng thái: ĐANG CHẠY — xác định lỗi HTTP 502/503 khi tải snapshot; đang tăng độ bền retry và kiểm thử script.
Ngày: 2026-12-02 · Nhánh sửa: wip/2026-12-01-eastern-spratlys-audit
Mục tiêu: kiểm tra diff commit be0f445, xác định nguyên nhân run thất bại và sửa đúng điểm lỗi, không thay đổi main/app hoặc dữ liệu sản phẩm.
Bằng chứng ban đầu: commit be0f445 chỉ thêm path trigger cho inventory script; run 46715392094 attempt 3 checkout WIP HEAD 62629dae thành công, cài Osmium thành công, SEA PBF tải đủ 3.698.183.742 bytes và MD5 PASS; download kế tiếp trả HTTP 503/502 nhiều lần, curl exit 22. Artifact logs 15562597543. Không có lỗi parser được chứng minh.

## Kết quả phiên 25 — rà soát be0f445 và sửa lỗi tải nguồn

- Commit `be0f445d4107df8f18bcfb990d0003c939a81e3e` chỉ thêm path trigger cho script inventory; lỗi workflow không phải do dòng YAML này hay parser.
- Run `46715392094` attempt 3, job `143117560493`: checkout đúng WIP HEAD `62629dae6d1a3b05f22bc1c2b10a05e961ed1259`; setup, checkout, cài Osmium, upload artifact SUCCESS. SEA PBF tải đủ và MD5 PASS; snapshot tải tiếp theo trả HTTP 503/502, curl exit 22. Artifact log `15562597543`. Đây là lỗi upstream Geofabrik/HTTP, không phải lỗi logic được chứng minh.
- Đã sửa `data-pipeline/scripts/audit-eastern-spratlys-osm-source.sh`: retry 8 lần, delay 10 giây, retry window 900 giây, connect timeout 30 giây, không retry lỗi HTTP vĩnh viễn 4xx. Commit WIP `3dc86c02c85cb4c90933733efcd9435d1fd4f732`.
- Đã thêm bước preflight `bash -n` và `python3 -m py_compile` trước khi download 3.7 GB. Commit WIP `9dd64323dffce3db3d7524404a2c205d05dfc18d`; WIP HEAD hiện tại cùng SHA này. Workflow vẫn manual-only.
- Chưa chạy lại workflow vì đã hết giới hạn 2 lần retry cho cùng lỗi hạ tầng; không tiếp tục tiêu tốn runner/tải dữ liệu khi Geofabrik đang trả 502/503. Container không phân giải được github.com nên chưa thể xác minh cú pháp local; bước preflight sẽ chạy trong Actions ở lượt dispatch kế tiếp. Audit, inventory, merge, Planetiler và MBTiles vẫn CHƯA XÁC MINH.
- Memory cập nhật commit `08ea2f964a09fda173b9d500bc339fc67688d4c2`. Main không thay đổi mã ứng dụng; không merge WIP, không publish/deploy, không cần thao tác điện thoại.
- Bước tiếp theo: khi Geofabrik hồi phục, dispatch workflow manual trên branch `wip/2026-12-01-eastern-spratlys-audit`; kiểm tra preflight xanh, tải + checksum cả hai PBF, rồi xem inventory artifact. Không retry nếu vẫn 502/503 liên tục.


## Kết quả phiên 24 — rà soát và rerun Actions lỗi

- Đã đọc SKILL.md, Memory.md, HandoverDocument.md; kiểm tra 15 commit, 6 nhánh, 20 Actions runs. PR #1/#2 vẫn OPEN.
- Main HEAD đầu phiên `0189887f53fd332b5ed2cc260da160d0ca0bebe4`; commit mở phiên `ffc02d4e082898fadabaf9e2673c7e55427d1633`.
- Làm rõ run đỏ mới nhất `46715392094` là workflow audit OSM, không phải Android APK build. Android national MBTiles build gần nhất `46648177401` và Android CI `46648124812` đều SUCCESS.
- Log job `142938820243` xác nhận checkout đúng WIP HEAD `62629dae6d1a3b05f22bc1c2b10a05e961ed1259`, cài Osmium 1.16.0 thành công; bước audit thất bại do `curl: (7) Failed to connect to download.geofabrik.de port 443` sau retry. Đây là lỗi kết nối nguồn tải, không có bằng chứng lỗi code/parser.
- Đã rerun riêng job lỗi; attempt 2 workflow `46715392094`, job `143114557837`. Lần kiểm tra cuối: `in_progress`; setup/checkout SUCCESS, cài Osmium còn chạy; audit chưa bắt đầu. Chưa kết luận xanh.
- Artifact attempt 1: `15532847395`, 959 bytes, log-only; không có PBF/inventory.
- Memory cập nhật commit `44bf6dbd04eb90a44c6f0d94414a83219fc638f7`. Không sửa app code, không publish/deploy, không cần thao tác điện thoại.
- Việc tiếp theo: theo dõi attempt 2 đến terminal; nếu SUCCESS, kiểm tra artifact inventory và commit checkout; nếu lặp lỗi mạng Geofabrik, dừng retry liên tục và đánh giá giải pháp nguồn tải khác/đợi dịch vụ ổn định. Nếu yêu cầu thực tế là build APK mới, hỏi run URL/ID vì Actions hiện có không ghi nhận Android build đỏ mới nhất.

## Kết quả phiên 23 — chuẩn bị inventory OSM

- Đã đọc SKILL.md, Memory.md, HandoverDocument.md theo thứ tự; kiểm tra 15 commit gần nhất, 6 nhánh, 10 Actions runs và PR #1/#2. PR #1/#2 vẫn OPEN. Không sửa/merge/rebase các WIP khác.
- Main HEAD đầu phiên `dfdae0bd7ba790f6fc1a5016a0f95261b5015237`; commit mở phiên `215c4bc8bb360663b7020b7cb998d208360852bb`.
- So sánh nhánh audit với main tại đầu phiên: diverged, ahead 3 / behind 11. Các WIP khác cũng diverged; giữ nguyên.
- Tạo inventory parser trên WIP audit; parser xuất TSV cho object ID/type và mọi biến thể `name:*`, tên phụ, place/natural/geological/reef/atoll và Wikidata/Wikipedia; giải mã percent-encoding OPL và thống kê tất cả tag keys.
- Workflow audit được chuyển về manual-only sau hai lần push liên tiếp cùng kích hoạt. Hai run vẫn cần theo dõi:
  - `46715370357`: `in_progress`; setup, checkout, cài Osmium thành công; audit đang chạy. Checkout diễn ra trước commit parser mở rộng mọi `name:*`, nên không dùng làm kết quả cuối.
  - `46715392094`: `pending`; cần xác minh job checkout đã lấy WIP HEAD `62629dae6d1a3b05f22bc1c2b10a05e961ed1259` trước khi chấp nhận artifact.
- WIP HEAD phiên 23: `62629dae6d1a3b05f22bc1c2b10a05e961ed1259`. Main docs commit: `bf58c4b0c9622bc1e18a4fd1441a73d520b555f3`; Memory commit: `2c0ec02fac09d93c52aaac5c0f8cb5584bf53967`.
- Chưa có kết quả inventory. Chưa merge PBF, chưa chạy `osmium check-refs -r` trên bản hợp nhất, chưa chạy Planetiler, chưa tạo MBTiles/APK. Không cần thao tác điện thoại.
- Việc tiếp theo: theo dõi cả hai run; dùng artifact của run checkout đúng HEAD `62629dae...`. Nếu run 2 không dùng đúng commit, dispatch workflow manual từ HEAD mới. Đọc TSV/summary, xác định candidate có địa danh và tags, rồi mới thực hiện merge QA.

## Kết quả tiếp tục phiên 22 — audit PBF phía đông Trường Sa

### Đối soát và workflow
- Đọc lại đầy đủ SKILL.md, Memory.md, HandoverDocument.md; kiểm tra 15 commit gần nhất, 6 nhánh, 10 Actions runs gần nhất và PR #1/#2. PR #1/#2 vẫn OPEN; không sửa, merge, rebase hoặc xóa các WIP cũ.
- Main HEAD đầu phiên `bac1f9f6fe0d5c6db01f097b53ca6d2d999e4685`; commit mở phiên cập nhật Handover `b340cdd51f51821bddb5b78f35d274615cc44023`.
- Run `46650344560` trên nhánh `wip/2026-12-01-eastern-spratlys-audit`, source commit `b374c299a39031c246fcd86f69c96392dbd90171`: attempt 1 lỗi kết nối Geofabrik; đã tự rerun failed job theo ủy quyền; attempt 2 COMPLETED/SUCCESS. Install Osmium, download, audit và upload log đều SUCCESS.
- Artifact log `15500402099`: 6.424 bytes, SHA-256 ZIP `89f3b0b64ad7d89741de5688e6ff5f023d1652e369c1d908ed0964f059cb8a17`, hết hạn 2026-12-08 14:45 UTC. Artifact chỉ chứa log, không chứa PBF.

### Kết quả snapshot
- SEA `sea-261127.osm.pbf`: 3.698.183.742 bytes; MD5 PASS; SHA-256 `e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33`; replication sequence 398; timestamp `2026-11-27T21:21:21Z`.
- Vietnam `vietnam-261127.osm.pbf`: 334.653.206 bytes; MD5 PASS; SHA-256 `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38`; replication sequence 4983; timestamp trùng chính xác `2026-11-27T21:21:21Z`.
- Extract SEA bbox xử lý `114.65,6.0,117.4,12.5`, strategy `complete_ways`: 5.993.687 bytes; 906.346 nodes, 49.226 ways, 1.048 relations. Data bbox thực tế `110.8313771,4.1036667,127,22.6193592` do hoàn thiện ways và tham chiếu.
- Candidate filter `place=island/islet`, `natural=reef`: 531.052 bytes; 87.249 nodes, 1.439 ways, 148 relations; bbox `114.5853639,5.9916827,117.5129746,11.9935921`. `known-name-hits.txt` có 0 dòng khớp danh sách grep hiện tại; không được suy diễn thành không có địa danh vì chưa inventory đầy đủ tags/name variants.
- Tài liệu main cập nhật: `docs/eastern-spratlys-coverage-audit.md`, commits `5f12194077c3e34852187fc50f766cf57f4b44e6` và `01475242e5417cb7b7499866ccfc59c9de511f0a`. Memory commit `515b78672af07dd4158e200dbb19112b1dcdead3`.

### Trạng thái và việc tiếp theo
- **Đã xác minh:** checksum MD5, SHA-256, fileinfo và replication timestamp hai snapshot; SEA PBF có dữ liệu trong bbox và filter được các ứng viên island/islet/reef.
- **Chưa xác minh:** inventory đầy đủ tên/tags; object version collisions sau merge; referential integrity của PBF hợp nhất; MBTiles coverage/render.
- Không merge PBF, không chạy Planetiler, không tạo MBTiles/APK. Bounds MBTiles hiện tại vẫn `100.60679,6.21835,114.64079,23.50247`. Không thêm polygon, đường biên biển hay claim.
- Việc tiếp theo ưu tiên: (1) cải thiện inventory tên và tags để giải thích 0 name hits; (2) nếu kết quả inventory hợp lý, chạy merge QA có kiểm soát do replication timestamp trùng; (3) chạy `osmium check-refs -r` và kiểm kê object/bounds; (4) chỉ khi QA merge đạt mới benchmark Planetiler z0–14. Không build APK/MBTiles trước cổng QA.
- Không cần thao tác điện thoại ở giai đoạn audit này.

## Bổ sung phiên 21 — ủy quyền tự chạy Actions

- Chủ dự án yêu cầu AI tự chạy Actions trong các phiên sau, không yêu cầu người dùng vào GitHub bấm thủ công cho workflow phù hợp.
- Đã ghi quy ước lâu dài trong `Memory.md`: tự chạy build/test/QA/audit/benchmark an toàn; tự theo dõi run, đọc logs/artifacts và cập nhật bàn giao. Giới hạn: không tự phát hành/deploy production, xóa dữ liệu/branch/artifact, thay secrets/permissions/settings, tạo chi phí trả phí hoặc thao tác không đảo ngược; các việc đó cần xác nhận riêng.
- Để chạy audit ngay, workflow WIP đã thêm trigger push giới hạn nhánh `wip/2026-12-01-eastern-spratlys-audit` và chỉ chạy khi workflow/script thay đổi. Commit kích hoạt: `b374c299a39031c246fcd86f69c96392dbd90171`.
- Actions run `46650344560`: `in_progress` tại lần kiểm tra cuối; checkout thành công, đang cài Osmium; bước download/extract chưa bắt đầu. Chưa được tuyên bố thành công.
- Link: https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46650344560

## Kết quả phiên 21 — audit nguồn coverage phía đông Trường Sa

### Đối soát
- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md theo thứ tự.
- Main đầu phiên `f44245240f5adc40bdf29b7799edb1871350641f`; commit mở phiên cập nhật Handover `9dc05e75a55512446c33a9999b43bb55ce6706d3`.
- Đã truy xuất 15 commit gần nhất, 5 nhánh (main + 4 WIP), so sánh 4 WIP và PR #1/#2. Cả bốn WIP đều diverged; PR #1/#2 vẫn OPEN. Không thay đổi/xóa/rebase/merge các WIP cũ.
- Branch comparison tại snapshot đầu phiên:
  - offline-glyphs ahead 20 / behind 69, merge-base `7e932f30271232c0249b6f4992c20a880e2d0e1b`
  - national-benchmark ahead 40 / behind 69, cùng merge-base `7e932f30271232c0249b6f4992c20a880e2d0e1b`
  - national-z14-benchmark ahead 21 / behind 60, merge-base `1f9d9926e7238b64179cd97f60a0adcad5c78a53`
  - sea-island-labels ahead 24 / behind 60, cùng merge-base `1f9d9926e7238b64179cd97f60a0adcad5c78a53`
- Workflow z0–14 hiện trên main vẫn checkout nhánh WIP benchmark, không coi là pipeline đã tích hợp hoàn toàn vào main. Connector không cung cấp danh sách Actions runs mới nhất trong phiên này; không tuyên bố đã kiểm tra hết Actions.

### Nguồn và license
- Geofabrik Vietnam clipping polygon kết thúc phía đông khoảng 114.6423°E, phù hợp bounds MBTiles 114.64079°E. Đây là clipping boundary của extract, không phải ranh giới pháp lý.
- Geofabrik South-East Asia PBF snapshot `sea-261127.osm.pbf` được liệt kê khoảng 3.4 GB; Vietnam snapshot cùng ngày là `vietnam-261127.osm.pbf`. Cùng ngày không tự chứng minh cùng replication timestamp.
- SEA clipping polygon kiểm tra point-in-polygon: điểm 117.333333°E, 9.4°N và bốn góc bbox thử nghiệm 114.65–117.4°E, 6–12.5°N đều nằm trong polygon.
- Geofabrik công bố dữ liệu OSM download theo ODbL 1.0; yêu cầu attribution và share-alike. Government page về tọa độ Trường Sa không có license tái sử dụng rõ trong nội dung đã kiểm tra; không lấy hình học từ đó.
- Tài liệu chi tiết: `docs/eastern-spratlys-coverage-audit.md`.

### Workflow audit đã chuẩn bị
- Tạo WIP mới `wip/2026-12-01-eastern-spratlys-audit` từ main; giữ riêng biệt.
- Script `data-pipeline/scripts/audit-eastern-spratlys-osm-source.sh`: tải SEA + Vietnam snapshots, kiểm MD5/SHA-256, ghi fileinfo, extract bbox bằng Osmium `complete_ways`, kiểm kê `place=island/islet` và `natural=reef`, lưu log tên đối tượng.
- Workflow `.github/workflows/audit-eastern-spratlys-osm-source.yml`: manual-only, permissions `contents: read`, timeout 120 phút, chỉ upload log, không upload PBF, không build/publish MBTiles.
- Commit script `82d4e604496aa2172321b0ebcd882ee91b30002f`; commit workflow `0726cad5eb9f1f6a3cd934d90b77e331b15841d7`.
- Workflow chưa được dispatch; chưa xác minh nội dung PBF, replication timestamp, object coverage hoặc khả năng merge. Không có MBTiles/APK mới.

### Main commits trong phiên
- `3a79fe45792966f4ff688417d2aa880d647fd982`: thêm tài liệu audit `docs/eastern-spratlys-coverage-audit.md`.
- `ac730b72dda8f0ae4a25d0c93a8d6cc586355fa5`: bổ sung WIP workflow/script và kết luận hiện tại vào tài liệu audit.
- `a38807b6069c4d2c24924851aa84e95fd2a81cd7`: cập nhật Memory.
- Handover phiên 21 sẽ là commit bàn giao cuối.

## Việc tiếp theo — ưu tiên
1. Chạy workflow thủ công từ nhánh `wip/2026-12-01-eastern-spratlys-audit`; kiểm tra 3.4 GB download, MD5/SHA-256, header timestamp hai snapshot, extract bounds và inventory đảo/đá/rạn. Nếu connector không có thao tác dispatch, hướng dẫn chủ dự án bấm Actions.
2. Nếu timestamp hai PBF khớp và inventory cho thấy đủ dữ liệu, thử merge có kiểm soát; nếu timestamp lệch hoặc object version conflict thì dừng và thiết kế cách tái tạo từ một nguồn snapshot duy nhất.
3. Chỉ sau khi PBF qua QA mới chạy Planetiler z0–14 và so sánh bounds/tile count/size/QA với MBTiles hiện tại.
4. Không tích hợp hoặc phát hành dữ liệu mới cho tới khi APK build và test thiết bị hoàn tất.

## Thao tác chủ dự án
- Chưa cần thao tác điện thoại.
- Để chạy audit, mở GitHub Actions → **Audit OSM source coverage east of Spratlys (manual)** → chọn branch `wip/2026-12-01-eastern-spratlys-audit` → Run workflow. Nếu không muốn tự chạy, có thể để bước này chờ; workflow chỉ tải dữ liệu công khai, không publish APK/MBTiles.


## Mục tiêu phiên 20
Người dùng đã xác nhận APK có ba nhãn Hoàng Sa, Trường Sa, Biển Đông hiển thị đầy đủ ở mọi mức zoom và vẫn chạy trong airplane mode. Phiên này rà soát chi tiết nhánh WIP wip/2026-12-01-sea-island-labels so với main, xác định commit/phần thay đổi an toàn để tích hợp hoặc tiếp tục giữ WIP; không merge toàn nhánh nếu có thay đổi ngoài phạm vi.

## Đối soát đầu phiên 20
- Đã đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md theo thứ tự.
- Main HEAD đầu phiên: fbedb0b6f7d5e757f5ab351f92ec90778f820691; 15 commit gần nhất đã truy xuất. 14 commit mới nhất trong danh sách đều là các cập nhật phiên 19; không có thay đổi app code trên main.
- Người dùng xác nhận APK artifact 15485851280 đã cài, ba nhãn hiển thị đầy đủ ở tất cả mức zoom đã thử và hoạt động khi bật airplane mode. Đây là xác nhận thiết bị thật, đạt cổng kiểm thử render/offline cho ba nhãn.
- WIP wip/2026-12-01-sea-island-labels HEAD 6684baa1a855f96c0b855fb1744dcab04662f65a; ba WIP cũ vẫn tồn tại. PR #1/#2 OPEN.
- Actions mới nhất: run Android 46640233828 SUCCESS; audit MBTiles 46640113615 SUCCESS. Không có run đang chạy.
- Việc tiếp theo: compare WIP với main và đọc nội dung từng commit/file trước khi chọn phương án tích hợp.


## Kết quả cuối phiên 20 — tích hợp chọn lọc và build main thành công

### Kiểm thử thiết bị
- Người dùng xác nhận APK WIP artifact 15485851280 (run 46640233828) cài thành công; nhãn Biển Đông, Quần đảo Hoàng Sa (Việt Nam), Quần đảo Trường Sa (Việt Nam) hiển thị đầy đủ ở tất cả mức zoom đã thử và vẫn hiển thị khi bật airplane mode. Cổng kiểm thử thiết bị cho nhãn biển đảo đạt.

### Rà soát WIP và phạm vi tích hợp
- WIP wip/2026-12-01-sea-island-labels có 24 commit ahead / 57 behind so với main cuối phiên; merge-base 1f9d9926e7238b64179cd97f60a0adcad5c78a53. Diverged, không merge/rebase/force-push.
- Đã truy xuất chuỗi 24 commit ahead. Phần nhãn biển đảo tách biệt ở các commit 9632aec805fb158c468138fd4e7deb739ab535de (style/GeoJSON), 813d0c9f631c9f2cb7bdd4fbca063005a61a383f (tài liệu nguồn/giấy phép), 6684baa1a855f96c0b855fb1744dcab04662f65a (attribution). Phần nhãn đường/địa danh và font Noto Sans có từ commit 29ec0e1a90836816fb1a766bfbc194b2913e3c49. Các commit khác gồm benchmark z14 và lịch sử tài liệu; không nhập toàn nhánh.
- Tích hợp chọn lọc vào main:
  - MainActivity commit 87a348c3de80043a2c8ff752433aef0e2c5ba968 — Noto Sans, nhãn địa danh/đường, lớp water_name name:vi, nhãn island và ba GeoJSON point labels.
  - docs/sea-island-labels.md commit 4ad62eb5d893aff895926ca23f152ade4e214161 — nguồn, điểm neo, license và bounds.
  - workflow commit 999a8aa8c1d7020fa4513fe7748c92ad17552a07 — checkout main thay vì WIP, trigger khi MainActivity đổi, kiểm tra JSON/ba nhãn/attribution.
- Không thêm polygon, đường cơ sở, đường yêu sách hoặc lớp đường biên biển. Điểm neo chỉ dùng để đặt chữ, không thể hiện ranh giới.

### CI và artifact main
- Android CI run 46648124812 COMPLETED/SUCCESS; artifact debug cơ bản 15489310528, ZIP 30.571.224 bytes, digest sha256:76ac436b70d68747f55815d8d2c32737a87672ac3a14482baf43525a5cc64c2e.
- National MBTiles test run 46648177401 COMPLETED/SUCCESS; checkout main source commit 999a8aa8c1d7020fa4513fe7748c92ad17552a07. MBTiles artifact 15455433626 download, SHA/size checks, Noto Sans hash/OFL, JSON style/three labels/attribution validation và Gradle assembleDebug đều SUCCESS.
- APK quốc gia artifact 15488716895, ZIP 363.024.410 bytes, digest sha256:896c4d465975c456e119590e71708216175e96d9204772b7db4f13f68b4d9979; evidence artifact 15489091172 (609 bytes); hết hạn 2026-12-15. Link: https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46648177401/artifacts/15488716895
- APK là debug test build, không phải bản release đã ký. Workflow lấy dữ liệu từ artifact MBTiles đã kiểm chứng; không commit MBTiles vào Git.

### Việc tiếp theo
1. Có thể cài APK main artifact 15488716895 để xác nhận gói được build từ main; app source tương ứng đã được người dùng kiểm thử trước đó trên WIP và hiện được tích hợp nguyên trạng.
2. Tách task mở rộng coverage phía đông Trường Sa: MBTiles bounds hiện 100.60679,6.21835,114.64079,23.50247, nguồn Khánh Hòa nêu tới 117°20'E. Cần xác định nguồn dữ liệu hợp pháp, coverage và pipeline bổ sung; không tự kéo dài bounds hoặc vẽ hình học suy diễn.
3. Giữ WIP z14 và các WIP khác; không merge lịch sử benchmark vào main. PR #1/#2 vẫn OPEN.
4. Tiếp tục roadmap offline: manifest/versioning, tải/resume/hash/rollback, search FTS5, LocalTileServer/SourceResolver, test missing/corrupt package và offline-only.

## Mục tiêu phiên 18
Ghi nhận kết quả chủ dự án đã tải/cài APK national z14 và xác nhận nhãn đường, phường, xã, thành phố, tỉnh đều hiển thị tiếng Việt; đối soát repository/Actions/WIP; phân biệt rõ phần đã kiểm chứng với bài test airplane mode còn cần xác nhận. Không merge WIP hoặc thay đổi mã ứng dụng khi chưa có kết quả offline.

## Đối soát đầu phiên 18
- Đã đọc SKILL.md, Memory.md, HandoverDocument.md theo thứ tự bắt buộc.
- Main HEAD trước phiên: `83278db965c1197eda9ffa01862cac17a34d3a63`; 15 commit gần nhất đã truy xuất, commit mới nhất là bàn giao phiên 17.
- Ba WIP vẫn diverged: offline-glyphs ahead 20/behind 41; national-benchmark ahead 40/behind 41; national-z14-benchmark ahead 21/behind 32. Merge-base lần lượt `7e932f30271232c0249b6f4992c20a880e2d0e1b`, `7e932f30271232c0249b6f4992c20a880e2d0e1b`, `1f9d9926e7238b64179cd97f60a0adcad5c78a53`. Không merge/rebase/force-push.
- PR #1 và #2 vẫn OPEN. Actions run Android quốc gia mới nhất trong snapshot vẫn `46619453639` SUCCESS; run kế trước `46619394446` FAILURE.
- Phản hồi mới của chủ dự án: đã tải và cài đặt APK thành công; xác nhận tên đường, phường, xã, thành phố, tỉnh đều hiển thị tiếng Việt. Đây là kiểm chứng thiết bị thật cho cài đặt và hiển thị nhãn; chưa mặc định suy ra airplane mode/offline toàn quốc đã đạt.

## Mục tiêu phiên 16 (đã hoàn tất)
Đọc ba tài liệu nền tảng; đối chiếu 15 commit mới nhất, mọi nhánh WIP, PR và bằng chứng GitHub Actions; sửa thông tin lỗi thời giữa SKILL/Memory/Handover. Không gộp/rebase/ghi đè WIP khi chưa kiểm tra tác động.

## Mục tiêu phiên 17
Đóng các bước xác minh dữ liệu z0–14 và build APK: đọc log benchmark gốc, lấy danh sách Actions runs thực tế, kiểm tra log tải/hash/size/Gradle, xác định chính xác nguồn code APK; đồng bộ Memory/Handover. Không merge WIP và không tự tuyên bố kiểm thử Android thật.

## Đối soát repository — 2026-12-01

### 1. Tài liệu nền tảng
- Đã đọc đầy đủ SKILL.md, Memory.md và HandoverDocument.md trên main.
- SKILL.md vẫn là quy chuẩn vận hành và kiến trúc đã chốt; không thấy lý do thay đổi. Memory/Handover trước phiên 16 có nhiều trạng thái mâu thuẫn/lỗi thời: vẫn ghi phiên 14/15 đang chạy, nói chưa có z12–14, chưa theo dõi xong run 46580133291 và chưa có artifact MBTiles z14.
- Phiên này không sửa SKILL.md; đồng bộ Memory/Handover với bằng chứng repo mới.

### 2. 15 commit gần nhất trên main (mới nhất trước phiên 16)
1. `a68b9cd9ac5baf5f77711d6df67496b572f75ac9` — Fix workflow comment and retrigger Vietnamese label APK build.
2. `457ab17f36b76405b8d67c5ffc95dda4cc4fc9c0` — Build APK with restored verified Vietnamese labels and hidden boundary lines.
3. `c02deccf02c1d1826a865929e17ead083f3e4296` — Trigger APK rebuild after offline style JSON fix.
4. `a9660a32c25c4a069ec02efa511d7744002df63b` — Rebuild APK after reverting blank-map style regression.
5. `e96c9677861b740fc73f6480cd48f5f28e8359f7` — Trigger APK build with administrative labels restored.
6. `f2648193ba43202a6cb99b7efcc89f750eb3c624` — Rebuild APK with Vietnamese labels restored.
7. `a9ba157ea71626e2ada3ae86b706ec7f6d77d014` — Rebuild APK without disputed maritime boundary overlays.
8. `a1be8b9a529bf7ea6b03d069f846ef8b4b424728` — Hide disputed maritime boundary overlays in offline map.
9. `19384b0843b3c54414179ab5cd73f86c993775ae` — Build Android APK with validated national z14 MBTiles.
10. `49590ce7f70591a91fcad555d0146d3b7c0cdcea` — Update national z14 benchmark handover.
11. `56d2f86d7cf9887e90aec1fb8bd6180c7a79408c` — Record national z14 benchmark results.
12. `28a9a12d30533eee2b17d32669fcf4c211c8cb0b` — Trigger national z14 artifact rebuild after threshold fix.
13. `aee9c243bf27358b937baea7dcc28472b6a1a7ff` — Document autonomous GitHub Actions retry procedure.
14. `28662b9bd5e0ef0e31f028bbd606f08e71f5890c` — Document autonomous GitHub Actions retry procedure.
15. `6c4ec17db220cb42aebae2c3a878dba355884c4f` — [AI:GPT-6] docs: cập nhật Handover phiên 15 benchmark z14.

Commit mới nhất chỉ sửa comment trong workflow `.github/workflows/android-national-mbtiles-test.yml` để comment cuối file hợp lệ; commit diff đã kiểm tra trực tiếp.

### 3. Nhánh WIP và PR
So sánh từng nhánh tại snapshot main `9ce0b22dc9b05d5485857d08fbfb36c8b22b72f4` (sau 3 commit tài liệu đầu tiên của phiên 16; các commit tài liệu đối soát tiếp theo không sửa mã/WIP):
- `wip/2026-11-30-offline-glyphs`: diverged, ahead 20 / behind 29; merge-base `7e932f30271232c0249b6f4992c20a880e2d0e1b`. Khác biệt gồm workflow MBTiles khu vực, MainActivity, font/style và docs.
- `wip/2026-12-01-national-benchmark`: diverged, ahead 40 / behind 29; cùng merge-base `7e932f30271232c0249b6f4992c20a880e2d0e1b`. Khác biệt gồm workflow/script benchmark quốc gia, QA MVT và docs.
- `wip/2026-12-01-national-z14-benchmark`: diverged, ahead 21 / behind 20; merge-base `1f9d9926e7238b64179cd97f60a0adcad5c78a53`. Khác biệt gồm workflow/script z14, QA MVT, MainActivity/style và docs.
- PR #1 (Noto Sans/offline labels) và PR #2 (national benchmark z0–11) vẫn OPEN theo truy vấn PR mở; không merge. Hai PR không đại diện cho nhánh z14 mới.
- Không merge, rebase, force-push hoặc xóa WIP trong phiên đối soát.

### 4. GitHub Actions — trạng thái kiểm chứng
- Run `46580133291` (push, main commit `28a9a12d...`): COMPLETED/SUCCESS; job benchmark và upload MBTiles/evidence SUCCESS, diagnostics-only SKIPPED. Artifact `15455433626`, ZIP 385.685.685 bytes, digest `sha256:331def527d5e0711f9a0e65c348ed56f5fbe8a04a0421e265837cbecf3009de2`.
- Log gốc run `46580133291` xác nhận Planetiler exit 0, elapsed 273 giây; MBTiles 385.613.824 bytes; SHA-256 `46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506`; SQLite integrity `ok`; 482.712 tiles, zoom 0–14, 16 vector layers; bounds `100.60679,6.21835,114.64079,23.50247`; attribution OpenMapTiles + OpenStreetMap; 5 city samples z10–14 đều 0 decode errors.
- Artifact ZIP `15455433626` đã tải bằng connector nhưng không thể mở trong container (runtime ClientError; Files materialize giới hạn 100 MiB). Đối chứng downstream: run Android `46619453639` tải đúng artifact, kiểm tra ZIP digest, MBTiles SHA-256 và size chính xác đều PASS.
- Run `46574069298`: attempt 2 SUCCESS; upload MBTiles SKIPPED theo ngưỡng cũ; artifact `15453945951` chỉ là diagnostics 19.438 bytes, không dùng thay gói dữ liệu.
- Đã truy xuất Actions collection thực tế (33 runs). Run Android national mới nhất trong snapshot là `46619453639` (workflow run #9, push head main `a68b9cd9...`), COMPLETED/SUCCESS. Job `142545045663`: download artifact SUCCESS; verify MBTiles SHA/size SUCCESS; kiểm tra Noto Sans pin SUCCESS (git blob hash khớp, SHA-256 `371924e7480d3d01807fdc1bd30442d0a6651e6b5ea546482f5883d613cf0419`); Gradle `:app:assembleDebug` BUILD SUCCESSFUL; upload APK và evidence SUCCESS.
- APK artifact `15471672755`, tên `navi-map-national-z14-vietnamese-label-test-apk`, ZIP 363.023.269 bytes, digest `sha256:f91fac5920dcb860be7c79d78cc820e8bddf5e4afa97570e18053cded66a5ac5`, hết hạn 2026-12-15. [Tải APK từ GitHub Actions](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46619453639/artifacts/15471672755). Evidence artifact `15471393191` (609 bytes).
- Lưu ý nguồn build: workflow head là main commit `a68b9cd9...` nhưng job checkout `wip/2026-12-01-national-z14-benchmark` tại commit `29ec0e1a90836816fb1a766bfbc194b2913e3c49`. Đây là APK kiểm thử từ WIP, không phải build thuần main. Run ngay trước `46619394446` ghi FAILURE nhưng API trả danh sách jobs rỗng; sau đó run #9 thành công.
- Run list còn cho thấy `46613653184` và `46612327966` SUCCESS, `46611134089` CANCELLED do concurrency. Không dùng commit “Build APK” thay cho bằng chứng CI.

### 5. Dữ liệu quốc gia và nhãn
- Run tạo artifact `46580133291`: Planetiler chạy 273 giây (run trước `46574069298` chạy 221 giây); MBTiles 385.613.824 bytes, 482.712 tiles, SQLite integrity OK, 16 vector layers; SHA-256 `46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506`. QA mẫu z10–14 tại 5 đô thị có road/name features, 0 decode errors. Đây là kiểm tra dữ liệu MVT, không phải nghiệm thu render/offline toàn quốc.
- APK test build đã được tạo và upload; workflow đã chứng minh MBTiles đúng SHA/size và Gradle build thành công. APK được build từ WIP commit `29ec0e1a...`, chưa phải main. Không có bằng chứng cài đặt hoặc thử airplane mode trên thiết bị.
- Các commit 7–8 loại/ẩn các lớp đường biên biển đang tranh chấp khỏi offline map. Không suy diễn đây là xác minh ranh giới pháp lý hoặc chứng minh đầy đủ Hoàng Sa, Trường Sa, Biển Đông.
- Các commit 2–6, 9 và 1 tiếp tục sửa style/khôi phục nhãn địa danh, nhãn đường và build APK. Cần xác minh workflow artifact và kiểm thử trên điện thoại; không coi commit là bằng chứng hiển thị.
- Xác nhận thiết bị trước đó: bản đồ toàn Việt Nam và tên địa danh tiếng Việt hiển thị trên Android, trạng thái Internet lúc quan sát chưa rõ. Xác nhận offline airplane-mode chỉ áp dụng APK MBTiles vùng thử nghiệm ngày 2026-11-30. Chưa có bằng chứng thiết bị offline quốc gia/z14.

## Giai đoạn và cổng
- GĐ0: ĐẠT — APK debug cài được, bản đồ online hiển thị trên Android thật.
- GĐ1: benchmark quốc gia z0–14 thành công và có artifact upload từ run 46580133291; places.db, terrain, license audit và kiểm tra đảo/biển vẫn chưa hoàn tất.
- GĐ2: ĐẠT MỘT PHẦN — offline MBTiles vùng thử nghiệm đã xác nhận trên Android thật; offline toàn quốc/z14 chưa nghiệm thu.
- GĐ3–GĐ6: chưa nghiệm thu.

## Việc tiếp theo (ưu tiên)
1. Chủ dự án đã tải và cài APK artifact `15471672755`; đã xác nhận nhãn đường, phường, xã, thành phố, tỉnh hiển thị tiếng Việt.
2. Thử nghiệm airplane mode: bật chế độ máy bay, force-stop/reopen app, mở bản đồ, pan/zoom qua z10–14; kiểm tra nhãn tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng, TP.HCM và xác nhận không có request mạng. Báo kết quả ngắn gọn; nếu đã thử thì nêu rõ kết quả.
3. Vì APK được build từ WIP commit `29ec0e1a...`, đối chiếu diff của WIP với main trước khi quyết định cherry-pick/tích hợp; không merge toàn nhánh tự động.
4. Tiếp tục kiểm tra attribution/license và dữ liệu Hoàng Sa, Trường Sa, Biển Đông; hiện attribution metadata chỉ xác nhận OpenMapTiles + OpenStreetMap.
5. Hoàn thiện manifest/hash/rollback, places.db và terrain sau license audit; không commit MBTiles/PBF vào Git.
6. Chỉ sau test thiết bị mới kết luận GĐ2 offline quốc gia/z14 đạt.

## Hoàn tất phiên 18
- [x] Đọc ba tài liệu nền tảng; đối soát 15 commit gần nhất, 3 WIP, PR #1/#2 và Actions mới nhất.
- [x] Ghi nhận phản hồi thiết bị: APK national z14 cài đặt thành công; nhãn đường, phường, xã, thành phố, tỉnh đều hiển thị tiếng Việt.
- [x] Cập nhật Memory và Handover; không sửa mã ứng dụng, không merge/rebase WIP.
- [ ] Chờ xác nhận airplane mode, force-stop/reopen và pan/zoom z10–14 để nghiệm thu offline quốc gia.

## Hoàn tất phiên 17
- [x] Đọc SKILL.md, Memory.md, HandoverDocument.md và tuân thủ giao thức phiên.
- [x] Lấy log gốc benchmark run `46580133291`: SQLite integrity OK, MBTiles SHA-256/size, 16 layers, 482.712 tiles, 5 đô thị z10–14 không decode error.
- [x] Xác minh Actions run collection; run Android national mới nhất `46619453639` SUCCESS.
- [x] Xác minh downstream job đã kiểm tra ZIP digest, MBTiles SHA-256, size, pinned font và Gradle assembleDebug; APK artifact `15471672755` đã upload.
- [x] Ghi rõ APK được build từ WIP commit `29ec0e1a...`, không phải main; không merge WIP.
- [x] Đồng bộ Memory và Handover; không sửa mã ứng dụng.
- [ ] Chủ dự án cài APK và xác nhận offline trên Android thật — cổng GĐ2 vẫn mở.

## Quyết định đang giữ
- Giữ Kotlin/Compose + MapLibre Native, MBTiles tự dựng; 3D WebView local theo SKILL.
- Không commit MBTiles/PBF, keystore, token hoặc secrets.
- Không coi benchmark MVT, CI xanh hoặc commit “Build APK” là nghiệm thu thiết bị.
- Không tự động merge/rebase/force-push ba nhánh WIP diverged.
- Ưu tiên xác minh artifact z14 và APK quốc gia trước khi mở rộng tính năng.

## Thao tác chủ dự án
**Cần chủ dự án thao tác:** APK artifact `15471672755` đã được tải/cài thành công; nhãn tiếng Việt đã xác nhận. Chỉ còn bài test airplane mode theo mục Việc tiếp theo để nghiệm thu offline quốc gia. Không gửi mật khẩu/token.

## Nhật ký
- Phiên 18: chủ dự án xác nhận APK national z14 cài thành công và nhãn đường/đơn vị hành chính hiển thị tiếng Việt; airplane mode còn chờ xác nhận. Đối soát 15 commit, WIP, PR và Actions; chỉ cập nhật tài liệu.
- Phiên 17: xác minh log benchmark z14, Actions run 46619453639, SHA/size MBTiles và build APK artifact; bàn giao kiểm thử airplane mode trên Android thật.
- Phiên 16: đối soát 15 commit, 3 WIP, PR #1/#2, Actions run 46580133291 và cập nhật trạng thái tài liệu.
- Phiên 15: benchmark z0–14, sửa ngưỡng upload MBTiles và tạo lượt rebuild artifact.
- Phiên 14: đối soát main/WIP/Actions và cập nhật tài liệu.
- Phiên 13: benchmark toàn quốc z0–11; 8.386 tiles, ~29,6 MiB.
- Phiên 8–9: tích hợp MBTiles vùng thử nghiệm và xác nhận airplane mode trên Android thật.


## Cập nhật phiên 19 — xác nhận offline và audit nhãn biển đảo

- Người dùng xác nhận đã cài APK quốc gia, tất cả nhãn đường/phường/xã/thành phố/tỉnh hiển thị tiếng Việt; bật chế độ máy bay mà bản đồ vẫn hoạt động. GĐ2 offline được xác nhận thực tế ở mức này.
- Tạo audit script data-pipeline/scripts/audit-sea-island-labels.py và workflow .github/workflows/audit-sea-island-labels.yml. Run 46639756421 SUCCESS, tải đúng artifact MBTiles cũ, kiểm SHA-256 và đọc trực tiếp vector tiles.
- MBTiles có layer water_name và place, nhưng tại mẫu z8–10 không có nhãn “Biển Đông”, “Quần đảo Hoàng Sa”, “Quần đảo Trường Sa”; Hoàng Sa chỉ thấy S. Triton Straits trong water_name; vùng Trường Sa có các place village như An Bang, Song Tử Tây, Đá Tây A. Kiểm tra đúng anchor Biển Đông 13.5N, 110.0004E cũng không thấy tên Biển Đông trong water_name.
- Bounds MBTiles: 100.60679,6.21835,114.64079,23.50247. Phạm vi được nguồn Khánh Hòa nêu cho Trường Sa kéo đến 117°20'E, vì vậy gói dữ liệu hiện tại chưa phủ hết phía đông; điểm neo nhãn nằm trong bounds nhưng không thể coi đây là coverage đầy đủ.
- Tạo nhánh mới wip/2026-12-01-sea-island-labels từ commit 29ec0e1a90836816fb1a766bfbc194b2913e3c49; không sửa/merge ba WIP cũ. Commit thêm style/GeoJSON overlay: 9632aec805fb158c468138fd4e7deb739ab535de; tài liệu nguồn và phạm vi: 813d0c9f631c9f2cb7bdd4fbca063005a61a383f; ghi attribution trong UI: 6684baa1a855f96c0b855fb1744dcab04662f65a.
- Overlay chỉ thêm ba nhãn điểm tiếng Việt, không thêm polygon/đường biên: Biển Đông, Quần đảo Hoàng Sa (Việt Nam), Quần đảo Trường Sa (Việt Nam). water_name chỉ bật name:vi; place bổ sung class=island. Ghi rõ điểm neo là điểm đặt chữ, không phải ranh giới; nguồn và giấy phép/giới hạn đã ghi trong docs/sea-island-labels.md.
- Workflow Android run 46639817159 đang chạy; bước tải MBTiles, xác thực SHA-256, đóng gói Noto Sans và kiểm tra JSON style/ba nhãn đều SUCCESS; Gradle build chưa hoàn tất. Run tiếp theo cần chứa commit attribution 6684baa1.
- Nhánh WIP mới đang diverged so với main (ahead 23 / behind 45 tại snapshot main e2e6b43235916150aca99c461dce41ad770d241a); không merge/rebase. PR #1/#2 vẫn OPEN.
- Việc còn lại: đợi APK CI xanh, xác nhận SHA/Artifact; cập nhật workflow để log chính xác commit WIP được build nếu cần; người dùng cài APK mới và thử ba nhãn ở chế độ máy bay. Sau đó mới quyết định tích hợp; audit coverage Trường Sa phía đông là task riêng.


## Kết quả cuối phiên 19 — chờ kiểm thử APK trên thiết bị

- Người dùng xác nhận APK quốc gia trước đó đã cài được, nhãn đường/phường/xã/thành phố/tỉnh là tiếng Việt và bản đồ vẫn chạy khi bật airplane mode. GĐ2 offline đã có xác nhận thực tế trên thiết bị ở mức này.
- Audit MBTiles run 46640113615 SUCCESS. Có water_name và place, nhưng không có nhãn Biển Đông/Hoàng Sa/Trường Sa tại các điểm kiểm tra z8–10. Có một số nhãn địa danh đảo nhỏ; không có nhãn tên quần đảo.
- Bounds MBTiles 100.60679,6.21835,114.64079,23.50247; nguồn Khánh Hòa công bố phạm vi Trường Sa tới 117°20'E. Phần phía đông chưa nằm đầy đủ trong MBTiles.
- Đã tạo WIP riêng wip/2026-12-01-sea-island-labels, không sửa/merge ba WIP cũ. Source commit 6684baa1a855f96c0b855fb1744dcab04662f65a; thay đổi chính: custom GeoJSON point labels cho “Biển Đông”, “Quần đảo Hoàng Sa (Việt Nam)”, “Quần đảo Trường Sa (Việt Nam)”; water_name chỉ lấy name:vi; place class=island; attribution bổ sung; không có polygon/đường biên.
- Tài liệu nguồn và cách tính điểm neo ở docs/sea-island-labels.md. Điểm neo chỉ là vị trí đặt chữ, không phải ranh giới. Nguồn chính phủ không nêu license tái sử dụng rõ; không sao chép hình/bản đồ, chỉ dùng thông tin tọa độ dạng sự kiện và ghi nguồn. OSM Wiki CC BY-SA 2.0; OSM base data ODbL.
- Android run 46640233828 COMPLETED/SUCCESS; checkout source WIP chính xác 6684baa1a855f96c0b855fb1744dcab04662f65a; JSON style, ba nhãn và attribution validate SUCCESS; Gradle assembleDebug SUCCESS. APK artifact 15485851280, 363.024.400 bytes ZIP, SHA-256 f20ef115270d967dbeb4ccad30acaf32f26db545116bd49c1ba8172582b6da62, hết hạn 2026-12-15. Evidence artifact 15484701577 (609 bytes). Link: https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46640233828/artifacts/15485851280
- Run 46639817159 cũng build xanh nhưng artifact 15486080894 được tạo trước commit attribution, không dùng làm bản gửi thử cuối.
- WIP mới so với main snapshot 41e68dd1db716352cd77ad87c85a3e0f68f418b1: diverged ahead 24 / behind 49; merge-base 1f9d9926e7238b64179cd97f60a0adcad5c78a53. PR #1/#2 vẫn OPEN. Không merge/rebase.
- Main chỉ thay đổi tài liệu, audit script/workflow và test workflow; không có app code tích hợp. Memory phiên 19 commit 41e68dd1db716352cd77ad87c85a3e0f68f418b1; SKILL.md không đổi.
- Bước kế tiếp: người dùng cài APK artifact 15485851280, kiểm tra ba nhãn ở zoom 5–14 và bật airplane mode. Nếu nhãn không xuất hiện hoặc style lỗi, lấy log/ảnh màn hình và sửa tiếp trên WIP. Sau test mới review commit-by-commit để cân nhắc tích hợp. Audit coverage phần phía đông Trường Sa là task độc lập.


## Phiên 26 — sửa parser OPL và chạy lại kiểm kê nguồn (đang chạy)

- Kết quả attempt 5 của run cũ 46715392094 SUCCESS; job 143312964862. SEA/Vietnam snapshot 261127 tải thành công, MD5 PASS; artifact 15589731809 (22.194 bytes, SHA-256 14991b19dc780cee6f2cc89fdadf15b32a0a909307287dd1e65e5f7e40f98f65). Tuy nhiên đọc artifact phát hiện parser cũ dùng URL unquote trong khi OPL dùng %HEX% cho từng Unicode code point và tags nhiều cặp phân tách bằng dấu phẩy. Vì vậy giá trị tên bị giải mã sai và nhiều tag bị gộp vào value. Không dùng inventory artifact cũ làm bằng chứng nội dung.
- Đã viết lại data-pipeline/scripts/inventory-osm-candidate-names.py để parse trường T duy nhất, split tag bằng comma/equals trước khi decode %HEX%, xuất UTF-8 và TSV đúng; tách số tổng đối tượng PBF khỏi số đối tượng thực sự mang tag candidate. Thêm 3 unit tests trong data-pipeline/tests/test_inventory_osm_candidate_names.py.
- GitHub Actions test-only run 46856061386 SUCCESS tại commit f141fc83d87ea821368effa9ec1170d1e0830e89: Bash syntax, Python compile và 3 unit tests PASS. Run 46856112489 cũng SUCCESS cho commit comment docs 1737d2142d48f27412d2ebfb26e2fdc4941800c0.
- Cập nhật audit shell để tự chạy bash -n, py_compile và unittest trước khi tải dữ liệu; tăng retry Geofabrik vẫn giữ nguyên. Nhánh WIP đã được kích hoạt one-shot audit rồi khôi phục workflow về workflow_dispatch manual-only.
- Audit mới run 46856212456 (event push do trigger one-shot), head 1769368ae93003c3b6ce2caa19ef804d1a1e9222; job 143373329901 đã qua setup, checkout, cài Osmium và bước preflight, hiện đang tải/kiểm kê nguồn. Chưa có kết quả terminal/artifact mới.
- Main đã có lightweight test workflow .github/workflows/test-osm-inventory.yml; không có thay đổi app code. WIP audit workflow đã trả về manual-only ở commit ea92ae51b5a1277b147d1064f73a322c22a1a698. Không merge/rebase/force-push WIP; không tạo MBTiles/APK, không publish/deploy.
- Bước tiếp theo: theo dõi run 46856212456 tới terminal; kiểm tra artifact mới và xác nhận TSV có Unicode/field tags tách đúng. Sau đó cập nhật docs/eastern-spratlys-coverage-audit.md, Memory và Handover; chưa merge PBF cho đến khi QA object/version/reference được phê duyệt.



## Phiên 26 — kết quả cuối cùng (2026-12-02)

- Parser OPL đã sửa: tách các cặp tag trong trường T theo dấu phẩy và dấu bằng trước khi giải mã %HEX% thành Unicode code point; TSV dùng tab/newline thật. 3 unit tests PASS.
- Audit run 46856212456 SUCCESS; job 143373329901; WIP source HEAD 1769368ae93003c3b6ce2caa19ef804d1a1e9222. Artifact 15600892004, 26.375 bytes, SHA-256 9fc5c91457b99374eda0fdf943c3eab35256ce8c604094ec0eee41e1a984e7da, expires 2026-12-09. Link: https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46856212456/artifacts/15600892004
- TSV SHA-256: 4cf4a5aa3757a978d0d05b6ad52165a3058b3f2517e6df7cc54b924a298f4fcb. SEA PBF SHA-256 e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33 (3,698,183,742 bytes), Vietnam PBF SHA-256 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38 (334,653,206 bytes); cả hai MD5 sidecar PASS và replication timestamp cùng 2026-11-27T21:21:21Z.
- Candidate PBF: 88.836 objects tổng (bao gồm references); 1.028 đối tượng có tags candidate = 53 place=island, 211 place=islet, 764 natural=reef; 295 trong 1.028 có tên; 28 candidate có name:vi. Không diễn giải name tags thành xác nhận pháp lý/chủ quyền.
- Nhánh WIP audit giữ manual-only; test workflow nhẹ ở main. Không merge/rebase/force-push WIP, không merge PBF, không check-refs merged dataset, không Planetiler/MBTiles/APK. Next: rà soát 295 candidate đã đặt tên theo loại/ID/nguồn; xác minh duplicate object IDs và version/reference consistency giữa SEA/Vietnam snapshots; chỉ sau QA mới lập kế hoạch merge.


## Phiên 27 — mở cổng QA đối chiếu hai snapshot (đang chạy)

- Phiên 26 đã chốt: parser OPL sửa và audit run 46856212456 SUCCESS; artifact 15600892004. Số liệu: 1.028 candidate features (53 island, 211 islet, 764 reef), 295 có tên, 28 có name:vi; cả SEA/Vietnam MD5 PASS và replication timestamp trùng 2026-11-27T21:21:21Z.
- Mục tiêu phiên này: trích một vùng bao phủ Vietnam PBF từ SEA PBF bằng osmium extract `complete_ways`, rồi streaming merge-join hai OPL stream theo object type/ID; đếm ID chung, version mismatch và khác biệt payload (tags/geometry/refs). Không thực hiện `osmium merge`, không ghi PBF hợp nhất.
- Rủi ro: SEA PBF khoảng 3.7 GB và extract/OPL có thể tiêu tốn runner/time. Giữ concurrency 1, giới hạn timeout; nếu mismatch xuất hiện thì dừng merge, xuất mẫu ID để điều tra. Cùng replication timestamp là điều kiện tốt nhưng không tự chứng minh content compatibility.
- Workflow audit hiện manual-only; dùng rerun của run đã kích hoạt trước đó nếu phù hợp để tránh để lại push trigger tự động. Không sửa main app code, không tạo MBTiles/APK, không publish/deploy.


### Tiến độ phiên 27 — comparator và lượt audit

- Thêm data-pipeline/scripts/compare-osm-snapshot-overlap.py: streaming merge-join hai OPL stream theo type/ID, kiểm tra sortedness, so sánh version, metadata, tags, coordinates và member refs; không lưu OPL khổng lồ và không tạo PBF hợp nhất.
- Thêm 6 unit tests: exact content match dù user/uid khác; version mismatch; tag/content mismatch; ID chỉ có ở một phía; stream không sorted; parse ID/version. Test workflow WIP run 46877459952 SUCCESS, job 143447302529; 3 parser tests + 6 comparator tests PASS.
- Sửa một lỗi test importlib/dataclass và sửa workflow test WIP để thực thi cả hai bộ test; các lần test đỏ trước là do module dynamic chưa đăng ký sys.modules và workflow cũ chỉ chạy bộ parser; đã được khắc phục và xác minh ở run xanh mới nhất.
- WIP branch HEAD hiện tại: 6e8b224d71b7be4b466e9bbbab4288080215b075. Audit shell đã thêm bước trích SEA bbox 100.60,6.20,114.65,23.51 bằng complete_ways rồi so sánh với Vietnam PBF. Kết quả JSON ghi snapshot-overlap-qa.json; nếu có version/content mismatch, workflow sẽ báo REVIEW_REQUIRED và không qua QA.
- Đã rerun job audit cũ 143373329901; run 46856212456 attempt 2 đang QUEUED, job mới 143447503325. Job checkout sẽ phải xác minh WIP HEAD trước khi tin kết quả. Workflow audit vẫn manual-only; không merge PBF/MBTiles/APK.


## Kết quả phiên 28 — overlap SEA/Vietnam snapshot và gia cố QA (2026-12-02)

- Main HEAD đầu phiên: 7286fda183dd914e9b84478d561406a9ce09fbc3. Tài liệu audit được cập nhật trên main bằng commit 6fb3800a9f5203bb996fb34c714d869a43205431. Không thay đổi mã app/MBTiles.
- Audit run 46856212456 attempt 2 COMPLETED/SUCCESS, job 143447503325. Checkout log xác nhận WIP HEAD 6e8b224d71b7be4b466e9bbbab4288080215b075; event head SHA của run 1769368ae... khác do checkout ref là tên branch WIP. Artifact 15608019801, 28.156 bytes, SHA-256 ZIP 4e110e3388b20593d2452f32ce419e9cacb1d96aca133eb304778c912f536fe0; logs + JSON + inventory, không có PBF.
- Hai PBF snapshot 261127 MD5 PASS, SHA-256: SEA e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33; Vietnam 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38. Replication timestamp hai nguồn trùng chính xác 2026-11-27T21:21:21Z.
- Streaming comparator: 51.767.453 shared IDs; same version/content/metadata = 51.767.453; version mismatch 0; content mismatch 0; metadata mismatch 0; right_only 0; left_only 37.259.977; qa_status PASS. Toàn bộ Vietnam objects có trong vùng trích SEA; extra SEA objects phản ánh phạm vi dữ liệu rộng hơn. Đây là overlap QA, không phải merge.
- Inventory candidate: 1.028 features (53 island, 211 islet, 764 reef); 295 có tên; 28 có name:vi. OSM names cần review, không phải căn cứ pháp lý/chủ quyền.
- Phát hiện và sửa cổng QA chưa chặn metadata mismatch; hiện PASS đòi version_mismatch=0, content_mismatch=0, metadata_mismatch=0, right_only=0; exact_data_match yêu cầu cả metadata khớp. WIP commits cf9a5549e729e74228449ebeb138d449db4c938e, bdcf6a0e3e49d972618ff314475056cbc88a9988, a391ecd199aaf625de9774fffcecc9e8ab8a3dec, 5abc26e63f382a06e63a2c266828e78c77b896d5. WIP HEAD cuối: 5abc26e63f382a06e63a2c266828e78c77b896d5.
- Test run 46903501892 SUCCESS trên WIP HEAD cuối: 3 parser + 7 comparator = 10/10 PASS. Audit workflow vẫn manual-only.
- Chưa osmium merge, chưa check-refs -r trên dữ liệu hợp nhất, chưa Planetiler/MBTiles/APK. Không merge WIP vào main, không publish/deploy. Không thêm polygon/đường biên/claim.
- Next: review candidate name inventory, kiểm tra referential integrity input/extract và chọn cách dùng SEA snapshot duy nhất hoặc extract phù hợp trước khi build MBTiles. Không ghép nguyên SEA 3.7 GB với Vietnam PBF một cách mù quáng.

## Kết quả phiên 33 — tập trung Hoàng Sa và Trường Sa

- Chủ dự án yêu cầu ưu tiên hai quần đảo Hoàng Sa/Trường Sa và Biển Đông; không cần hiển thị đầy đủ đảo nhỏ, đá, bãi. Đã chuyển hướng khỏi kiểm kê 64 candidate và không tiếp tục công việc đó nếu không ảnh hưởng trực tiếp tới hai nhãn chính.
- WIP `wip/2026-12-01-sea-island-labels`: sửa `MainActivity.kt` commit bca25609fbd461a0b7b125ede2cf080fae0aa2f6. Overlay còn đúng ba điểm `Biển Đông`, `Quần đảo Hoàng Sa`, `Quần đảo Trường Sa`; bỏ hậu tố dài “(Việt Nam)”, tăng cỡ chữ hai quần đảo; xóa layer tổng quát `island-labels` để tránh rối nhãn đảo nhỏ. Giữ `water_name` chỉ render `name:vi`.
- `docs/sea-island-labels.md` cập nhật ở commit 9763f7713c8de807ed7a0053f725c13763cd6b53: chỉ ba nhãn tổng quan; điểm neo chỉ là locator, không phải ranh giới; không đặt mục tiêu hiển thị đủ các đảo nhỏ.
- Workflow `.github/workflows/android-national-mbtiles-test.yml` sửa checkout theo `${{ github.ref }}` (trước đó hardcode nhánh offline-glyphs) và thêm bước parse JSON style để assert đúng ba nhãn, không có layer island-labels. One-shot push trigger ở commit f32bb0a3e978d63b678d5354d931975440d8f194 đã được khôi phục manual-only ở commit 12d9e45a08da7ea372f58a3b83e29f35b1316d22. WIP HEAD cuối phiên là 12d9e45a08da7ea372f58a3b83e29f35b1316d22.
- Android build run 47008012479 / job 143918219483 COMPLETED/SUCCESS, checkout commit f32bb0a3e978d63b678d5354d931975440d8f194. Download MBTiles artifact, SHA-256 verification, font hash checks, focused-label validation và Gradle `:app:assembleDebug` đều SUCCESS. Log xác nhận `BUILD SUCCESSFUL in 23s`.
- APK artifact 15671518983: `navi-map-national-mbtiles-vietnamese-label-test-apk`, 60,012,469 bytes ZIP, SHA-256 `0982a001ab140e0a19488822fe5d861f89fec7f6b1a714dbdf9545ca19653740`, expires 2026-12-17T01:02:18Z. Evidence artifact 15672328073: 1,447 bytes ZIP, SHA-256 `0f806604962a614c4710a06c28494c519525735ba1d0a4cb6f104165738dcb19`.
- APK chứa MBTiles national z0–11: 31,051,776 bytes, SQLite integrity OK, 8,386 tiles; bounds 100.60679,6.21835,114.64079,23.50247. Điểm neo Trường Sa 114.4167E vẫn nằm trong bounds, nhưng vùng phía đông tới 117°20'E chưa được phủ đầy đủ. Hai nhãn overlay độc lập với tile data; khi pan tới phía đông ngoài bounds có thể thiếu nền/địa vật. Không mở rộng dữ liệu đảo nhỏ trong phiên này.
- Đã tải artifact và kiểm tra ZIP; APK bên trong 91,297,414 bytes, SHA-256 `b3b45abfa788ecd5c5cbe69608c1ca89a774842dc7f3a3bddd870707f0ece9ff`. Không có thiết bị Android trong CI nên chưa xác minh trực quan; cần chủ dự án cài APK và xem ba nhãn ở zoom 5–14, sau đó bật airplane mode.
- Không thay đổi main app, không merge WIP, không publish/deploy. Bước tiếp theo: kiểm tra trực quan ba nhãn trên Android thật; nếu đạt, review riêng diff WIP trước khi quyết định tích hợp. Không cần tiếp tục audit các đảo nhỏ.

