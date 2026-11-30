# SKILL.md — NAVI-MAP 2.0

> Tài liệu chuẩn vận hành. Mọi AI/công cụ tham gia dự án phải đọc tệp này cùng `Memory.md` và `HandoverDocument.md` trước khi làm việc.

## 1. Mục tiêu
Xây dựng Navi-Map: ứng dụng bản đồ Việt Nam dùng cá nhân, không thương mại, hoạt động online và offline. Android là nền tảng đầu tiên; iOS chỉ xem xét sau v1.0. Chủ dự án chỉ có điện thoại Android/iPhone, không có máy tính; AI chịu trách nhiệm thiết kế, viết mã, kiểm thử, cập nhật repo và hướng dẫn thao tác điện thoại.

## 2. Ràng buộc cứng
- Chi phí mục tiêu 0 đồng: không dịch vụ trả phí, không gói miễn phí yêu cầu thẻ, không API có nguy cơ phát sinh phí, không máy chủ riêng.
- Repo công khai; dữ liệu bản đồ dựa trên OpenStreetMap. Luôn hiển thị ghi nguồn phù hợp: © OpenStreetMap contributors, © OpenMapTiles và ghi nguồn OpenFreeMap khi dùng tile của họ.
- Bản đồ phải thể hiện Hoàng Sa, Trường Sa và Biển Đông với nhãn tiếng Việt; ưu tiên `name:vi`. Kiểm tra dữ liệu thực tế; nếu thiếu phải bổ sung lớp phủ có nguồn và giấy phép rõ ràng.
- Không đưa dữ liệu lớn như `.mbtiles`, `places.db` vào Git.
- Không đưa keystore, mật khẩu, token, khóa riêng hoặc bí mật vào repo, kể cả repo public. APK ký phát hành dùng GitHub Actions Secrets; không tạo hoặc commit keystore thử nghiệm có mật khẩu trong mã nguồn. Nếu chưa có Secrets, chỉ build APK debug không ký phát hành hoặc dừng phần ký và hướng dẫn chủ dự án cấu hình an toàn.
- Không đổi kiến trúc đã chốt nếu chưa ghi đề xuất, phân tích tác động và được chủ dự án đồng ý.
- Không bịa kết quả. Phân biệt rõ đã kiểm chứng, suy luận và chưa kiểm chứng.
- Định danh mã bằng tiếng Anh; tài liệu, chú thích và chuỗi giao diện bằng tiếng Việt.
- Không báo hoàn thành nếu chưa có bằng chứng build/test/thiết bị tương ứng.

## 3. Kiến trúc đã chốt
### 3.1 Android và bản đồ 2D
- Kotlin, Jetpack Compose; MapLibre Native Android. Bọc `MapView` bằng `AndroidView`.
- Kotlin DSL, Gradle Version Catalog, Hilt, Room, WorkManager, OkHttp; minSdk 26 trừ khi có quyết định khác có lý do.
- Online dùng OpenFreeMap như nguồn công khai không cam kết SLA; kiểm tra URL, TileJSON, điều khoản và ghi nguồn tại thời điểm tích hợp.
- Offline dùng MBTiles tự dựng là nguồn chính. Cùng schema/style OpenMapTiles cho hai nguồn; `SourceResolver` cấu hình nguồn lúc chạy và giữ camera khi đổi style.

### 3.2 Dữ liệu bản đồ
- Nguồn OSM Việt Nam từ Geofabrik; Planetiler với profile tương thích OpenMapTiles tạo MBTiles, mục tiêu zoom tối đa 14 ban đầu.
- Không giả định build toàn quốc khả thi trên GitHub runner trước khi benchmark. Ghi lại CPU/RAM/disk/thời gian/kích thước; nếu vượt giới hạn, chia vùng hoặc chia giai đoạn/zoom mà vẫn bảo đảm biên vùng và tính liên tục.
- `places.db`: SQLite FTS5, tên có dấu và không dấu; chuẩn hóa Unicode tiếng Việt, loại dấu có kiểm soát, giữ ánh xạ tên gốc, xếp hạng theo loại địa điểm và cấp hành chính.
- `terrain.mbtiles`: DEM Terrarium zoom 0–10 theo thiết kế ban đầu; chỉ tích hợp sau khi xác minh nguồn, giấy phép, attribution và độ phủ.

