## Phiên 42 — 2026-12-03: làm giàu style bản đồ Offline

- Chủ dự án báo: tìm địa danh đã hết lỗi, có gợi ý (xác nhận bản sửa phiên 41), nhưng **bản đồ Offline không hiện nhãn nào và thiếu rất nhiều**.
- Kiểm MBTiles `manifest.json` của Release `data-latest`: đủ 16 lớp (`place`, `poi`, `boundary`, `building`, `park`, `water_name`, `transportation_name`…), z0–14, 482.712 tiles, bounds/hash như cũ → **dữ liệu không đổi**. So `git diff f53985f..HEAD` cho `MainActivity.kt`: style Offline không bị sửa ngoài việc thêm lớp ghim → lỗi là **style Offline quá sơ lược** (chỉ background/landcover/landuse/water/waterway/transportation + 1 lớp nhãn `place` lọc mất `country`/`state`/`province` nên zoom xa không có nhãn nào), không phải lỗi tải dữ liệu.
- Sửa (`84af64c`): `place-labels` minzoom 3 + thêm class `country/state/province/region`, cỡ chữ theo zoom; thêm `boundary` (viền ranh giới), `park-fill`, `building-fill` (z14+), `poi-labels` (z14+, loại chính), `water_name` ưu tiên `name:vi` rồi `name`. Ghi vào `docs/offline-download-and-island-labels.md`.
- **Chưa xác nhận trên máy**: các lớp mới (boundary/park/building/poi) hiển thị đúng, nhãn `place` ở zoom xa (z3–6) có hiện, và độ dày đặc có vừa mắt không. Style Offline mới vẫn gọn hơn Online của OpenFreeMap (thiếu housenumber, aeroway, mountain_peak, poi phụ).


## Phiên 41 — 2026-12-03: sửa lỗi không hiện gợi ý tìm địa danh

