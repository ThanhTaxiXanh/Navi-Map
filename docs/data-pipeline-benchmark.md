# Benchmark Planetiler — GĐ1

## Mục đích
Đo khả năng tạo MBTiles bằng Planetiler OpenMapTiles trên GitHub-hosted runner trước khi cân nhắc build dữ liệu diện rộng. Workflow chỉ chạy thủ công (`workflow_dispatch`), không tự động chạy theo push và không publish Release.

## Cấu hình benchmark hiện tại
- Runner: `ubuntu-24.04` (GitHub-hosted standard runner).
- Nguồn: Geofabrik Vietnam snapshot `vietnam-261127.osm.pbf`, URL `https://download.geofabrik.de/asia/vietnam-261127.osm.pbf`; kiểm tra MD5 bằng sidecar cùng tên `.md5`, đồng thời tự ghi SHA-256.
- Dữ liệu nguồn OSM theo ODbL 1.0; Geofabrik public extract không chứa user name, user ID và changeset ID.
- Công cụ cắt vùng: `osmium-tool` Ubuntu package `1.16.0-1build1`.
- Vùng thử: bounding box `105.9,21.0,106.5,21.6` (W,S,E,N), khu vực Bắc Giang–Bắc Ninh. Extract dùng strategy `complete_ways` để giữ các way giao cắt ranh giới.
- Profile: Planetiler OpenMapTiles `v3.16`; Git tag commit `5be22807170439320354b39ed9b390aa796a2cee`.
- Docker image pin theo manifest digest Linux AMD64: `openmaptiles/planetiler-openmaptiles@sha256:46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47`.
- Planetiler: zoom 0–11, 4 threads, JVM heap 4 GiB, container memory limit 12 GiB.
- Output: `benchmark-data/bac-giang-bac-ninh.mbtiles`; artifact chỉ giữ 3 ngày.

## Kết quả benchmark thực tế — 2026-11-30
Workflow run #1 đã hoàn tất `success` trên GitHub Actions (run ID `46387662243`, commit `de08ca75ac2b1405f8820c48236427fb6dfc9808`); dữ liệu lấy từ artifact `navi-map-planetiler-benchmark` do chủ dự án cung cấp. [Mở run benchmark](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46387662243).

| Chỉ số | Kết quả |
|---|---:|
| Geofabrik PBF | 334.653.206 bytes (~319 MiB) |
| PBF vùng | 16.026.600 bytes (~15,3 MiB) |
| Osmium extract | 7,21 giây (log time), khoảng 3.331.276 KiB max RSS |
| Planetiler | exit code 0; 1 phút 6,32 giây trong `/usr/bin/time`, 69 giây theo script |
| MBTiles | 716.800 bytes (700 KiB) |
| Tile | 33 tổng cộng: z0–z8 mỗi zoom 1; z9=4, z10=4, z11=16 |
| Planetiler feature counter | 45.646 features theo log |
| Decoded vector tile features | 4.416 feature qua giải mã protobuf các tile |
| Docker memory quan sát | mẫu cao nhất 1,798 GiB / 12 GiB; lấy mẫu mỗi 2 giây |
| Runner RAM | 15 GiB tổng, khoảng 14 GiB available trước chạy |
| Root filesystem | 145 GiB tổng, 85 GiB available trước; 84 GiB sau |
| Sampled peak root disk used | 66.630.762.496 bytes; baseline trước tải 60 GiB (mức tăng xấp xỉ 6,3 GiB, không phải phép đo riêng của job) |
| SQLite | `PRAGMA integrity_check=ok`; 33 tiles; metadata bắt buộc đủ |

PBF nguồn SHA-256: `7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38`.
PBF vùng SHA-256: `463f6165c6ad4eae3ced4b6a6b5fd6f91f711cb497423121ed15d5f11aab8397`.
MBTiles SHA-256: `dc1ab483ac97765dd013c90fc5a33cd8930262a0f68bb62577f3d5bbf589126d`.

Runner thực tế báo `ubuntu24`, RAM 15 GiB và filesystem `/dev/root` 145 GiB; khác thông số SSD 14 GB trong tài liệu runner chung đã khảo sát trước đó. Cần dùng số đo của từng run, không áp thông số chung cũ cho mọi runner image.

Tôi đã giải nén gzip và giải mã protobuf vector tiles: các layer chính gồm `place`, `water`, `transportation`, `transportation_name`, `landcover`, `landuse`, `waterway`, `boundary`, `aeroway`, `aerodrome_label`, `mountain_peak`. Có 699 lần xuất hiện thuộc tính `name:vi`; ví dụ Kinh Bắc, Quế Võ, Yên Phong, Thuận Thành và tên đường tiếng Việt. Đây là xác minh nội dung dữ liệu trong khu vực benchmark, chưa phải kiểm thử glyph/font trên giao diện bản đồ.

