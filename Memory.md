# Memory.md — Navi-Map

## Trạng thái hiện tại
- Ngày khởi tạo: 2026-11-30.
- Giai đoạn: GĐ1 — tích hợp dữ liệu MBTiles. Benchmark vùng nhỏ thành công; APK MBTiles mở offline trên Android thật trong phạm vi gói thử nghiệm. Chưa có MBTiles chi tiết toàn quốc. Chủ dự án đính chính tên đường tiếng Việt chỉ hiển thị tại Bắc Giang; Bắc Ninh và các tỉnh/thành khác chưa hiển thị.
- Trạng thái repo lúc khởi tạo: public; nhánh mặc định `main`; trước phiên khởi tạo chỉ có 1 commit `Initial commit`; README ban đầu chỉ có tiêu đề `# vn-map`.
- Ba tài liệu nền tảng đã được tạo và xác minh đọc lại từ nhánh main theo sự đồng ý của chủ dự án. Đã bổ sung hướng dẫn cho AI agents, README và thư mục khung GĐ0.
- Đã tạo mã Android khởi tạo, workflow CI và tích hợp style online. CI run #4 build APK debug thành công. Chủ dự án xác nhận đã tải APK, cài đặt thành công trên Android thật và bản đồ hiển thị. GĐ0 đã qua cổng kiểm tra; chưa có dữ liệu offline.
- Run #1 thất bại do SDK platform 37; cấu hình đã chuyển sang SDK 36 và Compose BOM 2026.06.01. Run #4 trên commit `3e3ed009141e3bca86f7bfcbe62858218d956955` hoàn tất success.

## Việc hôm nay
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


## Đính chính kiểm thử nhãn đường và chuẩn bị benchmark toàn quốc — 2026-12-01
- Chủ dự án đính chính kết quả thiết bị: tên đường tiếng Việt chỉ hiển thị ở Bắc Giang; Bắc Ninh cũng chưa hiển thị, tương tự Hà Nội, Đà Nẵng, TP. Hồ Chí Minh và các tỉnh/thành khác. Không dùng ghi nhận cũ rằng Bắc Ninh có nhãn đường.
- Đã tạo nhánh `wip/2026-12-01-national-benchmark` từ main để tách riêng pipeline benchmark toàn quốc khỏi PR font Noto Sans #1.
- Đã thêm `data-pipeline/scripts/benchmark-planetiler-national.sh`: tải snapshot Geofabrik cố định, kiểm tra MD5 + SHA-256, đọc bounds từ PBF, chạy Planetiler trực tiếp trên toàn bộ PBF (không cắt vùng), zoom 0–11, 4 threads, heap 8 GiB, container 12 GiB; đo thời gian/RAM/disk và kiểm tra MBTiles.
- Đã thêm `data-pipeline/scripts/inspect-national-mbtiles.py`: kiểm tra SQLite/metadata/tile counts và giải mã MVT để đếm layer `transportation_name`, feature có tên và `name:vi` trong cửa sổ 3×3 tiles z10/z11 tại Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng, TP.HCM.
- Đã thêm workflow manual-only `.github/workflows/build-data-national-benchmark.yml`, timeout 180 phút, quyền `contents: read`, không secrets, không publish. MBTiles chỉ đính kèm artifact nếu <=350 MiB; nếu lớn hơn chỉ upload diagnostics để hạn chế dùng quota artifact.
- Đã cập nhật `docs/data-pipeline-benchmark.md` và README hướng dẫn chạy từ GitHub mobile.
- Trạng thái: mã/workflow mới được ghi lên nhánh WIP; **chưa chạy benchmark toàn quốc**, chưa có kết quả RAM/disk/time/size hoặc kiểm chứng nhãn đường ngoài Bắc Giang.
- Cấu hình zoom 0–11 là benchmark quốc gia bước đầu. Chỉ quyết định mở rộng zoom 12–14 sau khi đo thực tế; không tuyên bố đây là bộ dữ liệu điều hướng chi tiết hoàn chỉnh.


## PR benchmark toàn quốc — 2026-12-01
- Đã mở PR #2 dạng Draft: https://github.com/ThanhTaxiXanh/Navi-Map/pull/2, base `main`; PR đã được cập nhật thêm commits tài liệu/workflow. PR tách biệt với PR #1 thử nghiệm font.
- Kiểm tra tĩnh tại môi trường làm việc: `bash -n` cho script benchmark thành công; `python3 -m py_compile` cho script QA thành công; workflow YAML parse thành công bằng PyYAML. Đây không phải GitHub Actions run và không xác minh Planetiler thực tế.
- Workflow toàn quốc chưa được dispatch; chưa có artifact, số đo hoặc kết luận coverage. Chờ chủ dự án chạy thủ công từ GitHub mobile.
- Runner GitHub standard public hiện được tài liệu chính thức mô tả là 4 vCPU/16 GB RAM/14 GB SSD; một benchmark trước đây quan sát filesystem lớn hơn nhiều. Vì vậy workflow ghi số đo thực tế từng run và có disk preflight, không giả định dung lượng cố định.