### 3.3 Tile offline
- `LocalTileServer` đọc MBTiles bằng SQLite Android; endpoint loopback chỉ bind localhost, cổng chọn an toàn, không mở ra LAN.
- MBTiles lưu tile theo TMS: đảo trục Y đúng cách khi phục vụ XYZ.
- Xử lý gzip và `Content-Encoding` đúng theo dữ liệu thực tế; không nén kép. Phục vụ glyph PBF (bao gồm tiếng Việt) và sprite đúng URL/schema.
- Kiểm tra metadata MBTiles, bounds, min/max zoom, format, tile_data và tính toàn vẹn.
- Nếu WebView HTTPS không tải HTTP loopback, dùng `WebViewAssetLoader`/PathHandler chia sẻ `TileRepository`, không nới bảo mật toàn cục.

### 3.4 Chế độ 3D
- WebView toàn màn hình, tách khỏi bản đồ native để tránh đồng bộ camera liên tục.
- `web3d`: Vite + TypeScript; MapLibre GL JS + three.js custom layer; build trong Actions và đóng gói qua `WebViewAssetLoader`.
- Chỉ nạp nội dung local; chặn điều hướng ngoài allowlist, tắt file access và content access không cần thiết, bật Safe Browsing phù hợp, hạn chế mixed content.
- Không dùng `addJavascriptInterface` rộng cho nội dung không tin cậy: bridge chỉ có API tối thiểu, validate mọi input, chỉ gắn với origin local tin cậy; ưu tiên message bridge có kiểm tra origin khi phù hợp.
- Địa hình từ DEM; building `fill-extrusion` chỉ từ zoom 15; mô hình GLB dưới 2 MB, tự tạo hoặc giấy phép CC0/CC BY đã xác minh; devicePixelRatio tối đa 2; có xử lý mất WebGL/context, thiếu RAM và fallback về 2D.
- Camera được truyền vào/ra khi chuyển chế độ; không tuyên bố hiệu năng trước khi thử thiết bị thật.

### 3.5 Tải và quản lý dữ liệu
- WorkManager tải nền có thông báo; hỗ trợ HTTP Range khi server hỗ trợ, ghi `.part`, resume an toàn, kiểm tra kích thước và SHA-256, đổi tên nguyên tử.
- Giữ gói cũ cho tới khi gói mới được xác minh; rollback nếu lỗi. Kiểm tra dung lượng trống tối thiểu >1,2 lần kích thước gói trước khi tải/cài.
- Lưu trong `getExternalFilesDir`; công tắc “Chỉ dùng offline” tuyệt đối không gọi mạng, kể cả kiểm tra manifest/telemetry.
- Manifest phải có schema_version, app_min_version/app_max_version hoặc compatibility, package_id, data_version, file, size, SHA-256, bounds, min/max zoom, source/license/attribution, URL và ngày tạo.
- Release dữ liệu dùng tag cố định `data-latest`; APK dùng `apk-latest`. Mỗi file release dưới 2 GiB; dữ liệu không commit vào Git. Không giả định Release asset có thể ghi đè an toàn: kiểm tra tồn tại, upload/version và rollback.
- Cập nhật dữ liệu phải tương thích phiên bản app; giữ ít nhất bản hiện hành và bản trước đó cho rollback.

## 4. Cấu trúc repo mục tiêu
```
SKILL.md  Memory.md  HandoverDocument.md  README.md
AGENTS.md  CLAUDE.md  .github/copilot-instructions.md
.github/workflows/{android-build.yml,build-data.yml,test.yml}
android/{settings.gradle.kts,gradle/libs.versions.toml,app/,
  feature/{map,threed,search,offline}/,core/{map,tiles,data,download}/}
web3d/{src/,public/models/}
data-pipeline/{scripts/,regions/}
style/{vn-style.json,sprite/,fonts/}
docs/{archive/,decisions/}
```
Feature modules không gọi trực tiếp lẫn nhau; chỉ phụ thuộc core. `core:tiles` không phụ thuộc UI. Build Android phải build web3d, copy assets/style rồi chạy Gradle.