Log Planetiler có các cảnh báo/chỉ số sửa hình học OSM: `render_snap_fix_input=288`, `osm_multipolygon_missing_way=282`, cùng một số lỗi multipolygon nhỏ. Job vẫn hoàn tất và SQLite hợp lệ; cần giữ log và đánh giá thêm trên dữ liệu rộng hơn.

## Số liệu được lưu
- Thông tin runner, phiên bản Osmium, image digest, URL PBF, bounds, zoom và cấu hình JVM.
- MD5 kiểm tra nguồn, SHA-256 của PBF nguồn, PBF vùng và MBTiles.
- Thời gian cắt vùng và thời gian Planetiler; log `/usr/bin/time -v`.
- Dung lượng nguồn, extract và MBTiles; free disk/RAM trước chạy; mẫu Docker memory và disk usage trong khi chạy.
- `osmium fileinfo -e`; kiểm tra `PRAGMA integrity_check`, số tile và metadata MBTiles (`name`, `format`, `minzoom`, `maxzoom`, `bounds`, `attribution`).

Peak RAM/disk từ mẫu quan sát theo chu kỳ 2 giây là số gần đúng, không phải số đo peak kernel chính xác. Không dùng số đo benchmark vùng nhỏ để suy ra tuyến tính dung lượng hoặc thời gian toàn quốc.

## Cách chạy bằng điện thoại
1. Mở repository GitHub và chọn tab **Actions**.
2. Chọn workflow **Data benchmark (manual)**.
3. Chạm **Run workflow**, chọn nhánh `main`, rồi xác nhận **Run workflow**.
4. Chờ job hoàn tất. Nếu thất bại, mở log job; artifact log vẫn được tải lên nếu có.
5. Trong run hoàn tất, tải artifact **navi-map-planetiler-benchmark**. Artifact tự hết hạn sau 3 ngày.

Không cần sửa mã hoặc cung cấp token. Workflow chỉ có quyền `contents: read`, không có secret và không ghi dữ liệu vào Git.

## Giới hạn và việc chưa được chứng minh
- Benchmark khu vực đã chạy thành công, nhưng không đủ để dự báo chính xác kích thước/tài nguyên cho toàn quốc; tỷ lệ dữ liệu và zoom không tuyến tính.
- Max RSS trong `osmium-time.txt` là tiến trình Osmium. `planetiler-time.txt` bọc Docker CLI nên RSS của nó không đại diện RAM container; dùng `docker-memory-samples.txt` để ước lượng bộ nhớ container, nhưng lấy mẫu 2 giây có thể bỏ lỡ peak ngắn.
- Mức tăng disk là so sánh mẫu sử dụng toàn filesystem runner, không phải phân bổ chính xác cho tiến trình benchmark.
- Vùng benchmark chỉ kiểm tra đường ống dữ liệu và tính hợp lệ MBTiles; không đại diện cho độ phủ toàn Việt Nam, Hoàng Sa, Trường Sa hoặc nhãn Biển Đông.
- Cần kiểm tra style/glyph tiếng Việt và attribution hiển thị trên ứng dụng sau khi có dữ liệu; hiện mới xác minh thuộc tính tên trong vector tile.
- Geofabrik snapshot cố định giúp lặp lại cùng input trong thời gian file còn lưu; MD5 sidecar được kiểm tra và SHA-256 được ghi vào artifact.

## Nguồn
- Geofabrik Vietnam: https://download.geofabrik.de/asia/vietnam/index.html
- Geofabrik license: https://www.geofabrik.de/en/data/download.html
- Planetiler OpenMapTiles v3.16: https://github.com/openmaptiles/planetiler-openmaptiles/tree/v3.16
- Docker image manifest: https://hub.docker.com/layers/openmaptiles/planetiler-openmaptiles/3.16/images/sha256-46152aa9794c0cda7eb6d622eb8ec63061fbb1ce0a5b622618c3fc1a27bd5b47
- Planetiler resource guidance: https://github.com/onthegomap/planetiler/blob/main/README.md
- Osmium tool package: https://packages.ubuntu.com/noble/osmium-tool


## Benchmark toàn bộ Vietnam PBF — chuẩn bị chạy (2026-12-01)

### Vì sao mở rộng
Chủ dự án đính chính kết quả thiết bị: chỉ Bắc Giang hiển thị tên đường tiếng Việt; Bắc Ninh, Hà Nội, Đà Nẵng, TP. Hồ Chí Minh và các tỉnh/thành còn lại chưa hiển thị. Không được dùng kết quả cũ để khẳng định Bắc Ninh có nhãn đường.