## Workflow dispatch trên default branch — 2026-12-01
- Đối soát tài liệu GitHub Actions: workflow `workflow_dispatch` chỉ nhận event khi file workflow tồn tại trên default branch. Vì vậy không thể chỉ để workflow trong nhánh PR WIP rồi yêu cầu chủ dự án chạy nó từ nhánh đó.
- Đã thêm workflow dispatch an toàn vào `main` (commit `9811f45053186a4ad888f890905d1a18ba0dc37f`), chỉ có quyền `contents: read`, không secrets, không tự chạy theo push. Workflow nhận input `source_ref` và checkout script từ nhánh WIP.
- Đã đồng bộ workflow trên nhánh WIP (commit `78e41a1eaae754c53fe30fa8c6d98e4388e9fb95`). Hướng dẫn README/docs đã sửa: chọn branch `main`, input `source_ref=wip/2026-12-01-national-benchmark`.
- Nguồn: https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow


## Hoàn thiện dispatch và trạng thái bàn giao — 2026-12-01
- Xác nhận workflow `workflow_dispatch` chỉ nhận event khi file có mặt trên default branch theo tài liệu GitHub chính thức.
- Workflow trigger trên `main` được bổ sung input `source_ref`, checkout mã từ nhánh WIP; commit tạo file `9811f45053186a4ad888f890905d1a18ba0dc37f`, hardening checkout `persist-credentials: false` ở commit mới nhất `ed726c17169572b393d8ebd6d60fe7ef987b31a0`.
- Workflow trên nhánh WIP đồng bộ với main, commit mới nhất `bd91693c4662e6a79c1f842a3b8e160c67b7059d`.
- README/docs hướng dẫn chủ dự án chọn branch `main`, input `source_ref=wip/2026-12-01-national-benchmark`.
- PR #2 OPEN + DRAFT + mergeable; nhánh WIP có lịch sử phân kỳ nhẹ do trigger manual được thêm vào main sau khi tạo nhánh; PR vẫn mergeable và nội dung workflow ở main/WIP đã được xác nhận giống nhau. PR #1 font vẫn Draft riêng.
- Chưa dispatch workflow; chờ chủ dự án khởi chạy. Không có benchmark result/artifact ở thời điểm bàn giao.

- Sửa bước tổng hợp RAM container để quy đổi chính xác `GiB`/`MiB`/`KiB`; script benchmark hiện ở commit `23aa8990273fc7b248d9c4a4591beafdf6a7dfc8`.


## Kết quả benchmark toàn bộ Vietnam PBF — 2026-12-01
Workflow run #1 hoàn tất SUCCESS (run ID 46539680700); artifact navi-map-national-benchmark, ID 15435852771. ZIP đã được tải và kiểm tra trực tiếp.
- Nguồn: Geofabrik snapshot vietnam-261127.osm.pbf, 334.653.206 bytes; SHA-256 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38.
- PBF data bounds: 100.606793,6.218352,114.640789,23.502469. Đây là bounds của Geofabrik Vietnam regional extract, không phải xác nhận đầy đủ ranh giới pháp lý/đảo.
- Planetiler OpenMapTiles v3.16, z0–11, 4 threads, JVM heap 8 GiB, Docker cap 12 GiB; exit 0, 155 giây.
- MBTiles: 31.051.776 bytes (~29,6 MiB), SHA-256 66d51c4a2873d2e1db52d21bccbb60fc40c6093d6982d1c32fe0acaf1491aa7d; 8.386 tiles. Zoom counts: z0=1, z1=1, z2=1, z3=1, z4=4, z5=9, z6=16, z7=42, z8=138, z9=471, z10=1.636, z11=6.066. SQLite integrity ok; metadata đủ; 13 vector layers gồm transportation_name.
- QA cửa sổ 3×3 tile ở z10/z11: Bắc Giang 328/138 named road features; Bắc Ninh 386/241; Hà Nội 386/302; Đà Nẵng 54/47; TP.HCM 209/162. Tất cả 10 mẫu có 0 decode errors. named_features là feature có ít nhất một trong name, name:vi, name:latin, ref; không đồng nghĩa mọi nhãn đều là tên tiếng Việt.
- Riêng thuộc tính name:vi ít xuất hiện (2–29 feature mỗi cửa sổ); nhiều nhãn địa phương có thể nằm trong name. Style Android hiện ưu tiên name:vi rồi fallback name, do đó số name:vi thấp không tự chứng minh thiếu tên tiếng Việt.
- Tài nguyên: mẫu Docker stats lớn nhất thực tế là 2.949 GiB/12 GiB. Script ban đầu báo sai 1024 GiB vì awk nhận diện GiB cả ở mẫu số / 12GiB khi giá trị đầu là 1024MiB. Đã sửa parser trong script trên nhánh WIP để chỉ đọc unit của trường đầu tiên; kết quả đúng xấp xỉ 2.949 GiB. Đây là số đo lấy mẫu 5 giây, không phải peak kernel chính xác.
- Runner root filesystem: 145 GiB; used trước download 37 GiB, trước Planetiler 38 GiB, sau job 39 GiB; mẫu used cao nhất 42.501.066.752 bytes. Mức tăng so với trước Planetiler khoảng 4,5 GB; đây là mức dùng toàn filesystem, không phải phân bổ riêng chính xác cho Planetiler.
- Planetiler data counters: render_snap_fix_input=10.635, osm_multipolygon_missing_way=783, osm_boundary_missing_way=78, cùng một số sửa hình học khác. Job vẫn thành công; cần lưu ý khi QA polygon/ranh giới.