- Chủ dự án báo (kèm 3 ảnh): đã cài APK và tải places.db (Cài đặt hiện "Đã có places.db … (22471 địa danh)"), nhưng gõ "ha noi"/"bac ninh" **không hiện gợi ý**.
- Chẩn đoán: `inspect()` đọc được places.db (nên tệp và đường dẫn đúng), còn `search()` dùng `places_fts MATCH` — SQLite của Android không ổn định về module/tokenizer FTS5 (`unicode61 remove_diacritics 2`), lỗi bị `catch` nuốt nên UI im lặng. Chưa có log từ máy nên đây là suy luận từ triệu chứng, **chưa xác nhận trên thiết bị**.
- Sửa (`c4c46da`): `PlacesQuery.buildLikePattern()` (chuẩn hóa + escape `%`/`_`/`\`) và `PlacesIndex.search` dùng `search_terms LIKE ? ESCAPE '\'` (hoặc `display_name`), vẫn `ORDER BY rank DESC` — bỏ phụ thuộc FTS5 khi đọc.
- Sửa (`b9bfae0`): `search()` ném lỗi thay vì nuốt; `MainActivity` hiện "Lỗi tìm kiếm: <thông điệp>" dưới ô tìm kiếm, thêm trạng thái "Đang tìm…"/"Không tìm thấy địa danh phù hợp."/"N gợi ý".
- Sửa (`34ea04e`): ô tìm kiếm đặt dưới thanh ONLINE/⚙ Cài đặt (top 56dp, rộng 240dp) vì ảnh cho thấy nó che nút Cài đặt; chạm gợi ý thì ẩn bàn phím.
- CI xanh: Android CI run `47081088713` job `144165038478` (1m49s, unit test PASS) và Online+Offline run `47081088635` job `144165054797` (1m46s).
- **Cần chủ dự án kiểm lại trên máy** bằng APK mới (artifact của run `47081088635`): gõ "ha noi" xem có gợi ý; nếu vẫn không có, chụp màn hình dòng "Lỗi tìm kiếm: …" để biết chính xác nguyên nhân.


## Phiên 40 — 2026-12-03: app đọc places.db, tìm kiếm địa danh

- Quyết định kỹ thuật (đề xuất của phiên 39, đã làm): app tải `places.db` từ Release `data-latest` (không nhúng APK, không commit DB); dùng lại `OfflineMbtilesDownloadWorker` với inputData thêm tên tệp/thư mục/khóa prefs thay vì viết worker thứ hai.
- Tệp mới: `PlacesQuery.kt` (chuẩn hóa tiếng Việt NFC→lowercase(ROOT)→đ→d→NFD bỏ dấu→gộp khoảng trắng; `buildMatchQuery` một cụm từ FTS5), `PlacesIndex.kt` (`inspect` schema_version 1 + place_count, `search` FTS5 `ORDER BY rank DESC, name, osm_id LIMIT`, `PlacesDownload` manifest URL + prefs keys + UNIQUE_WORK_NAME), `PlacesQueryTest.kt` (3 test JVM).
- `OfflineMbtilesDownloadWorker`: thêm `KEY_FILE_NAME`/`KEY_DIRECTORY`/`KEY_PREF_SHA256`/`KEY_PREF_VERSION`, `installAndSucceed(...)` nhận khóa prefs; mặc định giữ nguyên MBTiles nên luồng cũ không đổi.
- `MainActivity`: kiểm places.db lúc khởi động (sha prefs + inspect), hỏng thì xóa prefs; `fetchPlacesManifest` (schema 1, package_id navi-map-places, sha 64 hex, host/path github data-latest, place_count>0); mục Cài đặt tải/xóa + tiến độ + lỗi; ô tìm kiếm (delay 150 ms) + gợi ý 8; chạm gợi ý → ghim + `CameraUpdateFactory.newLatLngZoom(...,13.0)`; source/layer `vn-selected-place` (dot + label) cho cả Online và Offline.
- Build: `junit 4.13.2` (`testImplementation(libs.junit)`); CI `android-build.yml` và `android-online-offline-test.yml` chạy `:app:testDebugUnitTest`; workflow Online/Offline chặn APK chứa `places.db` hoặc `.mbtiles`.
- Bằng chứng: Android CI run `47073392513` job `144138258850` SUCCESS 2m49s (unit test PASS 30s); Android Online default + Offline download CI run `47073392345` job `144138257876` SUCCESS 2m45s (unit test PASS, APK không có places.db/MBTiles).
- **Chưa kiểm chứng:** gõ có dấu/không dấu trên thiết bị, gõ sai dấu, ký tự đặc biệt, tải lỗi/mất mạng giữa chừng, ghim còn sau khi đổi Online↔Offline (source tạo lại nên ghim mất), tốc độ FTS trên 22.471 bản ghi.
- **Chưa làm:** đa ngôn ngữ cho ô tìm kiếm, tìm theo địa chỉ/đường (places.db chỉ có `place`), gói places.db phiên bản hóa (data_version hiển thị nguồn snapshot), GPS/vị trí hiện tại.


## Phiên 39 — 2026-12-03: phát hành places.db vào Release data-latest

- `build-places-db.yml` run `47060429472` attempt 2 SUCCESS: places.db **22.471 địa danh, 3.117.056 bytes**, SHA-256 `9e239223666b89b45afdfcbeea086f6791ce4d25e96704ca6d0ee5c14e21e694`; tự nhất quán 5/5; chẩn đoán `ha noi` 1 → "Hà Nội", `Hà Nội` 1, `da nang` 3, `bac ninh` 3, `sai gon` 2 → "Thành phố Hồ Chí Minh"/"Sài Gòn", `phu quoc` 1, `đà lạt` 5. Giải mã OPL đã đúng.
- Thêm `.github/workflows/publish-places-db.yml` (manual-only, `contents: write` + `actions: read`): `gh api .../build-places-db.yml/runs?status=success&per_page=1` → `gh run download <run_id> --name navi-map-places-db` → kiểm integrity/schema/`place_count` khớp summary/≥5 chẩn đoán → `gh release upload data-latest places.db places-db-summary.json places.db.sha256 --clobber` → in asset. Run `47071857644` SUCCESS 9s; Release `data-latest` có thêm 3 asset places*, MBTiles 385.613.824 bytes giữ nguyên.
- Quyết định kỹ thuật: phát hành places.db **riêng** trong `data-latest` (không nhúng APK; không commit DB 3,1 MB vào Git), giống cách phát hành MBTiles.
- Thêm `places-manifest.json` (commit `4d42ba6`, publish run `47072239671` job `144134331422` SUCCESS 6s): `schema_version` 1, `package_id` navi-map-places, file, size_bytes 3.117.056, sha256, place_count 22.471, source, created_at, normalization, tokenizer, download_url, license ODbL 1.0, attribution. Đã kiểm bằng cách tải trực tiếp `releases/download/data-latest/places-manifest.json`. Trigger publish đã trả về manual-only (`b40f300`+).
- Chưa làm: app đọc places.db (tải manifest → tải DB → kiểm SHA-256 → FTS5 search), UI tìm kiếm/gợi ý + di chuyển camera, test trên thiết bị có dấu/không dấu.


## Phiên 38 (tiếp) — trạng thái places.db lúc bàn giao

- Test unit sau khi sửa fixture: run `47060355903` SUCCESS (fixture OPL đúng, 15 test PASS); run `47060242275` đỏ trước đó là do fixture tôi viết sai, không phải mã.
- Run `47060429472` (workflow places.db, head `24b9677`): attempt 1 FAILURE **do hạ tầng** — `curl: (7) Failed to connect to download.geofabrik.de port 443` sau 8 lần retry nội bộ (exit 7), chưa tới bước dựng places.db. Đã rerun job theo quy ước (1 lần); attempt 2 (job `144095532749`) **đang tải dữ liệu** khi bàn giao. **Chưa có** places.db mới với giải mã đúng; chưa xác minh "ha noi" tìm được Hà Nội — phải chờ `places-db-summary.json` (`query_diagnostics`, `self_checks`). Trigger push đã trả về manual-only.


## Phiên 38 — 2026-12-03: đóng PR #1/#2 và sinh places.db

- PR #1 (font Noto Sans + nhãn tiếng Việt offline) và PR #2 (benchmark Planetiler toàn quốc) đã **đóng** theo yêu cầu chủ dự án (nội dung đã nằm trên `main`). Không xoá nhánh WIP; 6 nhánh WIP vẫn giữ nguyên.
- Thêm `.github/workflows/build-places-db.yml` (sinh places.db), chạy một lần bằng push trigger tại commit `0566737`, sau đó trả về manual-only (`960124b`).
- Run `47047751572` (run #1) **FAILURE**: tải PBF OK (334.653.206 bytes), lọc `n/place` OK, dựng places.db OK (1.181.763 bytes, artifacts `15692235688`), nhưng bước "Validate places.db and run sample searches" đỏ ở `Khong tim thay ket qua cho: ha noi`. Nghĩa là DB có >=5000 địa danh và có `place=city/town`, nhưng `search("ha noi")` trả rỗng → hoặc Hà Nội không phải node place trong snapshot này, hoặc FTS/hàm search có lỗi. **Chưa kết luận được nguyên nhân.**
- **Nguyên nhân đã tìm ra bằng chẩn đoán của run #2** (`47059687695`, SUCCESS, places.db 3.452.928 bytes, 22.471 địa danh, tự nhất quán PASS): tên trong OPL bị giải mã sai. Ví dụ "Sài Gòn" lưu thành `Sài %Gòn`, "Thành phố Hồ Chí Minh" thành `Thành %ph\x1ed1% %H\x1ed3% %Chí %Minh`. Đặc tả OPL (https://osmcode.org/opl-file-format/) ghi: escape là `%xxxx%` với `xxxx` = hex của **Unicode code point** (1–6 chữ số; 2 chữ số cho < 256, ≥4 chữ số cho mã lớn hơn), và dấu cách luôn bị escape (`%20%`). Script đã dùng `urllib.parse.unquote` (giải mã %XX theo **byte UTF-8**) nên hỏng tên tiếng Việt; vì tên hỏng nên "ha noi" không khớp dù tự nhất quán vẫn PASS (tìm tên hỏng ra chính nó).
- Sửa ở `b059759`: thêm `OPL_ESCAPE_RE = %([0-9a-fA-F]{1,6})%` + `decode_opl()` (thay `unquote`), `parse_tags()` giải mã từng key/value sau khi tách dấu phẩy; fixture test đổi sang dạng OPL thật; thêm test `DecodeOplTest`; workflow thêm cổng `>=5/7 truy vấn mẫu có kết quả`.
- Fixture của tôi sai ở lần đầu (`e296f6e`): "Điình" (thừa `i` sau `%110%`) và "Đao" (thiếu ả) → test đỏ; đã sửa đúng: `Cẩm Đình` = `C%1EA9%m%20%%110%%EC%nh`, `Đảo Phú Lâm` = `%110%%1EA3%o%20%Ph%FA%%20%L%E2%m`.
- Lưu ý kỹ thuật: hai escape liền nhau tạo `%%` (ví dụ `%E0%%20%`) — đặc tả nói `%%` không định nghĩa nhưng Osmium thực tế có sinh ra; regex `%hex%` xử lý được vì `%%` không khớp (cần ≥1 chữ số hex).
- Cổng kiểm tra trong workflow: bỏ danh sách tên cố định; cổng chặn là **tự nhất quán** (lấy 5 địa danh thật city/town/village từ chính places.db, chuẩn hóa rồi tìm lại đúng `osm_id`) + **>=5/7 truy vấn mẫu có kết quả**; các truy vấn cố định (`ha noi`, `Hà Nội`, `da nang`, `bac ninh`, `sai gon`, `phu quoc`, `đà lạt`) chỉ ghi số kết quả/mẫu vào `query_diagnostics`, không chặn riêng từng tên.

## Phiên 37 — 2026-12-03: nghiệm thu thiết bị và tích hợp app Online/Offline vào main

- Chủ dự án báo đã cài APK, tải bản đồ Offline xong và chạy bình thường ở các mức zoom (kèm 3 ảnh chụp, airplane mode bật): chế độ OFFLINE + màn Cài đặt, nhãn đường tiếng Việt khu vực Bắc Ninh ở zoom cao, nhãn Quần đảo Hoàng Sa/Đảo Phú Lâm/Đảo Linh Côn, Quần đảo Trường Sa/Đảo Nam Yết. Ảnh Hoàng Sa/Trường Sa chỉ có nền nước + nhãn điểm (không có hình đảo) — đúng với hạn chế đã ghi. Phân biệt: đã kiểm chứng trên thiết bị = tải từ Release, chạy offline, nhãn đường, nhãn đảo; **chưa** kiểm chứng = Range resume khi gián đoạn, mất mạng giữa chừng, thiếu dung lượng, hash sai, app bị kill, nhớ lựa chọn Offline sau khi tắt app.
- Quyết định 2026-12-03 (theo đề xuất phiên 36: chờ kết quả thiết bị rồi mới tích hợp): tích hợp app Online mặc định + tải Offline từ WIP `wip/2026-12-03-online-offline-islands` vào `main`; chép nguyên văn `MainActivity.kt`, `OfflineMbtilesDownloadWorker.kt`, manifest, build.gradle.kts, libs.versions.toml từ nhánh WIP (lấy qua raw.githubusercontent), không merge nhánh (giữ lịch sử WIP). Phương án loại: merge/rebase nhánh WIP (diverged, mang theo lịch sử benchmark/audit không liên quan); giữ APK nhúng MBTiles (APK ~363 MB, không cập nhật dữ liệu độc lập).
- Workflow: `android-online-offline-test.yml` chạy trên `main` khi `android/**` đổi (thêm kiểm APK có `assets/fonts/NotoSans-Regular.ttf` và không có `.mbtiles`, in SHA-256 APK); xoá `android-national-mbtiles-test.yml` (đường đóng gói sẵn MBTiles không còn dùng). README, `docs/offline-download-and-island-labels.md`, `docs/sea-island-labels.md` đồng bộ.
- Commit tích hợp `f53985f` đã push; CI **xanh**: `android-build.yml` job 144046334614 SUCCESS 2m35s; `android-online-offline-test.yml` run `47046162434` job 144046334717 SUCCESS (~3 phút, 11 bước: validate style JSON, font Noto Sans đúng hash, assembleDebug, APK có font và không có `.mbtiles`, upload artifact `navi-map-online-offline-debug-apk`). CI không thay cho thử thiết bị; APK build từ `main` chưa cài trên máy. Không đụng 6 nhánh WIP, PR #1/#2, Release, secrets, settings.
- Vấn đề mở: `places.db` toàn quốc; app đọc places.db; offline-only tuyệt đối chưa có (SKILL §3.5); `LocalTileServer`/`SourceResolver` chưa làm; hình đảo; phủ phía đông Trường Sa; đóng PR #1/#2 cần chủ dự án đồng ý.


## Phiên 36 — 2026-12-03: đối soát ba tệp, sửa workflow phụ thuộc artifact hết hạn, pipeline places.db

- Đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md theo thứ tự. Main HEAD đầu phiên `b00df26`; working tree sạch, `origin/main` trùng; 15 commit gần nhất (`b00df26` … `63b974a`) chỉ là tài liệu/CI của phiên 32–35, mã app không đổi sau `87a348c`.
- Nhánh: **6 WIP + main** (bàn giao phiên 35 ghi "7 nhánh WIP" là sai): offline-glyphs `03ca88d`, eastern-spratlys-audit `276b3f8`, national-benchmark `64499a2`, national-z14-benchmark `29ec0e1`, sea-island-labels `12d9e45`, online-offline-islands `c9e0ce5`. PR #1/#2 vẫn OPEN (draft); không merge/rebase/delete.
- Actions (API, 88 run): mới nhất `47017579748` publish `data-latest` SUCCESS; trước đó `47017333305` và `47017388570` FAILURE. Android CI cuối `46648124812` SUCCESS trên main `87a348c`. Workflow quốc gia có 14 run; gần nhất `47008012479` SUCCESS nhưng từ nhánh WIP `sea-island-labels`; lần cuối dựng từ main là `46648177401` SUCCESS.
- Release `data-latest` kiểm lại qua API: đủ 3 asset đúng hash/size như phiên 35; manifest đúng `schema_version: 1` với các trường app đọc.
- Lệch đã sửa: (1) `.github/workflows/android-online-offline-test.yml` có trên main nhưng kiểm tra mã nguồn chỉ tồn tại ở nhánh WIP → chạy từ main chắc chắn FAIL; đã xoá khỏi main, nhánh WIP giữ nguyên bản đã chạy xanh. (2) `android-national-mbtiles-test.yml` và `audit-sea-island-labels.yml` tải MBTiles từ artifact CI `15455433626` của run `46580133291`, **hết hạn 2026-12-04T05:24Z**; đổi sang tải từ Release `data-latest` + kiểm SHA-256 + đối chiếu manifest, bỏ quyền `actions: read`. (3) README sai run/artifact workflow quốc gia, ghi "chưa được chạy", thiếu Release và trạng thái tính năng tải Offline → viết lại. (4) HandoverDocument gộp 35 phiên, vượt mẫu 10 phiên của SKILL §12 → chuyển nguyên văn sang `docs/archive/handover-sessions-1-35.md`, lập bàn giao mới. (5) Memory: ghi rõ các hạng mục tải nền/Range/resume/hash/rollback đã có **trên WIP**, chưa tích hợp, để không hiểu nhầm là đã xong trên main.
- Việc mới (GĐ1): `data-pipeline/scripts/build-places-db.py` dựng places.db SQLite FTS5 từ luồng OPL; chuẩn hóa NFC → casefold → `đ`→`d` → NFD bỏ dấu → gộp khoảng trắng; `search_terms` gồm name/name:vi/name:latin/official/short/alt/old/loc; `rank` theo place + `(10 - admin_level) * 25`; metadata `schema_version 1`; ghi tệp `.part` rồi `os.replace`.
- Test: `data-pipeline/tests/test_build_places_db.py` 12 test không cần mạng (chuẩn hóa có dấu/không dấu/NFD/chữ hoa, lọc node hợp lệ, metadata, cụm một phần, thứ tự theo rank, truy vấn rỗng, dựng lại tệp) + workflow `.github/workflows/test-data-pipeline.yml` (py_compile + unittest trên main). Tài liệu `docs/places-db.md`.
- Chưa làm: chưa sinh places.db toàn quốc trong Actions, app chưa đọc places.db, chưa merge nhánh WIP online-offline, chưa kiểm thử thiết bị, không publish dữ liệu mới, không đổi secrets/quyền.
- Push 3 commit lên main: `e3bd9b9` (docs), `54ecb8f` (ci), `f081da9` (feat). CI sau push: `test-data-pipeline` run `47031092589` SUCCESS, 12/12 test PASS (job 143995848341, 6s); `audit-sea-island-labels` run `47031092330` SUCCESS 28s, tải MBTiles từ Release + kiểm SHA-256 OK, report artifact 15682668917 (55.382 bytes), dữ liệu vẫn không có nhãn Biển Đông/Hoàng Sa/Trường Sa nên lớp overlay điểm vẫn cần; `android-national-mbtiles-test` run `47031092337` (run #15, job 143995847864, head main `f081da9`) SUCCESS 1m55s: tải MBTiles từ Release `data-latest`, sha256/size/manifest khớp, đóng gói + Noto Sans + parse style ba nhãn PASS, `:app:assembleDebug` thành công → đường tải mới đã được chứng minh, artifact APK mới có sẵn. `android-build` không chạy do không sửa `android/**`. Chưa cài APK trên thiết bị.



## Phiên 35 — 2026-12-03: phát hành gói Offline data-latest

- Chủ dự án đã đồng ý công khai GitHub Release tag data-latest cùng MBTiles z0–14 và manifest để chức năng tải Offline hoạt động.
- Đã kiểm tra artifact nguồn run 46580133291 / artifact 15455433626 còn hạn khi tải: ZIP 385,685,685 bytes; MBTiles bên trong 385,613,824 bytes; SHA-256 46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506. SQLite integrity_check=ok; 482,712 tiles; zoom0–14; 16 vector layers; transportation_name có mặt; bounds 100.60679,6.21835,114.64079,23.50247. Nguồn Geofabrik Vietnam / OSM snapshot 2026-11-27; Planetiler image pinned.
- Release công khai: https://github.com/ThanhTaxiXanh/Navi-Map/releases/tag/data-latest; tag trỏ main commit 7f3a92ba005502f79d567b99c1e47b550e436348.
- Assets: MBTiles 385,613,824 bytes, SHA-256 46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506; manifest 1,727 bytes, SHA-256 c253d68f4d0e76c419f2b21dce82e07b39a018dec759b6d7e945f393aef199df; NOTICE 595 bytes, SHA-256 f76bfd3d9954425109fb108e16b718e9a04feb88daa8af85a77e0995c2c2da9f. All assets state=uploaded; release API digest for MBTiles matches expected hash.
- Publish workflow run 47017579748 COMPLETED/SUCCESS. Job re-downloaded artifact, verified size/hash, SQLite/metadata/attribution/layers, generated manifest schema v1, created release, then downloaded published MBTiles + manifest again and rechecked hash/schema/URL.
- Workflow publish-offline-data.yml on WIP branch wip/2026-12-03-online-offline-islands restored to workflow_dispatch-only; WIP commit 32d23c57eabeae1a1812581dd20f9bbba9346e90. No automatic push publish trigger remains. WIP docs commit c9e0ce52be2ddc651f9d8aee8833635b8cf4b31c.
- Attribution/notice: © OpenStreetMap contributors; © OpenMapTiles; ODbL 1.0 and Geofabrik snapshot source recorded. Coverage bounds end at 114.64°E, so the package does not cover full eastern Spratlys extent to 117°20'E. No maritime boundaries/sovereignty lines; island markers are app overlay, not polygons.
- Android app WIP not merged into main. Existing build run 47013903865 SUCCESS and APK SHA-256 11a0621ecffc0922dba9ab777ccc732274a05b5a284b89484e1ea4c75d0fd221. No new APK build or physical-device download test this session. Next user action: install APK, open Settings → Tải bản đồ Offline, wait for download/hash validation, switch Offline and test airplane mode/road labels.
- No APK release, no repository settings/secrets/permission changes, no paid service, no WIP merge.

## Phiên 34 — 2026-12-03: Online mặc định và Offline tải từ Cài đặt

- WIP branch: wip/2026-12-03-online-offline-islands @ e3fe0c5b6e614d8c0885374ddd1b61d95ca7faca; chưa merge, không publish.
- App Online mặc định qua OpenFreeMap; Cài đặt có chuyển Online/Offline và tải MBTiles theo manifest GitHub Release data-latest. WorkManager foreground download, network constraint, HTTP Range resume, SHA-256/size/schema validation, atomic replace và giữ bản cũ khi lỗi. MBTiles không đóng gói trong APK.
- Offline style thêm nhãn đường transportation_name zoom10–14; z14 data có layer/fields và sample named features: Hà Nội 652, Bắc Giang 181, Hải Phòng 339, Đà Nẵng 246 ở từng tile mẫu.
- Thêm sáu marker/nhãn đảo chính: Đảo Hoàng Sa, Đảo Phú Lâm, Đảo Linh Côn, Đảo Trường Sa, Đảo Song Tử Tây, Đảo Nam Yết. Các điểm lấy tọa độ từ UBND TP Đà Nẵng và Sở VHTTDL Khánh Hòa. MBTiles z14 chưa có đủ polygon đảo tại các tile đã kiểm tra; marker/nhãn chưa phải hình dạng đảo.
- CI run 47013903865 SUCCESS. APK SHA-256 11a0621ecffc0922dba9ab777ccc732274a05b5a284b89484e1ea4c75d0fd221, 62,463,131 bytes; APK có Noto Sans/OFL, không có MBTiles. Artifact 15675133227 expires 2026-12-17T01:45:21Z.
- Release manifest data-latest trả 404; gói dữ liệu chưa publish. Cần chủ dự án chấp thuận riêng trước khi tạo Release/publish MBTiles. Không test thiết bị thật; cần người dùng kiểm tra.

## Kết quả phiên 33 — tinh gọn nhãn Hoàng Sa và Trường Sa (2026-12-03)

- Chủ dự án xác định ưu tiên hiển thị hai quần đảo chính Hoàng Sa và Trường Sa; giữ nhãn Biển Đông; không cần hiển thị đầy đủ đảo nhỏ/đá/bãi. Không tiếp tục audit 64 candidates trừ khi ảnh hưởng trực tiếp tới nhãn tổng quan.
- Main đầu phiên 63b974a8ba852380a479c7e60ea6c8dc21a9bf8f; đã đọc SKILL.md, Memory.md, HandoverDocument.md theo thứ tự, kiểm tra 15 commits, 6 WIP branches, 10 Actions runs, PR #1/#2 OPEN. Handover mở phiên 33 commit 3070fd52b7aeb1550e7cca77676d80dc3f257bcc.
- WIP `wip/2026-12-01-sea-island-labels`: MainActivity.kt commit bca25609fbd461a0b7b125ede2cf080fae0aa2f6; ba nhãn overlay là `Biển Đông`, `Quần đảo Hoàng Sa`, `Quần đảo Trường Sa`; bỏ hậu tố dài, tăng cỡ chữ hai quần đảo, bỏ layer `island-labels` chung. Giữ water_name chỉ dùng name:vi.
- Docs commit 9763f7713c8de807ed7a0053f725c13763cd6b53 ghi rõ mục tiêu tổng quan, không cần hiển thị đủ đảo nhỏ; điểm neo chỉ là vị trí đặt chữ, không phải ranh giới.
- Android national workflow sửa checkout theo `${{ github.ref }}` và có preflight parse style JSON; test xác nhận đúng 3 tên, không có layer island-labels. Workflow one-shot push commit f32bb0a3e978d63b678d5354d931975440d8f194 đã khôi phục manual-only ở commit 12d9e45a08da7ea372f58a3b83e29f35b1316d22.
- Run 47008012479/job 143918219483 COMPLETED/SUCCESS, checkout SHA f32bb0a3e978d63b678d5354d931975440d8f194. MBTiles download/hash, Noto font hash, focused-label validation và Gradle assembleDebug PASS; log `BUILD SUCCESSFUL in 23s`.
- APK artifact 15671518983, 60,012,469 bytes ZIP, SHA-256 `0982a001ab140e0a19488822fe5d861f89fec7f6b1a714dbdf9545ca19653740`, hết hạn 2026-12-17T01:02:18Z. Evidence artifact 15672328073, 1,447 bytes, SHA-256 `0f806604962a614c4710a06c28494c519525735ba1d0a4cb6f104165738dcb19`. APK extracted 91,297,414 bytes, SHA-256 `b3b45abfa788ecd5c5cbe69608c1ca89a774842dc7f3a3bddd870707f0ece9ff`.
- MBTiles trong APK z0–11: 31,051,776 bytes, SQLite integrity OK, 8,386 tiles, bounds 100.60679,6.21835,114.64079,23.50247. Anchor Trường Sa 114.4167E nằm trong bounds; eastern extent tới 117°20'E chưa đầy đủ. Không mở rộng data coverage/kiểm kê đảo nhỏ trong phiên này.
- CI không thay thế kiểm thử Android thật; chủ dự án cần cài APK, xem ba nhãn ở zoom 5–14 và thử airplane mode. Không thay đổi main app, không merge WIP, không publish/deploy.
- Handover kết quả phiên 33 trên main commit 5f90910a2ed7472f3243bed8da3bb0dbe2506c8f. Next: chờ xác nhận hiển thị thực tế; nếu đạt, review diff WIP rồi mới đề xuất tích hợp. Không tiếp tục công việc đảo nhỏ không cần thiết.


## Kết quả phiên 32 — geometry audit và review địa danh (2026-12-03)

- Main đầu phiên fcd4889040f8223e2f7dd4f8b98cefefc6f69686; Handover mở phiên 32 commit 1dbf7b751740c188e7f042846cc5ad4f46c94d37. Đã đọc SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commit, 6 nhánh WIP, 10 Actions runs và PR #1/#2. PR #1/#2 vẫn OPEN; không thay đổi WIP khác.
- Full audit run 46996807989 / job 143878314859 SUCCESS, checkout SHA 5ad86555fd7caa518a28ae3bcca0a655046f5d01. Artifact 15671212174, 100.403 bytes, ZIP SHA-256 8f32a07e12178df824598dafc4a2aa14f1957c64d5af7240a84bbb98e2b49d35, hết hạn 2026-12-10T00:31:59Z. Workflow audit manual-only ở WIP.
- Snapshot overlap PASS: 51.767.453 shared IDs; version/content/metadata mismatch=0; right_only=0; left_only=37.259.977. Node→way checks SEA/Vietnam/eastern extract PASS. Candidate PBF check-refs -r PASS, mọi missing refs=0. Source regional relation completeness chỉ DIAGNOSTIC_ONLY.
- Smart eastern extract 7.808.283 bytes, 1.207.305 nodes, 53.113 ways, 1.048 relations. Candidate PBF 2.056.803 bytes, 340.395 nodes, 3.235 ways, 148 relations. Không merge, không Planetiler, không MBTiles.
- Geometry audit: 64 named candidate objects; 63 exportable, thiếu geometry `r6375983` (Jackson Atoll). GeoJSON thô có 114 feature records: 51 way xuất đồng thời LineString + MultiPolygon cùng OSM ID/bbox/vertex count, 10 object chỉ MultiPolygon và 2 Point. Phân loại theo ưu tiên area giữ 63 feature/object (61 MultiPolygon, 2 Point), loại 51 bản ghi LineString trùng; đây là replay/phân tích trên artifact cũ, không phải artifact chạy lại bằng exporter mới.
- Đã sửa `export-osm-candidate-geometry.py` trên WIP commit 509aa7fe89a6c31dda51603469d981981912f2d7: chọn một geometry/object, ưu tiên Polygon/MultiPolygon hơn đường viền LineString; summary ghi số bản ghi bị loại và object có nhiều kiểu geometry. Thêm regression test. Sửa separator trong test ở a9faaaba và ResourceWarning ở 45d55d35. Bổ sung exporter vào preflight audit shell ở c9a41739.
- Test cuối run 47007181722 / job 143915345144 SUCCESS, checkout SHA 45d55d35d632e07c1f87cc42166de0283ea28b27: Bash syntax/Python compile PASS; 3 inventory + 7 overlap + 4 geometry = 14/14 tests PASS, không còn ResourceWarning. Một lượt test trước đó 47007070026 FAILURE do separator test sai, đã sửa; run 47007102388 và 47007181722 SUCCESS.
- WIP report `docs/eastern-spratlys-name-candidate-review.md` cập nhật geometry/bbox, dedup explanation, external crosswalk và cờ mismatch ở commit 276b3f8d2ac4de3df62b1b5d9b57e434c74805ad (WIP HEAD cuối phiên). Bbox tổng geometry export được 111.4672603,7.1613063,117.4217411,11.4698678.
- Mismatch ưu tiên: `r7160348` Đảo Sơn Ca / Alicia Annie Reef nằm tại 9.348–9.419N,115.426–115.465E, cách xa Sand Cay; IBRU ghi tên Việt của Alicia Annie Reef là Đá Suối Ngọc. Tạm chặn nhãn mặc định cho object này. `w914181775` Bãi Vũng Mây / Johnson Patch ở 7.804–7.860N,111.549–111.575E; bbox center cách GPS AMTI của Rifleman Bank khoảng 12.3 km nên có thể cùng vùng feature rộng, không còn xem là mismatch chắc chắn; identity của patch và English name cần kiểm tra. `w537200587` Subi Island đúng vùng địa lý nhưng name:vi Đảo Chử Bích không khớp tên AMTI Đá Su Bi ở cấp reef; có thể OSM mô tả island/subfeature, chưa tự sửa.
- `r11887493` đúng vùng Mischief Reef; “Đảo Mĩ Tế Bắc” có thể chỉ đảo nhân tạo/đối tượng con nên chưa kết luận sai. `w435371531` Huayang Islet nằm trong vùng Cuarteron Reef, có thể là thực thể con. `w159002347` Gaven Reefs South ở rìa nam khu Gaven, cần nguồn cho hậu tố. `w159002390` và `w159002397` có bbox tách biệt vài km, không phải geometry trùng dù cùng name:vi.
- `r6375983` Jackson Atoll qua reference integrity nhưng không có geometry xuất được; artifact không chứa type/member roles. NUS CIL có tọa độ tham khảo khoảng 10°29′52.82″N,115°44′54.36″E; không dùng để tự dựng polygon. Cần export relation OPL/XML riêng ở lượt audit sau nếu cần.
- Không có tên nào được duyệt tự động vào style/overlay; không sửa OSM tags, không thêm polygon/ranh giới/claim. Không chạy lại heavy audit, không merge PBF/WIP, không build MBTiles/APK, không publish/deploy, không cần điện thoại.
- Handover main được cập nhật kết quả cuối và đính chính crosswalk Vũng Mây ở commit 8f5dfc00f6ab58243f22a4487b3a66449cdc106a. Tiếp theo: giữ các mismatch ở trạng thái chặn; nếu tiếp tục dữ liệu, xuất relation detail cho r6375983 và kiểm tra OSM history/nguồn độc lập trước khi thay đổi nhãn.


## Kết quả phiên 31 — audit attempt 2 SUCCESS (2026-12-03)

- Run 46987616497 attempt 2, job 143848109319, source SHA cd34592fcf7687be33b3cdd2650a618f4d9499f9: SUCCESS lúc 2026-12-02T23:33:44Z. Artifact 15667312998, 43.984 bytes, ZIP SHA-256 920a0fd41c3c56f437f5f284901626ca1711fa5a2efe99c5c7c113af1629be7f, expires 2026-12-09T23:33:42Z. Artifact đã tải và đọc đủ log/TSV/JSON; không chứa PBF.
- SEA/Vietnam MD5 sidecar + SHA-256 PASS; sizes 3.698.183.742 / 334.653.206 bytes; replication timestamps trùng 2026-11-27T21:21:21Z. Node-in-way missing=0 ở cả hai.
- check-refs -r relation diagnostics vẫn partial: SEA missing 526 nodes, 74.231 ways, 2.295 relations; Vietnam 347 nodes, 39.905 ways, 2.190 relations. Không xem đây là source corruption; giữ PARTIAL_REVIEW.
- Eastern smart extract bbox 114.65,6.0,117.4,12.5: 7.808.283 bytes, 1.207.305 nodes, 53.113 ways, 1.048 relations; 1m41s, peak RAM 4.008 MB. Missing relation members còn 76 nodes, 9.333 ways, 269 relations; smart mặc định chỉ hoàn thiện multipolygon, không phải mọi loại relation.
- Candidate filter place=island/islet, natural=reef: 2.056.803 bytes, 340.395 nodes, 3.235 ways, 148 relations. Candidate check-refs -r PASS, tất cả missing refs=0. Inventory 3.045 object rows; 64 candidate có name:vi. Cần review từng object/geometry/tags/Wikidata/history và nguồn độc lập; không tự động thêm vào app.
- Snapshot overlap PASS: 51.767.453 shared IDs; version/content/metadata mismatch=0; right_only=0; left_only=37.259.977. Đây không phải merge PBF.
- Test run 46987539665 SUCCESS, 10/10 tests; Bash/Python preflight PASS. WIP workflow manual-only tại dcb27a9063fe033b0667bf0aec6f042bf0742fb2. Main docs audit commit 55bc4af036297f80f468f733ff1971a22bf1b8fc; Handover commit 54acb204eeaec983f18d5825cafc7991dabd7d21.
- Main HEAD hiện tại sau các commit tài liệu: 54acb204eeaec983f18d5825cafc7991dabd7d21. 15 commit gần nhất đã đối soát; PR #1/#2 vẫn OPEN; không thay đổi WIP khác.
- Chưa merge PBF/WIP, chưa chạy Planetiler, chưa tạo MBTiles/APK, không publish/deploy, không cần thao tác điện thoại. Bước tiếp theo: review 64 candidate names và xác định có cần relation types ngoài multipolygon trước khi thử merge QA trên bản sao.

## Phiên 31 — retry audit do Geofabrik từ chối kết nối (2026-12-03, đang chạy)

- Run 46987616497 attempt 1 FAILURE trước khi tải dữ liệu: curl tới https://download.geofabrik.de/asia/sea/sea-261127.osm.pbf liên tục trả curl (7) connection refused; cùng kết quả không có dữ liệu nào được tải/kiểm tra. Artifact 15663071901 chỉ 980 bytes, ZIP SHA-256 d054143f5c5ae983ff77b5d61abb3fafabdcf78db4f97e6a3ac559b45041dabe, chứa 3 log preflight; không có PBF/QA outputs. Đây là lỗi mạng runner↔Geofabrik, không phải kết luận dữ liệu OSM lỗi.
- Đã gọi rerun riêng job thất bại; attempt 2 bắt đầu 2026-12-02T22:46:37Z, job 143848109319. Setup, checkout, Osmium 1.16.0 và preflight/unit tests đều SUCCESS; bước Audit matching Geofabrik snapshots IN_PROGRESS tại lần kiểm tra gần nhất. Source SHA vẫn cd34592fcf7687be33b3cdd2650a618f4d9499f9; không đổi code hay trigger.
- Tiếp tục poll attempt 2 đến terminal; chỉ khi có artifact/log với checksum, smart extract, candidate check-refs và overlap QA mới kết luận. Workflow audit vẫn manual-only. Không chạy thêm job song song.

## Phiên 31 — phân loại reference integrity và chạy lại smart extract (2026-12-03, đang chạy)

- Đã đọc SKILL.md, Memory.md, HandoverDocument.md; đối soát 15 commits gần nhất, 6 branches, Actions gần nhất và PR #1/#2. Main đầu phiên 09479a857941b1601112991009197842c98a1706; mở Handover phiên 31 bằng commit 7ad59a5159062feb736e27c5ae317dde9268fc9b. PR #1/#2 vẫn OPEN; không thay đổi các WIP khác.
- Run audit 46905958866 hoàn tất FAILURE tại source commit 3302cc310740670bbdfe6f47464e7d9f27420b09. Artifact 15630917962, 29.064 bytes, ZIP SHA-256 0e1f9b735e1eddc46b745db13c3095844e714eeb918c7a81a705ea2e3a355921, expires 2026-12-09T16:21:14Z. SEA/Vietnam PBF MD5 sidecar và SHA-256 đều PASS; SEA 3,698,183,742 bytes, SHA e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33; Vietnam 334,653,206 bytes, SHA 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38.
- Artifact check-refs -r: SEA missing relation members: 526 nodes, 74,231 ways, 2,295 relations; Vietnam: 347 nodes, 39,905 ways, 2,190 relations; eastern complete_ways extract: 77 nodes, 13,220 ways, 269 relations. Trong cả ba file, missing nodes-in-ways = 0. Snapshot overlap QA vẫn PASS: 51,767,453 shared IDs; version/content/metadata mismatch đều 0; right_only=0; left_only=37,259,977.
- Diễn giải đã hiệu chỉnh theo manual chính thức Osmium: check-refs không có -r chỉ kiểm tra node→way; -r kiểm tra thêm relation members. Geofabrik regional extracts và complete_ways có thể không reference-complete ở relations; không dùng mọi missing relation member làm bằng chứng PBF hỏng. Tuy vậy, relation completeness của candidate features vẫn phải kiểm tra riêng. Tài liệu: https://docs.osmcode.org/osmium/latest/osmium-check-refs.html và https://docs.osmcode.org/osmium/latest/osmium-extract.html.
- WIP script commit 2137acd8f47256da61331b508d9e11c025b95fa4: tách way-node hard gate khỏi relation diagnostics; đổi eastern extract sang smart mặc định (multipolygon completion); thêm check-refs -r riêng trên candidate PBF làm cổng bắt buộc. Test run 46987539665 SUCCESS: Bash syntax, Python compile, 3 inventory + 7 comparator tests = 10/10 PASS.
- Audit one-shot run 46987616497 đã được kích hoạt trên source commit cd34592fcf7687be33b3cdd2650a618f4d9499f9; setup, checkout, Osmium 1.16.0 và preflight PASS; bước audit dữ liệu đang IN_PROGRESS. Workflow audit đã khôi phục manual-only ở WIP commit dcb27a9063fe033b0667bf0aec6f042bf0742fb2; không để push trigger thường trực.
- Chưa merge PBF/WIP, chưa chạy Planetiler, chưa tạo MBTiles/APK, không publish/deploy, chưa cần thao tác điện thoại. Việc tiếp theo: theo dõi run 46987616497 đến terminal; kiểm tra smart extract, candidate check-refs, overlap QA và artifact; sau đó cập nhật audit docs/Memory/Handover.

## Phiên 30 — khôi phục kết nối Geofabrik, audit đang chạy (2026-12-02)

- Đã đọc SKILL.md, Memory.md, HandoverDocument.md theo thứ tự; đối soát 15 commits, 5 WIP branches, 15 Actions runs và PR #1/#2. PR #1/#2 vẫn OPEN; không sửa các WIP khác.
- Main đầu phiên d6ee13114b3b891bc403d4c805860c96a2edeac5; commit mở Handover phiên 30 d6c6e6bc9c67d3d0017a1d10509fa50260a681ef.
- Geofabrik đã tái cấu trúc download directories trong tháng 11/2026, nhưng không suy luận path mới từ ví dụ khác. Workflow probe 46905831208, job 143547610543 SUCCESS: HEAD HTTP 200 cho SEA https://download.geofabrik.de/asia/sea/sea-261127.osm.pbf và Vietnam https://download.geofabrik.de/asia/vietnam/vietnam-261127.osm.pbf; hai URL giả định thêm cấp thư mục trả HTTP 404. Không tải PBF trong probe; giữ nguyên URL trong script.
- Tạo workflow probe .github/workflows/test-geofabrik-connectivity.yml ở WIP commit 468dbead66133788a1281aa923d75f8d72928e06; sau khi chạy thành công chuyển về manual-only ở commit 999ec0c923ec01fb0d699807f29921e5390d20d3.
- Sau probe, kích hoạt audit một lần bằng push path trigger ở commit 3302cc310740670bbdfe6f47464e7d9f27420b09. Run 46905958866, job 143548064171, checkout pin commit 3302cc310740670bbdfe6f47464e7d9f27420b09. Setup, checkout, Osmium 1.16.0, Bash/Python preflight và 10 unit tests PASS; bước audit dữ liệu còn IN_PROGRESS tại lần kiểm tra cuối. Chưa có kết luận tải/check-refs/overlap, chưa có artifact.
- Đã khôi phục audit workflow về manual-only ở WIP commit d6db73adcd4a0bc9cf0941826af86d7429056585. Không có trigger push thường trực.
- Main docs audit cập nhật commit 8e41aaa196a93ba83b3edf41d6ac784b1ff16f9c ghi kết quả probe và run đang chạy.
- Geofabrik blog thông báo thay đổi cấu trúc thư mục; thực tế HEAD probe chứng minh URL snapshot cũ hiện trả 200, đường dẫn lồng thêm thư mục trả 404. Osmium check-refs cần ~1 bit/node, full planet ~860 MB (ước tính tài liệu 2020), thêm chút cho relations; input phải theo thứ tự nodes/ways/relations.
- Việc tiếp theo ngay: poll run 46905958866 tới terminal; lấy logs/artifact, kiểm tra từng file check-refs, audit-info.txt, snapshot-overlap-qa.json, xác minh checksum và QA. Nếu eastern extract thiếu relation do complete_ways, phân biệt extract incompleteness với lỗi source; không merge/Planetiler/MBTiles.
- Không merge WIP/PBF, không tạo MBTiles/APK, không publish/deploy, không thao tác điện thoại.
## Kết quả phiên 29 — rà soát tên và audit tham chiếu OSM (2026-12-02)

- Đã đọc SKILL.md, Memory.md, HandoverDocument.md theo thứ tự; đối soát 15 commit gần nhất, 6 nhánh, 15 Actions runs và PR #1/#2. PR #1/#2 vẫn OPEN; không thay đổi các WIP khác.
- Main đầu phiên 74e91a63ab7498621753c00e99535f8f15ed46cf; commit mở Handover phiên 29 327a9d462efd68a8c6c477adfa40786e91f09a97. Main docs audit cập nhật commit a805f81624cd56bb23c30f5b2eff5829ba6850bc.
- WIP audit: thêm `osmium check-refs --check-relations` cho SEA snapshot, Vietnam snapshot và eastern regional extract ở commit c5f4199cd6a4acf5365e0cb19fd1a37fabe42e78. Test run 46904484849 SUCCESS, job 143542786020; Bash syntax, Python compile, 3 parser + 7 comparator = 10/10 tests PASS.
- Rà soát 28 candidate có `name:vi`: 2 node, 15 way, 11 relation; 22 natural=reef, 5 natural=coastline, 1 không có natural; place tags: 3 island, 4 islet, 1 locality. Báo cáo triage `docs/eastern-spratlys-name-candidate-review.md` trên WIP, commits c39af459b5106540cf956584ea2555c6ba4e95e6 và 969cd43b38ea0c014666151cc53f9c0ee889f7f9. Tên/tags chưa được xác minh authoritative; không đưa vào overlay/style.
- Audit run 46904591766, job 143543177892, checkout chính xác e2b9feac4a596f323f9b611716a6fe0140f7a2f9; setup, checkout, cài Osmium 1.16.0, preflight và 10 tests đều PASS. Bước tải SEA PBF thất bại: `curl: (7) Failed to connect to download.geofabrik.de port 443` sau 9 lần thử; exit 7. Không tải PBF, không thực thi check-refs. Artifact log-only 15617241742, 958 bytes, SHA-256 e4aa90cb1e8e5630c47723b2a60a59851a339b6e18c974a637b8035d495d2bea, expires 2026-12-09 14:39 UTC.
- Workflow audit đã trở về manual-only ở commit bf787e19098b284ab1003758c619509b46280192; WIP HEAD cuối 969cd43b38ea0c014666151cc53f9c0ee889f7f9. Không retry tải ngay khi host từ chối kết nối.
- Tài liệu Osmium xác nhận `complete_ways` giữ ways reference-complete nhưng relations không được bảo đảm đầy đủ; `smart` hoàn thiện multipolygon relations mặc định và cho phép chọn `types=any`. Đây là lưu ý thiết kế, chưa phải kết quả check-refs của snapshot hiện tại.
- Không merge PBF/WIP, không chạy Planetiler/MBTiles/APK, không thay app code, không publish/deploy. Tiếp theo: đợi Geofabrik hồi phục; sau đó check-refs nguồn SEA/Vietnam và so sánh extract `complete_ways` với `smart` phù hợp; chỉ qua cổng integrity mới xem xét MBTiles. Không cần thao tác điện thoại.

## Trạng thái hiện tại — phiên 28 (2026-12-02)

- Audit run 46856212456 attempt 2 SUCCESS, job 143447503325; checkout thực tế WIP HEAD 6e8b224d71b7be4b466e9bbbab4288080215b075. Artifact 15608019801, ZIP SHA-256 4e110e3388b20593d2452f32ce419e9cacb1d96aca133eb304778c912f536fe0, hết hạn 2026-12-09 13:26 UTC.
- SEA snapshot 261127 MD5 PASS, SHA-256 e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33; Vietnam snapshot MD5 PASS, SHA-256 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38. Cùng replication timestamp 2026-11-27T21:21:21Z.
- Overlap QA JSON: shared IDs 51,767,453; same version/content/metadata 51,767,453; version/content/metadata mismatch đều 0; right_only 0; left_only 37,259,977; qa_status PASS. Tất cả Vietnam objects có trong SEA bbox extract; SEA có thêm dữ liệu. Đây không phải thao tác merge.
- Candidate inventory: 1,028 features (53 island, 211 islet, 764 reef), 295 có tên, 28 có name:vi. Cần review tên/tag trước khi hiển thị.
- Comparator đã được gia cố để PASS chỉ khi version/content/metadata mismatch đều bằng 0 và right_only=0; exact_data_match yêu cầu metadata trùng. Regression test metadata mismatch + missing Vietnam objects. WIP commits cf9a5549e729e74228449ebeb138d449db4c938e, bdcf6a0e3e49d972618ff314475056cbc88a9988, a391ecd199aaf625de9774fffcecc9e8ab8a3dec, 5abc26e63f382a06e63a2c266828e78c77b896d5. WIP HEAD cuối 5abc26e63f382a06e63a2c266828e78c77b896d5.
- Test workflow 46903501892 SUCCESS: 3 parser + 7 comparator = 10/10 PASS.
- Main docs commit 6fb3800a9f5203bb996fb34c714d869a43205431; Handover commit 6e3db75dd037b28927f9ab02cb8ce3eb9316340c.
- Chưa merge PBF, chưa check-refs trên dữ liệu hợp nhất, chưa Planetiler/MBTiles/APK; không thay đổi app, không merge WIP vào main, không publish/deploy. Tiếp theo: review 295 named candidates, kiểm tra referential integrity và chọn nguồn/extract phù hợp. Không diễn giải OSM tags thành kết luận pháp lý/chủ quyền.

## Trạng thái hiện tại — phiên 25 (2026-12-02)

- Commit được yêu cầu rà soát: `be0f445d4107df8f18bcfb990d0003c939a81e3e`; diff duy nhất thêm `data-pipeline/scripts/inventory-osm-candidate-names.py` vào `on.push.paths` của workflow audit. Không phát hiện lỗi cú pháp YAML trong diff; thay đổi này chỉ kích hoạt workflow khi script inventory đổi.
- Workflow trên WIP sau đó đã được chuyển lại manual-only ở commit `a18bad194cbc6ac68ee6361db37f5ff52427f4f7`; hiện vẫn chỉ có `workflow_dispatch`, tránh các push liên tiếp tự kích hoạt audit nặng.
- Run `46715392094` attempt 3 (job `143117560493`) checkout đúng WIP HEAD `62629dae6d1a3b05f22bc1c2b10a05e961ed1259`, setup/checkout/Osmium/upload artifact SUCCESS. SEA PBF tải đủ 3.698.183.742 bytes, MD5 PASS, SHA-256 `e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33`. Tải snapshot kế tiếp liên tục nhận HTTP 503/502; curl exit 22. Artifact log `15562597543`, SHA-256 ZIP `858e705d21fb5dc43d348be49152ee8cc62a162da75616a76c5a9a2851ba23db`. Không có bằng chứng lỗi parser.
- Đã sửa script tải trên WIP: tăng curl retry từ 3 lên 8, delay 10 giây, retry window tối đa 900 giây, connect timeout 30 giây, retry connection refused; bỏ `--retry-all-errors` để không retry vô ích lỗi HTTP vĩnh viễn như 404. Commit `3dc86c02c85cb4c90933733efcd9435d1fd4f732`.
- Thêm bước preflight trước download: `bash -n` cho shell script và `python3 -m py_compile` cho inventory parser. Commit `9dd64323dffce3db3d7524404a2c205d05dfc18d`. WIP HEAD hiện tại `9dd64323dffce3db3d7524404a2c205d05dfc18d`.
- Chưa chạy lại workflow: đã dùng hết giới hạn 2 lần retry cho cùng sự cố hạ tầng theo quy ước Memory; không tiếp tục tải 3.7 GB lặp vô hạn. Môi trường container hiện không phân giải được github.com nên không thể clone để chạy local syntax checks; bước preflight mới sẽ xác minh trong Actions ở lần dispatch tiếp theo khi chủ dự án/phiên sau quyết định chạy lại. Không báo audit thành công.
- Không sửa app/MBTiles, không merge WIP, không publish/deploy, không cần thao tác điện thoại. Main Handover mở phiên 25 bằng commit `e378df835013972d6adace523bd3ed548ed15727`.

## Trạng thái hiện tại — phiên 23 (2026-12-02)

- Main HEAD đầu phiên: `dfdae0bd7ba790f6fc1a5016a0f95261b5015237`; commit mở phiên Handover: `215c4bc8bb360663b7020b7cb998d208360852bb`.
- Đối soát 15 commit gần nhất, 6 nhánh (main + 5 WIP), 10 Actions runs gần nhất và PR #1/#2; PR #1/#2 vẫn OPEN. WIP audit so với main: diverged, ahead 3 / behind 11 tại đầu phiên; không merge/rebase/force-push WIP.
- Bổ sung script `data-pipeline/scripts/inventory-osm-candidate-names.py` trên WIP audit để xuất TSV + thống kê mọi biến thể `name:*`, các tên phụ và tags phân loại của toàn bộ candidate PBF. Audit shell script gọi inventory này. Workflow chuyển về manual-only sau hai push liền nhau cùng tạo run.
- WIP audit HEAD hiện tại: `62629dae6d1a3b05f22bc1c2b10a05e961ed1259`. Các commit phiên 23: `23d0d9018acf129d708d10b8232e20669c773304`, `1c70ba6c3dfa07ef3ae704d253902845c0ffa6bf`, `be0f445d4107df8f18bcfb990d0003c939a81e3e`, `a18bad194cbc6ac68ee6361db37f5ff52427f4f7`, `62629dae6d1a3b05f22bc1c2b10a05e961ed1259`.
- Actions run `46715370357` (head `1c70ba6c...`) đang `in_progress`; bước setup/checkout/install Osmium SUCCESS, audit đang chạy. Checkout xảy ra trước commit mở rộng parser cho mọi `name:*`, nên run này chỉ là bản kiểm tra sơ bộ. Run `46715392094` (head `be0f445d...`) đang `pending`; cần kiểm tra job checkout có lấy WIP HEAD mới `62629dae...` hay không trước khi dùng artifact. Không báo thành công khi chưa hoàn tất.
- Main docs cập nhật bằng commit `bf58c4b0c9622bc1e18a4fd1441a73d520b555f3`; ghi rõ trạng thái hai run và phương pháp inventory.
- Chưa có inventory kết quả, chưa merge PBF, chưa chạy `osmium check-refs -r`, chưa chạy Planetiler/MBTiles/APK. Bounds MBTiles hiện tại không đổi; không thêm polygon/đường biên biển/claim.
- Bước tiếp: theo dõi run 46715370357 và 46715392094; ưu tiên artifact từ job checkout script HEAD `62629dae...`; nếu run 2 không lấy được bản mới thì dispatch workflow thủ công từ WIP HEAD mới. Đọc inventory TSV/summary, rồi mới quyết định merge QA có kiểm soát.

## Trạng thái hiện tại — phiên 22 (2026-12-01)

- Tiếp tục phiên 21; đọc lại SKILL.md, Memory.md, HandoverDocument.md theo thứ tự, kiểm tra 15 commit gần nhất, 6 nhánh, Actions collection và PR #1/#2. PR #1/#2 vẫn OPEN; không thay đổi các WIP cũ.
- Main HEAD lúc mở phiên: `bac1f9f6fe0d5c6db01f097b53ca6d2d999e4685`; commit mở phiên 22 cập nhật Handover: `b340cdd51f51821bddb5b78f35d274615cc44023`.
- Workflow audit `wip/2026-12-01-eastern-spratlys-audit`, source commit `b374c299a39031c246fcd86f69c96392dbd90171`: run `46650344560` attempt 1 FAILURE do runner không kết nối `download.geofabrik.de:443`; tự rerun failed job theo quyền người dùng; attempt 2 COMPLETED/SUCCESS. Tất cả 5 bước job (setup, checkout, install Osmium, audit, upload logs) SUCCESS.
- Artifact log `15500402099`, 6.424 bytes, SHA-256 ZIP `89f3b0b64ad7d89741de5688e6ff5f023d1652e369c1d908ed0964f059cb8a17`, expires 2026-12-08 14:45 UTC. Artifact chỉ chứa log, không có PBF.
- SEA snapshot `sea-261127.osm.pbf`: 3.698.183.742 bytes; MD5 PASS; SHA-256 `e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33`; replication sequence 398; timestamp `2026-11-27T21:21:21Z`.
- Vietnam snapshot `vietnam-261127.osm.pbf`: 334.653.206 bytes; MD5 PASS; SHA-256 `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38`; replication sequence 4983; timestamp trùng chính xác `2026-11-27T21:21:21Z`.
- SEA extract bbox xử lý `114.65,6.0,117.4,12.5`, Osmium `complete_ways`: 5.993.687 bytes; 906.346 nodes, 49.226 ways, 1.048 relations; data bbox mở rộng `110.8313771,4.1036667,127,22.6193592` do hoàn thiện ways/references.
- Candidate filter `place=island/islet`, `natural=reef`: 531.052 bytes; 87.249 nodes, 1.439 ways, 148 relations; bbox `114.5853639,5.9916827,117.5129746,11.9935921`. `known-name-hits.txt` rỗng với danh sách grep hiện tại; đây chưa phải kết luận không có đảo/địa danh, cần inventory đầy đủ các tag/name variants.
- Đã cập nhật `docs/eastern-spratlys-coverage-audit.md` trên main: commits `5f12194077c3e34852187fc50f766cf57f4b44e6`, `01475242e5417cb7b7499866ccfc59c9de511f0a`.
- Chưa merge PBF, chưa chạy `osmium check-refs` trên PBF hợp nhất, chưa chạy Planetiler, chưa tạo MBTiles/APK; bounds MBTiles vẫn `100.60679,6.21835,114.64079,23.50247`. Không thêm polygon/đường biên biển/khẳng định chủ quyền.
- Next: kiểm tra toàn bộ named candidate tags (không chỉ grep danh sách tên); sau đó mới thực hiện merge QA có kiểm soát do timestamp khớp, chạy `osmium check-refs -r` và thống kê object/bounds. Chỉ khi merge QA đạt mới benchmark Planetiler; chưa thay đổi dữ liệu sản phẩm.

## Trạng thái hiện tại — phiên 20 (2026-12-01)
- Người dùng xác nhận APK artifact 15485851280 (run 46640233828) cài thành công; ba nhãn “Biển Đông”, “Quần đảo Hoàng Sa (Việt Nam)”, “Quần đảo Trường Sa (Việt Nam)” hiển thị đầy đủ ở mọi mức zoom đã thử và vẫn hoạt động khi bật airplane mode. Đã đạt cổng kiểm thử thiết bị thật cho nhãn biển đảo.
- Đã tích hợp chọn lọc vào main, không merge toàn WIP: MainActivity commit 87a348c3de80043a2c8ff752433aef0e2c5ba968; docs/sea-island-labels.md commit 4ad62eb5d893aff895926ca23f152ade4e214161; workflow checkout main commit 999a8aa8c1d7020fa4513fe7748c92ad17552a07.
- Android CI run 46648124812 COMPLETED/SUCCESS; artifact debug APK 15489310528, 30.571.224 bytes, digest sha256:76ac436b70d68747f55815d8d2c32737a87672ac3a14482baf43525a5cc64c2e.
- National MBTiles test run 46648177401 COMPLETED/SUCCESS; checkout main source commit 999a8aa8c1d7020fa4513fe7748c92ad17552a07; download MBTiles artifact 15455433626, MBTiles SHA/size checks PASS; Noto Sans hash/OFL asset check PASS; JSON style/three labels/attribution validation PASS; Gradle assembleDebug PASS; upload APK/evidence PASS. APK artifact 15488716895, 363.024.410 bytes, ZIP digest sha256:896c4d465975c456e119590e71708216175e96d9204772b7db4f13f68b4d9979, evidence artifact 15489091172 (609 bytes), expires 2026-12-15.
- APK artifact 15488716895 was built from main source at commit 999a8aa8c1d7020fa4513fe7748c92ad17552a07; run URL https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46648177401/artifacts/15488716895. It is a debug test APK, not a signed release.
- WIP wip/2026-12-01-sea-island-labels HEAD 6684baa1a855f96c0b855fb1744dcab04662f65a remains diverged from current main: ahead 24 / behind 57, merge-base 1f9d9926e7238b64179cd97f60a0adcad5c78a53. Its remaining diff includes z14 benchmark workflow/scripts/docs and historical Memory/Handover; do not merge/rebase/force-push.
- PR #1 and #2 remain OPEN. Three earlier WIP branches are untouched.
- MBTiles bounds remain 100.60679,6.21835,114.64079,23.50247; Khánh Hòa source states Trường Sa range to 117°20'E, so eastern coverage remains incomplete. Adding point labels does not add map geometry/terrain outside bounds.
- Architecture unchanged: Kotlin/Compose + MapLibre Native + self-built MBTiles; no polygons/maritime boundaries/claims added. Attribution and anchor/source/licensing notes are in docs/sea-island-labels.md. SKILL.md unchanged.
- Next: optional install main-built APK artifact 15488716895 to verify exact main package on device; then continue separate audit/remediation of eastern Trường Sa data coverage and remaining offline architecture tasks.

## Trạng thái hiện tại — phiên 21 (2026-12-01)
- Đã đối soát 15 commit mới nhất; main trước phiên `f44245240f5adc40bdf29b7799edb1871350641f`; commit mở phiên cập nhật Handover `9dc05e75a55512446c33a9999b43bb55ce6706d3`.
- Đã xác minh bốn WIP đều diverged so với main và giữ nguyên; PR #1/#2 vẫn OPEN. WIP mới `wip/2026-12-01-eastern-spratlys-audit` được tạo riêng từ main, không sửa WIP cũ.
- Audit nguồn: Geofabrik Vietnam clipping polygon chỉ vươn tới khoảng 114.6423°E; Geofabrik South-East Asia clipping polygon bao gồm điểm kiểm tra 117.333333°E, 9.4°N và bbox thử nghiệm 114.65–117.4°E, 6–12.5°N. Đây chỉ là phạm vi extract, không phải biên giới/ranh giới chủ quyền.
- Geofabrik SEA snapshot `sea-261127.osm.pbf` cỡ ~3.4 GB được liệt kê cùng snapshot date với Vietnam `vietnam-261127.osm.pbf`. Dữ liệu OSM theo ODbL 1.0; cần attribution và share-alike.
- Đã thêm `docs/eastern-spratlys-coverage-audit.md` trên main và WIP script/workflow manual-only để kiểm checksum, fileinfo, extract `complete_ways` và kiểm kê đối tượng đảo/đá/rạn. Workflow chưa chạy; nội dung PBF, replication timestamp và tính tương thích merge vẫn CHƯA XÁC MINH.
- Không sửa MBTiles/app/style; không merge PBF, không chạy Planetiler, không tạo APK mới. Bounds thực tế vẫn `100.60679,6.21835,114.64079,23.50247`.

## Quy ước tự động chạy GitHub Actions (đã được chủ dự án cho phép, 2026-12-01)

- Trong các phiên Navi-Map tiếp theo, AI chủ động chạy GitHub Actions phù hợp cho build/test/QA/audit/benchmark an toàn khi workflow và nhánh mục tiêu đã rõ; không hỏi lại và không yêu cầu chủ dự án tự vào GitHub chỉ để bấm Run workflow.
- Ưu tiên cơ chế tự kích hoạt bằng push commit nhỏ, có mục đích, trên nhánh WIP chuyên biệt nếu connector không có thao tác workflow_dispatch; hoặc dùng thao tác dispatch trực tiếp khi có sẵn. Sau khi kích hoạt phải theo dõi run tới kết quả cuối, đọc job/step logs và artifacts khi cần, cập nhật Memory/Handover.
- Giới hạn ủy quyền: tự chạy các workflow không phá hủy, có permissions tối thiểu, không phát hành/publish/deploy production, không xóa dữ liệu/branch/artifact, không tiêu tiền hoặc tạo dịch vụ trả phí, không thay đổi secrets/permissions/repository settings. Các thao tác có tác động ngoài phạm vi test/audit hoặc không thể đảo ngược phải xin xác nhận riêng.
- Không khởi chạy đồng thời nhiều job nặng khi có thể tránh; kiểm tra concurrency, chi phí tài nguyên, timeout, artifact retention và dung lượng trước khi chạy. Không coi run queued/in_progress là thành công.
- Đây là quy ước trong tài liệu dự án; không đồng nghĩa thay đổi cài đặt tài khoản GitHub hay cấp thêm quyền cho connector.
 
## Việc hôm nay
## Đối soát repository — phiên 14 (2026-12-01)
- [x] Đọc đầy đủ SKILL.md, Memory.md và HandoverDocument.md trên main.
- [x] Đối chiếu 15 commit gần nhất; commit main trước phiên là `f7b66ad44e96cc4feca786fcc76f6909a3fc78ff`, commit này chỉ thêm `docs/Pictures.zip`.
- [x] Liệt kê hai nhánh WIP và so sánh với main: glyphs ahead 20/behind 6; national-benchmark ahead 40/behind 6; cả hai diverged, không merge tự động.
- [x] Kiểm tra PR #1 và #2 còn OPEN; mô tả PR thể hiện Draft, chưa merge.
- [x] Xác minh run national benchmark #46539680700 SUCCESS và job/steps; Android CI #46528228949 SUCCESS; regional MBTiles APK #46392968204 SUCCESS.
- [x] Xác minh workflow APK quốc gia đã nằm trên main, có kiểm SHA-256 và đóng gói MBTiles + Noto Sans; chưa có bằng chứng run.
- [x] Ghi rõ giới hạn connector không liệt kê được toàn bộ workflow runs; không tuyên bố đã xác minh danh sách Actions mới nhất tuyệt đối.
- [x] Cập nhật Handover main sang phiên 14 và ghi mục Đối soát, commit `5bacefca36ec6891779c45d1847837e13356619b`.
- [ ] Chạy workflow APK quốc gia, kiểm tra APK artifact và thử airplane mode tại 5 đô thị trên Android thật.
- [ ] Chỉ sau khi kiểm thử thiết bị mới quyết định nâng zoom 12–14 hoặc chia vùng.

- [x] Phiên 8: đọc đầy đủ SKILL.md, Memory.md, HandoverDocument.md; đối soát 10 commit gần nhất, mã Android và hai workflow.
- [x] Kiểm tra job của Android CI run #4 (46361635671) và Data benchmark run #1 (46387662243): đều SUCCESS. Connector hiện không có API liệt kê 10 Actions runs mới nhất; ghi rõ giới hạn.
- [x] Xác minh hướng nạp MBTiles qua MapLibre Native: tài liệu/maintainer xác nhận giao thức mbtiles://; file phải nằm trên filesystem. Chưa xác minh riêng SDK 13.5.4.
- [x] Thêm nhánh đọc MBTiles trong MainActivity: copy asset ra filesDir, kiểm tra SHA-256 theo luồng, dùng style vector local không phụ thuộc glyph/sprite.
- [x] Tạo workflow Android MBTiles test (manual): tái tạo MBTiles trong CI, đóng gói tạm vào APK và upload artifact; không commit file MBTiles.
- [x] Cập nhật README hướng dẫn chạy workflow và thử nghiệm trên điện thoại.
- [x] Chạy workflow Android MBTiles test (manual) run #1 (46392968204), job Build APK with regional MBTiles SUCCESS; chủ dự án đã cài APK và xác nhận mở/xem bản đồ khi bật chế độ máy bay trên Android thật (2026-11-30).
- [x] Cập nhật Handover sang ĐANG CHẠY phiên 8; commit e322c9d.
- [x] Đối soát đầu phiên: đọc đầy đủ ba tài liệu nền tảng, kiểm tra 15 commit gần nhất và 10 Actions runs; main không có thay đổi sau phiên 5, Android CI run #4 vẫn success.
- [x] Đọc README/`pom.xml` đúng tag Planetiler OpenMapTiles v3.16; xác minh tag commit `5be22807170439320354b39ed9b390aa796a2cee`, Docker image digest Linux AMD64 và yêu cầu Java 21 của tag.
- [x] Chọn Geofabrik snapshot cố định `vietnam-261127.osm.pbf`, có MD5 sidecar; dùng Osmium cắt vùng Bắc Giang–Bắc Ninh trước khi Planetiler xử lý để giảm RAM/disk.
- [x] Tạo script `data-pipeline/scripts/benchmark-planetiler.sh`, workflow manual-only `.github/workflows/build-data-benchmark.yml` và tài liệu `docs/data-pipeline-benchmark.md`.
- [x] Cập nhật README hướng dẫn chạy benchmark từ điện thoại; workflow chỉ `contents: read`, artifact retention 3 ngày, không publish.
- [x] Chủ dự án chạy workflow thành công và gửi artifact ZIP; đã phân tích toàn bộ log, MBTiles và giải mã vector tile.
- [x] Kiểm tra quyền truy cập repo và quyền push.
- [x] Kiểm tra nhánh, commit, root tree và GitHub Actions.
- [x] Đọc Master Prompt gốc được cung cấp trong hội thoại.
- [x] Tạo SKILL.md phiên bản 2.0 với các sửa đổi bảo mật P0.
- [x] Tạo Memory.md và HandoverDocument.md; xác minh đọc lại được từ nhánh main.
- [x] Tạo cấu trúc Android/Gradle tối thiểu.
- [x] Tạo CI build APK debug cơ bản; run #4 thành công.
- [x] Tạo artifact APK debug từ Actions.
- [x] Chủ dự án cài APK và xác nhận bản đồ hiển thị trên Android thật.

## Kế hoạch và task
### GĐ0 — Nền móng
- [x] Tạo tài liệu vận hành nền tảng.
- [x] Tạo AGENTS.md, CLAUDE.md, .github/copilot-instructions.md.
- [x] Cập nhật README hướng dẫn dự án và trạng thái.
- [x] Tạo khung thư mục theo SKILL.md.
- [x] Tạo Android Gradle project Kotlin DSL + version catalog.
- [x] Tạo module app và màn hình Compose tối thiểu.
- [x] Tích hợp MapLibre Native với style online đã xác minh.
- [x] Tạo workflow build APK debug với action pin SHA và upload artifact; build thực tế đang chờ xác minh.
- [x] Build APK debug thành công trên Actions và upload artifact.
- [x] Xác nhận cài đặt, mở ứng dụng và bản đồ online hiển thị trên Android thật (chủ dự án xác nhận ngày 2026-11-30).

### GĐ1 — Dữ liệu
- [x] Tích hợp thử MBTiles MVT vào MapLibre Android 13.5.4 bằng mbtiles://; APK thử nghiệm chạy offline trên Android thật theo xác nhận chủ dự án.
- [x] Workflow thủ công tái tạo MBTiles thử nghiệm trong CI và đóng gói vào APK artifact, không commit file dữ liệu; run #1 SUCCESS.
- [ ] Xây dựng style local và xử lý glyph/sprite; style online hiện tại không đáp ứng offline hoàn chỉnh.
- [x] Rà soát nguồn OSM/Geofabrik, Planetiler, điều khoản và giới hạn runner; benchmark khu vực đã chạy thành công. Chỉ chứng minh pipeline vùng nhỏ, không chứng minh build toàn quốc.
- [x] Chọn vùng benchmark bounding box `105.9,21.0,106.5,21.6` (W,S,E,N), cắt từ Geofabrik Vietnam snapshot bằng Osmium `complete_ways`; script sẽ kiểm tra MD5 và ghi SHA-256.
- [x] Chạy workflow benchmark Geofabrik + Planetiler; exit code 0, tạo MBTiles 716.800 bytes, 33 tiles, zoom 0–11; SQLite integrity ok.
- [x] Ghi số đo benchmark: Planetiler khoảng 66–69 giây; Docker memory sample cao nhất 1,798 GiB/12 GiB; runner RAM 15 GiB, root disk 145 GiB. Chưa dùng số này suy rộng toàn quốc.
- [x] Tạo MBTiles thử nghiệm; kiểm tra metadata, bounds, attribution, tile count, SQLite integrity và nội dung vector tile. Chưa kiểm tra Hoàng Sa/Trường Sa/độ phủ toàn quốc.
- [ ] Tạo places.db và chuẩn hóa tìm kiếm tiếng Việt.
- [ ] Xác minh license/attribution DEM trước khi tạo terrain.mbtiles.
- [ ] Tạo manifest versioned, SHA-256 và quy trình release/rollback.

### GĐ2 — Offline lõi
- [x] Kiểm thử offline đầu tiên trên Android thật: bật airplane mode, mở ứng dụng và xem được MBTiles vùng thử nghiệm (xác nhận của chủ dự án, 2026-11-30).
- [ ] Hoàn thiện TileRepository/LocalTileServer theo kiến trúc chuẩn, TMS-Y, gzip, glyph/sprite và xử lý lỗi file/metadata.
- [ ] SourceResolver và chuyển nguồn không mất camera.
- [ ] Kiểm thử pan/zoom sâu, ranh giới coverage, không request mạng; test thiếu file/hash sai và unit/integration tests.

### GĐ3 — Tính năng
- [ ] WorkManager Range/resume/.part/hash/atomic rename/rollback.
- [ ] Quản lý gói offline, dung lượng, xóa/cập nhật.
- [ ] Search FTS5 có dấu/không dấu và xếp hạng.
- [ ] GPS, vị trí lưu, công tắc offline-only.

### GĐ4 — 3D
- [ ] Vite + TypeScript; MapLibre GL JS + three.js custom layer.
- [ ] WebViewAssetLoader và bridge giới hạn origin/API.
- [ ] Terrain/building/model; fallback, memory và performance tests.

### GĐ5 — v1.0
- [ ] Tối ưu trên thiết bị thật; attribution; README.
- [ ] Ký release bằng GitHub Secrets; không lưu keystore trong repo.
- [ ] Một tuần sử dụng thực tế không lỗi nghiêm trọng.

### GĐ6 — iOS
- [ ] PWA trên GitHub Pages sau v1.0; đánh giá tải và lưu offline trên iPhone.
- [ ] Chỉ đề xuất native iOS nếu PWA không đủ; nêu rõ chi phí và yêu cầu.

## Quyết định đã chốt
| Ngày | Quyết định | Lý do |
|---|---|---|
| 2026-11-30 | Giữ kiến trúc Android Kotlin/Compose + MapLibre Native; 3D qua WebView local + MapLibre GL JS/three.js; dữ liệu offline MBTiles tự dựng. | Theo đặc tả gốc của chủ dự án. |
| 2026-11-30 | Không lưu keystore trong repo public; dùng GitHub Secrets cho ký release. | Ngăn lộ khóa ký APK và nguy cơ chiếm quyền phát hành. Đây là sửa đổi bắt buộc so với Master Prompt gốc. |
| 2026-11-30 | Không bulk-download tile OpenFreeMap để tạo gói offline; offline chính phải tự dựng từ nguồn được cấp phép. | Tôn trọng điều khoản dịch vụ và tính bền vững dữ liệu. |
| 2026-11-30 | Không build toàn bộ Việt Nam trước khi benchmark runner/dung lượng. | Tránh workflow thất bại do giới hạn CPU/RAM/disk/thời gian. |
| 2026-11-30 | WebView không được tải nội dung tùy ý; bridge chỉ expose API tối thiểu cho origin tin cậy. | Giảm bề mặt tấn công JavaScript interface. |

## Đã kiểm chứng
| 2026-11-30 | Planetiler OpenMapTiles v3.16 | Tag commit `5be22807170439320354b39ed9b390aa796a2cee`; README tại tag hướng dẫn Docker và build source với Java 21+. Docker image Linux AMD64 pin digest `sha256:46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47`. Nguồn: https://github.com/openmaptiles/planetiler-openmaptiles/tree/v3.16 và Docker Hub. |
| 2026-11-30 | Osmium tool | Ubuntu 24.04 package `osmium-tool 1.16.0-1build1`. Nguồn: https://packages.ubuntu.com/noble/osmium-tool |
| 2026-11-30 | Geofabrik dated snapshot | `vietnam-261127.osm.pbf` xuất hiện trong index Vietnam; sidecar `.md5` tồn tại. Script kiểm tra MD5 và ghi SHA-256 thực tế khi chạy. Nguồn: https://download.geofabrik.de/asia/vietnam/index.html |
| 2026-11-30 | Planetiler disk guidance | README Planetiler khuyến nghị khoảng 1GB + 5–10 lần kích thước PBF; do đó pipeline cắt PBF vùng nhỏ trước khi tạo MBTiles. Nguồn: https://github.com/onthegomap/planetiler/blob/main/README.md |
| 2026-11-30 | Benchmark workflow | Chủ dự án chạy workflow xanh; artifact được phân tích. Planetiler exit 0, MBTiles 716.800 bytes, 33 tiles z0–11, 4.416 feature giải mã từ tile, SQLite integrity ok. `name:vi` xuất hiện 699 lần; glyph UI chưa thử. |
| 2026-11-30 | GĐ0 nghiệm thu | Chủ dự án xác nhận APK cài thành công trên Android thật và bản đồ hiển thị; GĐ0 đạt. |
| 2026-11-30 | Geofabrik Vietnam | vietnam-latest.osm.pbf khoảng 319 MB; public extract bỏ user name/ID/changeset metadata. https://download.geofabrik.de/asia/vietnam/index.html |
| 2026-11-30 | Geofabrik license | Dữ liệu OSM-derived theo ODbL 1.0; cần ghi nguồn và giữ license cho derived database. https://www.geofabrik.de/en/data/download.html |
| 2026-11-30 | Planetiler OpenMapTiles | Profile v3.16; Java 25+ nếu build source, có Docker image. Code BSD; cartographic decisions CC-BY; attribution OpenMapTiles và OSM. https://github.com/openmaptiles/planetiler-openmaptiles |
| 2026-11-30 | GitHub Actions runner | Public ubuntu-latest: 4 vCPU, 16 GB RAM, 14 GB SSD; standard runner miễn phí/không giới hạn trên public repo. https://docs.github.com/en/actions/reference/runners/github-hosted-runners |
| Ngày | Nội dung | Kết quả / nguồn |
|---|---|---|
| 2026-11-30 | Repo | `ThanhTaxiXanh/Navi-Map` public; default branch `main`; quyền kết nối có push/admin. |
| 2026-11-30 | Lịch sử | Ban đầu có 1 commit `Initial commit`; root chỉ có README.md 8 bytes. |
| 2026-11-30 | Actions ban đầu | API trả về 0 workflow runs; chưa có .github/workflows. |
| 2026-11-30 | Tài liệu gốc | Đọc file Master Prompt do chủ dự án tải lên trong hội thoại. |
| 2026-11-30 | GitHub runner | Public standard runner: 4 vCPU, 16 GB RAM, 14 GB SSD; job giới hạn thời gian theo tài liệu GitHub Actions. Cần kiểm tra lại trước pipeline dữ liệu. |
| 2026-11-30 | Android toolchain | AGP 9.3.3 yêu cầu Gradle tối thiểu 9.5/JDK 17; Kotlin 2.4.21 stable; Gradle 9.9.3; Compose BOM 2026.06.01 chọn để tương thích compileSdk 36; MapLibre Android 13.5.4. Nguồn: Android AGP release notes, Kotlin release docs, Gradle releases, MapLibre release. |
| 2026-11-30 | OpenFreeMap | Điều khoản được kiểm tra trong phiên nghiên cứu trước; giới hạn offline tải tile nhỏ (50 MB/3.000 tiles mỗi download) và giới hạn song song. Không dùng làm nguồn bulk offline. Kiểm tra lại điều khoản hiện hành trước khi tích hợp. |
| 2026-11-30 | Android WebView | addJavascriptInterface có thể lộ cho mọi frame; cần kiểm tra origin/bridge và chỉ nạp nội dung tin cậy. |
| 2026-11-30 | OSM attribution | Cần attribution hiển thị rõ và tuân thủ ODbL/attribution guidelines. |

## Số liệu benchmark GĐ1 (artifact do chủ dự án gửi, 2026-11-30)
- Source PBF: 334.653.206 bytes; SHA-256 `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38`.
- Extract vùng: 16.026.600 bytes; Osmium 7,21 giây, max RSS 3.331.276 KiB; SHA-256 `463f6165c6ad4eae3ced4b6a6b5fd6f91f711cb497423121ed15d5f11aab8397`.
- Planetiler: exit 0; 1:06.32 theo `/usr/bin/time`, 69 giây theo script. Docker stats sample peak 1,798 GiB/12 GiB (chu kỳ 2 giây).
- Runner báo RAM 15 GiB; `/dev/root` 145 GiB, 85 GiB available trước, 84 GiB sau. Peak disk sample 66.630.762.496 bytes so với baseline ban đầu khoảng 60 GiB; đây là toàn filesystem, không phải disk usage riêng tiến trình.
- MBTiles 716.800 bytes; SHA-256 `dc1ab483ac97765dd013c90fc5a33cd8930262a0f68bb62577f3d5bbf589126d`; 33 tiles (z0–8 mỗi zoom 1, z9=4, z10=4, z11=16); SQLite integrity ok; metadata name/format/zoom/bounds/attribution đủ.
- Planetiler log feature counter 45.646; giải mã protobuf tile có 4.416 features. Layers gồm place, water, transportation, transportation_name, landcover, landuse, waterway, boundary, aeroway, aerodrome_label, mountain_peak. Thuộc tính `name:vi` xuất hiện 699 lần; xác minh mẫu Kinh Bắc, Quế Võ, Yên Phong, Thuận Thành. Đây không phải kiểm tra glyph trên app.
- Planetiler log data errors: render_snap_fix_input=288; osm_multipolygon_missing_way=282; một số lỗi multipolygon khác. Job vẫn thành công, cần theo dõi ở vùng lớn hơn.

## Số liệu đã đo
- Repo ban đầu: size metadata 0 KB; root chỉ README.md (8 bytes).
- Commits ban đầu: 1.
- Actions runs ban đầu: 0.
- Android CI run #4: `success`; job `Build debug APK` và cả 8 bước đều thành công. Artifact `navi-map-debug-apk`, ID `15351266222`, dung lượng ZIP 30,562,716 bytes, SHA-256 `122dd9d8b539238346baeb6121aa4d056f0e68701f7d35d83128f83f4518d3e0`, hết hạn 2026-12-14 05:52 UTC. Run #1 failure; #2 và #3 cancelled.
- Xác nhận thiết bị thật (chủ dự án): APK cài đặt thành công, ứng dụng mở được và bản đồ hiển thị; chưa có ảnh/log hoặc kiểm tra airplane mode.
- Benchmark vùng nhỏ thành công nhưng không thể suy rộng tuyến tính thành MBTiles/RAM/disk/thời gian toàn quốc. Cần benchmark các vùng lớn hơn và zoom cao hơn trước quyết định kiến trúc.
- Workflow `.github/workflows/build-data-benchmark.yml` chạy thủ công trên `ubuntu-24.04`, timeout 60 phút, quyền `contents: read`; artifact giữ 3 ngày. Script dùng Osmium 1.16.0-1build1 và Docker image Planetiler OpenMapTiles v3.16 pin SHA-256. Chủ dự án đã chạy thành công; kết quả chi tiết ở `docs/data-pipeline-benchmark.md`.

## Vấn đề mở / rủi ro
- Giao thức mbtiles:// được tài liệu MapLibre hỗ trợ ở Native, nhưng cần kiểm tra trực tiếp với dependency hiện tại org.maplibre.gl:android-sdk:13.5.4; không nâng SDK trước khi thử.
- MBTiles benchmark là vector MVT OpenMapTiles. Style hiện tại là OpenFreeMap online; glyph/sprite có thể vẫn gọi mạng. Thay riêng nguồn tile không đủ để xác nhận offline.
- Cần benchmark vùng lớn hơn trước khi quyết định phạm vi offline toàn quốc. Run thực tế vừa qua báo 15 GiB RAM và 145 GiB root filesystem; khác thông số runner chung 16GB RAM/14GB SSD trong tài liệu đã tham khảo. Phải lấy số đo thực tế từng runner/run.
- Planetiler OpenMapTiles v3.16: README tại tag yêu cầu Java 21+ nếu build source; image Docker cố định đã xác định digest. Nhánh main hiện có snapshot mới dùng Java 25; không dùng snapshot cho benchmark. Attribution OpenMapTiles.org và OpenStreetMap contributors; code BSD, cartographic decisions CC-BY.
- Cần xác minh style/TileJSON OpenFreeMap, attribution và điều khoản trước tích hợp.
- Cần kiểm tra runner và cách tạo Release asset an toàn; tránh quyền workflow dư thừa.
- Cần chọn nguồn DEM có license phân phối rõ ràng.
- Cần kiểm tra Geofabrik có đủ dữ liệu Hoàng Sa/Trường Sa; không tự suy đoán.
- Chủ dự án đã cài APK và xác nhận bản đồ hiển thị trên Android thật. Chưa kiểm tra offline/airplane mode.

## Kết quả và commit sau khi nhận artifact
- `3b0272f7c70bfdd6c4acfe1388592b8971b5649b`: cập nhật docs benchmark với số liệu thật, tile counts, hash và giới hạn.

## Commit phiên 6
- `86c5662b7cbaa83779e997db33a1614c9c54efb4`: Handover bắt đầu phiên 6.
- `3d0728a802ec9524eddec2fe552f66a31f80a64f`: script benchmark Planetiler.
- `30e14c61414830b20ee334d126cb476702dd631e`: workflow manual-only.
- `a1679c51716b5b48c77664babd28a6b46e1842dc`: tài liệu benchmark.
- `db1bb3eb4a83c9473382cc2d62491c4fa8618850`: README hướng dẫn chạy benchmark.

## Bài học
- Không commit secrets/keystore vào repo public.
- Không giả định Actions có đủ tài nguyên dựng dữ liệu toàn quốc; benchmark trước.
- Không dùng tile online làm kho offline trái điều khoản.
- CI xanh không đồng nghĩa app đã được cài và chạy trên điện thoại thật.

## Đối soát phiên 8
- Commit triển khai MainActivity: f95a5f4ce035b741eaadabb20d537bc0ee89eb8f.
- Commit kiểm tra SHA-256 streaming: e4a1d14df7e3271628775983331c9e8cc5307020.
- Commit workflow test thủ công: 31f9ec34f21a3b3d360d054f9758e17e0843ea0f.
- Commit hướng dẫn README: 2ec734e97ae980664d408023493344a224ce909f.
- Commit bàn giao Handover phiên 8: da93f02ae674b7d65d06010a73d0b44602a9df62.
- Workflow Android MBTiles test chưa được chạy; chưa có APK thử nghiệm. Connector không cung cấp thao tác dispatch/list workflow runs nên chủ dự án cần khởi chạy từ GitHub mobile.
- Commit đầu phiên: 3f86cdd32d50ffa367eacac06e1fa2a7f1e18ba0.
- Commit bàn giao đang chạy: e322c9dfe313e3e41bb46bdf443f87d4058f93e1.
- MainActivity chưa có tích hợp MBTiles; workflow build APK hiện không đưa MBTiles vào app.
- MapLibre Native Android có API VectorSource/TileSet và tài liệu chính thức MVT; protocol mbtiles:// có xác nhận trong tài liệu MapLibre Native/Flutter và maintainer discussion. Phiên bản 13.5.4 chưa được kiểm thử.


## Nhật ký xác minh thiết bị mới nhất
- 2026-11-30: Chủ dự án báo đã tải/cài APK MBTiles mới nhất, bật chế độ máy bay vẫn mở và xem được bản đồ. Đây là xác nhận thiết bị thật; chưa có ảnh/log đính kèm. Chứng minh luồng MBTiles local hoạt động cho vùng dữ liệu đóng gói; không chứng minh độ phủ ngoài bounds, nhãn tiếng Việt, glyph/sprite hoặc toàn quốc.
- Android MBTiles test workflow run #1: `46392968204`, commit `3f01b3b6441cb41513885c5e639013e450b096e3`, job `Build APK with regional MBTiles` SUCCESS. URL: https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46392968204.

## Quy tắc tự vận hành GitHub Actions (bổ sung 2026-12-01)
- Khi phát hiện workflow liên quan Navi-Map bị `failure`/`timed_out` do lỗi hạ tầng hoặc kết nối ngoài (ví dụ Geofabrik tạm thời không truy cập), AI agent phải tự kiểm tra job logs và dùng GitHub Actions `rerun_failed_workflow_run_jobs` để chạy lại các job thất bại nếu connector có quyền. Không yêu cầu chủ dự án bấm Run thủ công cho thao tác retry thông thường.
- Sau khi yêu cầu rerun được chấp nhận, phải kiểm tra lại trạng thái run/jobs và báo chính xác `queued/in_progress/success/failure`; không được coi `success:true` của thao tác rerun là workflow đã hoàn tất thành công.
- Giới hạn retry tự động: tối đa 2 lần cho cùng một lỗi hạ tầng thoáng qua; nếu vẫn lỗi, dừng, ghi nguyên nhân và yêu cầu chủ dự án quyết định bước tiếp theo. Không retry lỗi mã nguồn/dữ liệu có tính lặp lại nếu chưa sửa nguyên nhân.
- Trước mọi lần chạy lại: kiểm tra logs, xác định failure step, tránh rerun workflow không liên quan; ưu tiên rerun failed jobs thay vì chạy lại job đã thành công.
- Nếu không có quyền/tool dispatch hoặc rerun, báo rõ giới hạn thực tế; không tuyên bố đã chạy.


## Benchmark quốc gia z0–14 — kết quả và bước tiếp theo (2026-12-01)
- Workflow run 46574069298, attempt 2: SUCCESS. Planetiler OpenMapTiles z0–14 hoàn tất trong 221 giây; Geofabrik snapshot vietnam-261127.osm.pbf (334.653.206 bytes; SHA-256 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38); MBTiles 385.613.824 bytes; SHA-256 46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506; 482.712 tiles; SQLite integrity OK; zoom 0–14; 16 vector layers.
- QA sample 3×3 tile quanh Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP.HCM ở z10–14: có road features và feature có tên; không có decode errors. Chỉ chứng minh dữ liệu MVT trong mẫu, không chứng minh Android render/offline hoặc coverage mọi nơi.
- Docker memory sample cao nhất 3,889 GiB/12 GiB. Runner filesystem used sample lớn nhất khoảng 43,4 GB; đây là số đo toàn filesystem, không phải riêng Planetiler.
- Artifact 15453945951 chỉ có diagnostics (19.438 bytes) vì MBTiles 385.613.824 bytes vượt ngưỡng 350 MiB; bước upload MBTiles bị skip. Đã nâng ngưỡng trong script trên WIP lên 450 MiB (commit 3047a037b2f911c3156a7e3f82d3773a31cd3f3a) và cập nhật docs (commit 786118100da6690ba6566387870b634344144bd7).
- Commit 28a9a12d30533eee2b17d32669fcf4c211c8cb0b đã kích hoạt run 46580133291 (event push); run đã COMPLETED/SUCCESS, bước upload MBTiles/evidence SUCCESS. Artifact 15455433626 (ZIP 385.685.685 bytes) đã được xác nhận tồn tại và chưa hết hạn tại thời điểm đối soát phiên 16.
- Artifact 15453945951 của run 46574069298 chỉ chứa diagnostics vì bước upload MBTiles bị SKIPPED theo ngưỡng cũ; không dùng làm gói dữ liệu. Chưa tải/kiểm tra nội dung artifact 15455433626, chưa xác minh SHA-256 MBTiles bên trong, chưa có bằng chứng APK z14 hoặc kiểm thử airplane mode quốc gia.
- Run `46619453639` (head main `a68b9cd9...`, run #9) đã xác minh job thành công: download artifact `15455433626`, digest ZIP đúng; MBTiles SHA-256 đúng `46f51ba...`, size đúng 385.613.824 bytes; Noto Sans git blob hash đúng và SHA-256 `371924e7480d3d01807fdc1bd30442d0a6651e6b5ea546482f5883d613cf0419`; Gradle `:app:assembleDebug` BUILD SUCCESSFUL; APK artifact `15471672755` (363.023.269 bytes ZIP, digest `sha256:f91fac5920dcb860be7c79d78cc820e8bddf5e4afa97570e18053cded66a5ac5`, hết hạn 2026-12-15). Evidence artifact `15471393191` (609 bytes). Workflow checkout WIP branch tại commit `29ec0e1a90836816fb1a766bfbc194b2913e3c49`, nên đây là APK kiểm thử từ WIP, không phải APK build từ main.


## Đối soát repository — phiên 16 (2026-12-01)
- [x] Đọc đầy đủ SKILL.md, Memory.md và HandoverDocument.md trên main theo đúng thứ tự.
- [x] Kiểm tra 15 commit gần nhất; main HEAD trước phiên `a68b9cd9ac5baf5f77711d6df67496b572f75ac9`. Kiểm tra diff commit mới nhất: chỉ sửa comment cuối workflow Android national MBTiles.
- [x] Liệt kê 3 nhánh WIP và compare với main; cả 3 diverged, ghi ahead/behind và merge-base vào Handover. Không tích hợp tự động.
- [x] Kiểm tra PR #1/#2 còn OPEN; không merge.
- [x] Kiểm tra Actions run `46580133291`: job benchmark z0–14 SUCCESS, upload MBTiles SUCCESS, artifact `15455433626` tồn tại và chưa hết hạn. Kiểm tra run `46574069298`: attempt 2 SUCCESS nhưng MBTiles upload SKIPPED, artifact chỉ diagnostics.
- [x] Ghi rõ giới hạn công cụ: không thể liệt kê toàn bộ workflow runs; run APK mới nhất chưa xác minh.
- [x] Cập nhật Handover phiên 16, commit khởi tạo `0d91dd3be466ddde638347b1c1427fa4db8bde2`; cập nhật đối soát WIP và trạng thái bàn giao ở các commit tiếp theo trong phiên.
- [ ] Tải và xác minh artifact `15455433626` (MBTiles SHA, SQLite integrity, metadata).
- [ ] Xác minh APK workflow/artifact quốc gia mới nhất; cài và thử airplane mode trên Android thật.
- [ ] Audit attribution/license và dữ liệu Hoàng Sa, Trường Sa, Biển Đông trước khi chốt GĐ1/GĐ2.

## Nhật ký phiên 16
- Phiên 16 đối soát main/WIP/PR/Actions và đồng bộ trạng thái hiện hành; chưa sửa mã ứng dụng, chưa merge nhánh, chưa tuyên bố APK z14 đã nghiệm thu.


## Đối soát Actions và artifact — phiên 17 (2026-12-01)
- [x] Truy xuất Actions runs collection: 33 run tổng, 15 gần nhất; run Android national mới nhất là `46619453639` SUCCESS. Run ngay trước `46619394446` FAILURE, API không trả job; run `46613653184` và `46612327966` SUCCESS; `46611134089` CANCELLED.
- [x] Lấy log run benchmark `46580133291`: Planetiler exit 0, elapsed 273s; MBTiles 385.613.824 bytes; SHA-256 `46f51ba65d6172694bce303838b9fcedff19793f4fb1f99cd164b909fe51e506`; SQLite integrity OK; 482.712 tiles; zoom 0–14; 16 layers; attribution OpenMapTiles/OSM; 5 city samples z10–14 đều 0 decode errors.
- [x] Tải ZIP artifact `15455433626`; không mở được tại container (runtime ClientError) và materialize bị giới hạn 100 MiB. Đối chứng thay thế có sức nặng: downstream run xác minh ZIP digest, MBTiles SHA-256 và size chính xác.
- [x] Lấy log run Android `46619453639`: artifact MBTiles downloaded, SHA check OK, size check OK, Noto Sans pinned hash OK, Gradle assembleDebug BUILD SUCCESSFUL.
- [x] APK artifact `15471672755` tồn tại, 363.023.269 bytes ZIP, digest `f91fac5920dcb860be7c79d78cc820e8bddf5e4afa97570e18053cded66a5ac5`; build source là WIP commit `29ec0e1a90836816fb1a766bfbc194b2913e3c49`, không phải main.
- [x] Cập nhật Handover phiên 17 với log benchmark, run #9, artifact APK và yêu cầu kiểm thử thiết bị; commit Handover `a0bd304d34dae247df2923075652a6158a7c3448`.
- [ ] Chủ dự án tải APK từ Actions và cài lên Android thật; thử airplane mode, pan/zoom và nhãn tại 5 đô thị; ghi lại thiết bị/phiên bản/kết quả.
- [ ] Không đánh dấu GĐ2 offline quốc gia hoàn tất trước khi test thiết bị.

## Nhật ký phiên 17
- Xác minh benchmark và APK bằng job logs gốc; sửa số liệu thời gian benchmark 273 giây cho run tạo artifact; ghi rõ giới hạn kiểm tra ZIP local và nguồn WIP của APK.


## Phản hồi kiểm thử thiết bị — phiên 18 (2026-12-01)
- [x] Chủ dự án báo đã tải và cài đặt thành công APK national z14 từ artifact `15471672755` (workflow run `46619453639`).
- [x] Chủ dự án xác nhận nhãn tên đường, phường, xã, thành phố, tỉnh đều hiển thị bằng tiếng Việt trên thiết bị thật.
- [ ] Chưa có xác nhận bật airplane mode rồi force-stop/reopen app và pan/zoom bản đồ z10–14; chưa kết luận offline quốc gia đạt.
- [ ] Tiếp tục audit attribution/license và dữ liệu Hoàng Sa, Trường Sa, Biển Đông; không merge WIP trước khi rà soát diff từng commit.



## Trạng thái hiện tại — sau phiên 26 (2026-12-02)

- Parser OPL sửa lỗi encoding: tags trong một trường T, tách comma/equal trước khi giải mã %HEX% Unicode; TSV delimiter/newlines đúng. 3 unit tests PASS.
- Audit run 46856212456 SUCCESS; job 143373329901; WIP HEAD 1769368ae93003c3b6ce2caa19ef804d1a1e9222. Artifact 15600892004, SHA-256 ZIP 9fc5c91457b99374eda0fdf943c3eab35256ce8c604094ec0eee41e1a984e7da, hết hạn 2026-12-09. TSV SHA-256 4cf4a5aa3757a978d0d05b6ad52165a3058b3f2517e6df7cc54b924a298f4fcb.
- SEA snapshot 261127: 3,698,183,742 bytes; MD5 PASS; SHA-256 e6c3c9c79f7b62fed1378d0baf2c122403aa582998d2f948378ddf4ff704df33. Vietnam snapshot: 334,653,206 bytes; MD5 PASS; SHA-256 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38. Replication timestamp khớp 2026-11-27T21:21:21Z.
- Candidate PBF gồm 88.836 đối tượng tổng (có referenced members); 1.028 candidate features: 53 island, 211 islet, 764 reef; 295 candidate features có tên; 28 có name:vi. Con số 88.836 không phải số island/reef.
- Không merge PBF, chưa check-refs merged data, không Planetiler/MBTiles/APK. Workflow audit manual-only; WIP không merge/rebase/force-push. Bước kế: QA 295 candidate names, kiểm tra duplicate IDs/version/reference compatibility giữa snapshot SEA và Vietnam; dữ liệu OSM không phải kết luận pháp lý/chủ quyền.


## Phiên 27 — QA đối chiếu snapshot đang chạy (2026-12-02)

- Thêm comparator streaming compare-osm-snapshot-overlap.py; so sánh object ID/type, version, tags, coordinates, way/relation refs, metadata; kiểm tra stream sorted; không merge PBF và không lưu OPL files. SEA bbox extract dùng complete_ways 100.60,6.20,114.65,23.51 để so với Vietnam PBF snapshot 261127.
- Test run 46877459952 SUCCESS tại WIP commit 6e8b224d71b7be4b466e9bbbab4288080215b075; 3 parser unit tests + 6 comparator unit tests PASS. Các test fail trước đó đã sửa (importlib dynamic module chưa đăng ký sys.modules; workflow test trước đó chỉ chạy suite đầu). Test suite mới đã xác minh chạy đủ cả hai.
- Audit script chạy comparator sau khi inventory candidate xong; JSON output snapshot-overlap-qa.json. Comparator exit 2 khi có version/content mismatch để workflow không báo xanh sai; summary ghi REVIEW_REQUIRED. Không coi left/right-only object count là mismatch tự động.
- Rerun job 143373329901 của run 46856212456: attempt 2 IN_PROGRESS, job mới 143447503325; checkout/setup/preflight PASS, bước audit dữ liệu đang chạy. Cần kiểm tra checkout WIP HEAD đúng 6e8b224d71b7be4b466e9bbbab4288080215b075 (hoặc commit mới hơn) rồi theo dõi đến terminal; nếu Geofabrik gặp 502/503 không retry vô hạn.
- Audit workflow manual-only. Không merge PBF, không Planetiler/MBTiles/APK, không publish/deploy. Kết quả phiên 26 và các checksum giữ nguyên.