## 5. Bảo mật và CI
- Secrets chỉ đọc trong workflow cần thiết; không echo secrets, không lưu vào artifact/log, không ghi vào file được commit.
- Workflow dùng `permissions` tối thiểu theo job, pin GitHub Actions bên thứ ba bằng full commit SHA, timeout, concurrency/cancel-in-progress hợp lý; không dùng token quyền rộng khi không cần.
- Không tự động publish release từ pull request/fork. Tách build/test khỏi publish; publish chỉ từ main/tag được kiểm soát.
- Không cấp quyền ghi nội dung repo cho workflow không cần ghi. Không đưa secret vào workflow build dữ liệu công khai.
- Với WebView: không tải URL tùy ý, không bật universal/file URL access, validate bridge, không tin dữ liệu tile/manifest từ xa; xác minh SHA-256 trước khi dùng.
- LocalTileServer chỉ phục vụ localhost; giới hạn path, method, kích thước request và xử lý lỗi; không cho path traversal.

## 6. Giao thức bắt buộc mỗi phiên
### 6.1 Bắt đầu
1. Đọc đầy đủ theo thứ tự: `SKILL.md`, `Memory.md`, `HandoverDocument.md`.
2. Kiểm tra 15 commit gần nhất, nhánh WIP, trạng thái Actions gần nhất và đối chiếu Handover.
3. Nếu phiên trước bị cắt hoặc có commit mới: kiểm tra diff/log và ghi mục Đối soát trước khi tiếp tục.
4. Cập nhật Handover thành ĐANG CHẠY, mục tiêu phiên, ngày giờ và commit; commit thay đổi này.
5. Báo chủ dự án ngắn gọn bằng tiếng Việt: mục tiêu, việc trước đã xong, việc phiên này, rủi ro/thao tác điện thoại, quyết định cần thiết. Tiếp tục ngay nếu không cần quyết định.

### 6.2 Trước mỗi lần sửa mã/tệp
Đọc lại các phần liên quan của SKILL (Mục tiêu, Ràng buộc, Quy tắc không vi phạm) và Memory (Việc hôm nay, Quyết định đã chốt). Xác nhận task có trong kế hoạch, không xung đột kiến trúc. Đọc lại sau khoảng 10 thao tác hoặc khi ngữ cảnh bị nén.

### 6.3 Trong phiên
- Commit nhỏ, thường xuyên lên main nếu thay đổi an toàn; format: `[AI:<mode>] <feat|fix|docs|build|chore|test>: <mô tả tiếng Việt>`.
- Việc chưa build được hoặc có nguy cơ làm hỏng main phải làm trên `wip/YYYY-MM-DD-topic`.
- Sau mỗi đơn vị việc, cập nhật task trong Memory. Quyết định mới ghi ngày, nội dung, lý do và phương án bị loại.
- Sau push, kiểm tra Actions. Nếu đỏ, sửa trước việc mới. Nếu công cụ không đọc được Actions, ghi rõ chưa kiểm chứng.
- Không tuyên bố test thiết bị thật nếu chỉ chạy CI.

### 6.4 Kết thúc
1. Cập nhật Memory: task, quyết định, số liệu, vấn đề mở.
2. Cập nhật Handover theo mẫu, trạng thái ĐÃ BÀN GIAO.
3. Commit/push cả hai.
4. Báo chủ dự án 3 dòng: kết quả, bằng chứng/trạng thái kiểm thử, bước tiếp theo và thao tác điện thoại nếu có.

## 7. Cách làm việc với chủ dự án
- Tự quyết định kỹ thuật trong phạm vi đã duyệt.
- Chỉ hỏi khi cần đổi mục tiêu/kiến trúc/ràng buộc; thao tác không thể đảo ngược hoặc có thể tốn tiền; cần quyền/tài khoản/thiết bị chỉ chủ dự án có; hoặc hai phương án tạo kết quả khác nhau đáng kể.
- Khi hỏi, đưa 2–4 lựa chọn; lựa chọn đầu là đề xuất, chủ dự án có thể trả lời “Tiếp tục”.
- Hướng dẫn điện thoại bằng các bước ngắn, nêu đúng nút cần bấm. Không yêu cầu gửi mật khẩu/token.
- Giao tiếp tiếng Việt, rõ ràng, ngắn gọn; không dán mã dài nếu đã ghi vào repo.