### Kết luận kỹ thuật
1. ĐẠT: Có thể xử lý toàn bộ Geofabrik Vietnam PBF ở zoom 0–11 trên runner này trong 155 giây, không gặp OOM/disk failure; MBTiles đầu ra hợp lệ và nhỏ hơn ngưỡng artifact.
2. ĐẠT MỘT PHẦN: Dữ liệu đường có tên đã tồn tại trong các mẫu ở cả 5 đô thị. Vì vậy không nên tiếp tục quy lỗi chung cho thiếu dữ liệu nguồn hoặc chỉ riêng font Noto Sans.
3. CHƯA ĐẠT: Chưa chứng minh tên đường hiển thị trên Android ở 5 đô thị; đây mới là kiểm tra nội dung MVT. Cần build APK với MBTiles quốc gia và kiểm thử thiết bị ở các vị trí/zoom tương ứng.
4. Zoom 0–11 chỉ là lớp nền/overview; chưa đủ điều hướng chi tiết. Bước tiếp theo là tích hợp artifact quốc gia vào APK thử nghiệm, kiểm tra style, glyph/font, zoom và khả năng pan/zoom offline. Sau đó mới benchmark z12–14 hoặc phân vùng nếu cần.
5. Không được tuyên bố phủ đầy đủ Hoàng Sa/Trường Sa hoặc ranh giới pháp lý từ bounds của Geofabrik extract này.

Run: https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46539680700
Artifact: https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46539680700/artifacts/15435852771


### Đối chiếu thuộc tính tên đúng theo style Android
Đã giải mã trực tiếp MVT trong artifact (không chỉ dựa trên bộ đếm named_features). Số feature có thuộc tính name trong cửa sổ 3×3:
- Bắc Giang: z10=165, z11=94.
- Bắc Ninh: z10=186, z11=126.
- Hà Nội: z10=186, z11=156.
- Đà Nẵng: z10=34, z11=36.
- TP.HCM: z10=131, z11=111.
Các mẫu đều có chuỗi tên tiếng Việt trong thuộc tính name, ví dụ Đường Giáp Hải, Nguyễn Tất Thành, Đường Lạc Long Quân, Đường Tránh Nam Hải Vân-Túy Loan, Phan Văn Khải. Thuộc tính name:vi riêng lẻ ít hơn (Bắc Giang 3/2; Bắc Ninh 2/2; Hà Nội 2/2; Đà Nẵng 5/7; TP.HCM 29/21 ở z10/z11). Điều này phù hợp với style coalesce name:vi → name; bộ lọc Android [has, name] có dữ liệu để vẽ ở cả 5 vùng mẫu. Các cửa sổ z10/z11 giữa Bắc Ninh và Hà Nội có phần chồng tile do độ phân giải zoom thấp; số liệu là số feature trong tile mẫu, không phải thống kê tổng đô thị.


## APK quốc gia — workflow thủ công đã chuẩn bị (2026-12-01)
- Đã thêm workflow trên default branch: .github/workflows/android-national-mbtiles-test.yml (main commit 1ba49208c87d6a48b580d32bad86db33306abfff).
- Workflow tải artifact MBTiles quốc gia theo run ID 46539680700 và artifact ID 15435852771, kiểm tra SHA-256 cố định, đóng gói vào APK cùng font Noto Sans + OFL 1.1 từ commit đã pin.
- Quyền tối thiểu cần thiết: contents: read và actions: read để download artifact từ workflow run trước. Không dùng secret riêng, không publish.
- Checkout mã app từ nhánh wip/2026-11-30-offline-glyphs; workflow chỉ được dispatch từ main theo yêu cầu GitHub.
- Chưa chạy workflow APK này. Artifact dữ liệu giữ 3 ngày, cần chạy trước khi hết hạn.
- Hướng dẫn thao tác: Actions → Android national MBTiles + Vietnamese labels test (manual) → Run workflow trên main. Khi APK sẵn sàng, cài trên Android, bật airplane mode, kiểm tra Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP.HCM tại zoom 9–11.