### Cấu hình benchmark quốc gia
- Workflow mới: **National data benchmark (manual)** — `.github/workflows/build-data-national-benchmark.yml`.
- Script: `data-pipeline/scripts/benchmark-planetiler-national.sh`.
- Nguồn: Geofabrik Vietnam snapshot cố định `vietnam-261127.osm.pbf`; kiểm tra MD5 sidecar và ghi SHA-256.
- Xử lý trực tiếp toàn bộ PBF, **không chạy Osmium extract/cắt vùng**. Bounds được đọc từ dữ liệu PBF bằng `osmium fileinfo --extended --get=data.bbox`, sau đó truyền cho Planetiler.
- Profile/image: Planetiler OpenMapTiles v3.16, Docker digest cố định như benchmark vùng.
- Zoom lần đầu: 0–11; 4 threads; JVM heap tối đa 8 GiB; Docker memory limit 12 GiB; runner `ubuntu-24.04`; timeout 180 phút.
- Không dùng số liệu benchmark vùng nhỏ để dự đoán tuyến tính thời gian/dung lượng toàn quốc. Workflow đo RAM container theo mẫu, disk usage, thời gian, output size và hash thực tế.
- Có preflight dừng an toàn nếu còn dưới 5 GiB disk trước khi chạy Planetiler.
- MBTiles chỉ được đưa vào artifact nếu không vượt 350 MiB; nếu lớn hơn, workflow vẫn upload log và báo cáo chẩn đoán để tránh tiêu thụ quá nhiều quota artifact. Artifact giữ 3 ngày. Không commit PBF/MBTiles vào Git.
- Workflow manual-only, quyền `contents: read`, không dùng secrets và không publish Release.

### Kiểm tra nội dung nhãn đường
Sau khi tạo MBTiles, script `inspect-national-mbtiles.py`:
- Kiểm tra SQLite integrity, metadata bắt buộc, bounds, zoom, tile counts và vector layer metadata.
- Giải mã MVT và lấy mẫu vùng 3×3 tiles tại zoom 10 và 11 quanh Bắc Giang, Bắc Ninh, Hà Nội, Đà Nẵng và TP. Hồ Chí Minh.
- Đếm số tile có layer `transportation_name`, tổng feature đường, feature có thuộc tính tên và feature có `name:vi`.
- Báo riêng số tile không có dữ liệu và lỗi giải mã. Đây là chẩn đoán dữ liệu tile, không phải nghiệm thu hiển thị font trên Android.

### Cách chạy bằng điện thoại
1. Mở repository GitHub → tab **Actions**.
2. Chọn **National data benchmark (manual)**.
3. Chạm **Run workflow**, chọn nhánh workflow là `main` (workflow dispatch phải tồn tại trên default branch), giữ input `source_ref` là `wip/2026-12-01-national-benchmark`, rồi **Run workflow**.
4. Chờ job kết thúc; lần chạy này có thể lâu hơn benchmark vùng nhỏ đáng kể.
5. Mở run và tải artifact **navi-map-national-benchmark** (nếu MBTiles dưới ngưỡng artifact, ZIP sẽ có cả MBTiles và log; nếu vượt ngưỡng, ZIP chỉ có log/báo cáo).
6. Nếu job thất bại, tải artifact diagnostics và gửi log lỗi cuối cùng.

### Giới hạn và cổng quyết định
- Đây là lần benchmark đầu tiên trên toàn bộ Geofabrik Vietnam regional extract, không phải tuyên bố đã có bộ dữ liệu hoàn chỉnh theo ranh giới pháp lý hay đã xác minh Hoàng Sa, Trường Sa và Biển Đông.
- Zoom 0–11 là cấu hình đo ban đầu, chưa đủ cho điều hướng chi tiết. Chỉ sau khi đo được RAM/disk/time/size và xác nhận dữ liệu đường tại các thành phố mới quyết định mở rộng zoom 12–14.
- Nếu runner thiếu RAM/disk hoặc timeout, giữ log và chuyển sang phương án chia vùng có overlap hoặc dùng runner/tài nguyên khác chỉ sau khi phân tích số đo; không hạ chất lượng âm thầm.
- Nếu tile có `transportation_name` nhưng không có thuộc tính tên, cần rà soát dữ liệu OSM/Planetiler profile. Nếu có tên trong tile nhưng app không hiển thị, khi đó mới điều tra tiếp style/font/zoom filter.


## Kết quả benchmark toàn quốc — 2026-12-01
Workflow run #1 hoàn tất SUCCESS (run ID 46539680700); [mở run](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46539680700), artifact [navi-map-national-benchmark](https://github.com/ThanhTaxiXanh/Navi-Map/actions/runs/46539680700/artifacts/15435852771).