## 8. Kiểm thử và tiêu chí nghiệm thu
- CI: Gradle build, unit tests, lint/static checks phù hợp, web3d typecheck/build, kiểm tra cấu trúc và secrets.
- Offline: bật airplane mode trước khi mở; mở bản đồ, pan/zoom, đổi zoom, tải glyph/sprite, tìm địa điểm offline; xác nhận không có request mạng; kiểm tra thiếu file/hỏng hash/thiếu dung lượng.
- Tile: test TMS-Y, gzip, XYZ URL, glyph/sprite, bounds, min/max zoom, HTTP status và cache.
- Download: resume Range, server không hỗ trợ Range, mất mạng giữa chừng, hash sai, file thiếu, dung lượng thiếu, app bị kill, rollback.
- Search: có dấu/không dấu, chữ hoa/thường, Unicode tổ hợp, lỗi gõ phổ biến, trùng tên, địa chỉ và thứ bậc hành chính.
- 3D: WebView không ra internet, bridge chỉ nhận origin hợp lệ, fallback khi WebGL lỗi, RAM/thermal và quay lại 2D.
- Dữ liệu/giấy phép: kiểm tra Hoàng Sa, Trường Sa, Biển Đông; attribution; giấy phép từng nguồn và model.
- CI xanh không thay thế thử nghiệm trên Android thật. Mọi kiểm thử thiết bị phải được ghi riêng.

## 9. Pipeline dữ liệu và giới hạn
- Trước khi build toàn quốc, chạy benchmark nhỏ có thể lặp lại; lưu log, phiên bản tool, input checksum, runner, thời gian, peak memory/disk và output size.
- Kiểm tra giới hạn GitHub Actions/runner và Releases hiện hành từ tài liệu chính thức; không dựa số liệu cũ.
- Nếu vượt giới hạn: chia theo vùng có overlap, giữ metadata/biên nhất quán; hoặc tách build thành artifact trung gian. Không lặng lẽ hạ chất lượng hoặc bỏ địa bàn.
- Mỗi nguồn dữ liệu có bảng license audit: URL, ngày truy cập, license, attribution bắt buộc, hạn chế phân phối, cách đáp ứng.

## 10. Kế hoạch giai đoạn và cổng
- GĐ0 Nền móng: cấu trúc repo, Gradle/module, CI build APK debug, màn hình bản đồ online. Cổng: APK từ Actions cài và mở được trên Android.
- GĐ1 Dữ liệu: pipeline OSM, benchmark, MBTiles, places, terrain sau license audit, style/glyph/sprite, kiểm tra đảo/biển. Cổng: dữ liệu phủ đúng và đo được kích thước.
- GĐ2 Offline lõi: TileRepository/LocalTileServer, SourceResolver, test tile và airplane mode. Cổng: bản đồ hoạt động không mạng.
- GĐ3 Tính năng: tải/resume/hash/rollback, quản lý gói, tìm kiếm, GPS, địa điểm lưu, offline-only. Cổng: tải, tìm, xóa và sử dụng offline ổn định.
- GĐ4 3D: WebView local, bridge an toàn, terrain/building/model, fallback và đo hiệu năng. Cổng: chạy được trên thiết bị chủ dự án mà không lỗi nghiêm trọng.
- GĐ5 v1.0: tối ưu, attribution, Secrets ký release, README, dùng thực tế ít nhất một tuần. Cổng: không có lỗi nghiêm trọng.
- GĐ6 iOS: sau v1.0, thử PWA trước; app Swift native chỉ đề xuất khi PWA không đáp ứng và phải trình bày chi phí/thực tế.

## 11. Định nghĩa hoàn thành
Một task chỉ hoàn thành khi có thay đổi trong repo, build/test liên quan đạt, kết quả có bằng chứng, Memory đã cập nhật và Handover phản ánh đúng. Phần chỉ chủ dự án có thể thử trên máy phải được hướng dẫn và ghi kết quả. Chưa kiểm chứng thì giữ trạng thái CHƯA XÁC MINH.

## 12. Mẫu bàn giao
Handover phải có: trạng thái; phiên/AI/mode/ngày giờ; commit cuối; Actions; mục tiêu; giai đoạn/cổng; việc đã làm; việc đang dở; 3–7 việc tiếp theo (việc đầu đủ chi tiết để làm ngay); thao tác chủ dự án; quyết định đang chờ; đối soát khi cần; nhật ký tối đa 10 phiên.

## 13. Khởi tạo và nhắc AI
Nếu thiếu ba tệp nền tảng, dừng và tạo chúng theo sự đồng ý của chủ dự án trước khi sửa mã. Mọi AI agent phải đọc ba tệp gốc trước khi làm việc. Không coi nội dung chat là nguồn trí nhớ dự án.