| Chỉ số | Kết quả |
|---|---:|
| PBF Geofabrik | 334.653.206 bytes (~319 MiB) |
| PBF data bounds | 100.606793,6.218352,114.640789,23.502469 |
| Planetiler | exit 0; 155 giây |
| MBTiles | 31.051.776 bytes (~29,6 MiB) |
| Tiles | 8.386 |
| Zoom | 0–11 |
| Docker memory mẫu cao nhất | 2,949 GiB / 12 GiB |
| Runner filesystem | 145 GiB; 38 GiB used trước Planetiler, 39 GiB sau |
| Mẫu disk used cao nhất | 42.501.066.752 bytes |
| SQLite integrity | ok |

Zoom tile counts: z0=1, z1=1, z2=1, z3=1, z4=4, z5=9, z6=16, z7=42, z8=138, z9=471, z10=1.636, z11=6.066. MBTiles SHA-256: 66d51c4a2873d2e1db52d21bccbb60fc40c6093d6982d1c32fe0acaf1491aa7d.

QA cửa sổ 3×3 tile z10/z11 quanh năm đô thị cho thấy named road features lần lượt: Bắc Giang 328/138; Bắc Ninh 386/241; Hà Nội 386/302; Đà Nẵng 54/47; TP.HCM 209/162. Cả 10 mẫu có 0 lỗi giải mã. named_features nghĩa là có ít nhất một thuộc tính name, name:vi, name:latin hoặc ref, không đồng nghĩa tất cả tên đều là tiếng Việt. name:vi riêng lẻ ít hơn đáng kể; tên bản địa có thể được lưu trong name.

### Đính chính chỉ số RAM
Artifact ghi docker_memory_sample_max_gib=1024.000, nhưng dữ liệu gốc docker-memory-samples.txt có mẫu lớn nhất 2.949GiB / 12GiB. Lỗi do awk cũ kiểm tra chuỗi GiB trên cả trường chứa mẫu số / 12GiB, khiến 1024MiB bị hiểu nhầm thành 1024 GiB. Đã sửa parser trong script benchmark trên nhánh WIP; số đo đúng theo mẫu là khoảng 2.949 GiB. Việc lấy mẫu mỗi 5 giây không bảo đảm bắt được peak tuyệt đối.

### Diễn giải và bước tiếp
- Kết quả chứng minh pipeline có thể tạo MBTiles toàn bộ Geofabrik Vietnam extract ở z0–11 với tài nguyên runner hiện tại; file hợp lệ và nhỏ.
- Dữ liệu đường có tên hiện diện trong tile ở cả năm đô thị. Vấn đề hiển thị trên app cần tiếp tục khoanh vùng ở style, font/glyph, zoom/filter hoặc cách app chọn/đọc tile; chưa thể kết luận nguyên nhân chỉ từ báo cáo này.
- Việc có name:vi không phải điều kiện duy nhất để có nhãn tiếng Việt; nhiều đối tượng có thể lưu tên địa phương ở name. Style Android hiện fallback name.
- z0–11 chưa phải độ chi tiết dẫn đường. Bước tiếp theo là build APK thử nghiệm có MBTiles quốc gia, kiểm tra nhãn trên thiết bị ở năm đô thị, rồi mới đánh giá z12–14.
- Geofabrik bounds không chứng minh đầy đủ phạm vi pháp lý, Hoàng Sa, Trường Sa hay Biển Đông; cần audit riêng.
- Planetiler có các data counters: render_snap_fix_input=10.635, osm_multipolygon_missing_way=783, osm_boundary_missing_way=78; job vẫn thành công nhưng cần QA polygon/ranh giới.

PBF SHA-256: 7e3039f4e5ff749738fafccdf39baf694fea7cb9d851d3d3822cef1a9e330b38.


### Đối chiếu thuộc tính tên đúng theo style Android
Đã giải mã trực tiếp MVT trong artifact (không chỉ dựa trên bộ đếm named_features). Số feature có thuộc tính name trong cửa sổ 3×3:
- Bắc Giang: z10=165, z11=94.
- Bắc Ninh: z10=186, z11=126.
- Hà Nội: z10=186, z11=156.
- Đà Nẵng: z10=34, z11=36.
- TP.HCM: z10=131, z11=111.
Các mẫu đều có chuỗi tên tiếng Việt trong thuộc tính name, ví dụ Đường Giáp Hải, Nguyễn Tất Thành, Đường Lạc Long Quân, Đường Tránh Nam Hải Vân-Túy Loan, Phan Văn Khải. Thuộc tính name:vi riêng lẻ ít hơn (Bắc Giang 3/2; Bắc Ninh 2/2; Hà Nội 2/2; Đà Nẵng 5/7; TP.HCM 29/21 ở z10/z11). Điều này phù hợp với style coalesce name:vi → name; bộ lọc Android [has, name] có dữ liệu để vẽ ở cả 5 vùng mẫu. Các cửa sổ z10/z11 giữa Bắc Ninh và Hà Nội có phần chồng tile do độ phân giải zoom thấp; số liệu là số feature trong tile mẫu, không phải thống kê tổng đô thị.
