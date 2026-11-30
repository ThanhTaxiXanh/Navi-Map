# Thử nghiệm font và nhãn tiếng Việt offline

## Mục tiêu
Hiển thị tên địa danh và đường từ vector tile MBTiles khi thiết bị không có Internet. Không sử dụng glyph server bên ngoài.

## Phương án thử nghiệm
- MapLibre Native Android hiện dùng `org.maplibre.gl:android-sdk:13.5.4`.
- Style thử nghiệm dùng thuộc tính gốc `font-faces` để nạp TTF trực tiếp từ APK assets:
  - Font stack: `Noto Sans Regular`
  - URI: `asset://fonts/NotoSans-Regular.ttf`
- `font-faces` được MapLibre Native Android hỗ trợ từ 11.13.0; font resource dùng `asset://` để đọc APK assets. Không dùng `file:///android_asset/...` vì MapLibre Native Android không hiểu URI đó cho resource này.
- Hai symbol layers:
  - `place-labels` từ source-layer `place`, ưu tiên `name:vi`, fallback `name` rồi `name:latin`.
  - `road-labels` từ source-layer `transportation_name`, ưu tiên `name:vi`, fallback `name` rồi `ref`.
- Không khai báo glyph URL từ Internet. Nếu font-face không hoạt động hoặc thiếu ký tự, phải chuyển sang gói glyph PBF local, không được thêm endpoint online làm fallback trong chế độ offline-only.

## Nguồn font và license
- Repository: https://github.com/openmaptiles/fonts
- Commit cố định: `d48c5fce2fc58b55c98d353558d807cac45e7262`
- Font: `noto-sans/NotoSans-Regular.ttf`, Git blob SHA-1 `ebd7703f6906b4810dac8112f9188adfb0427495`, 201.644 bytes.
- License: SIL Open Font License 1.1, file `noto-sans/LICENSE`, Git blob SHA-1 `d952d62c065f3f35fb83a173496e90b21525aef3`.
- Workflow tải file từ raw URL gắn commit SHA, kiểm tra Git blob hash trước khi đóng gói vào APK; không commit font binary vào repository.
- APK giữ bản sao OFL 1.1 trong assets và attribution hiển thị Noto Sans/OFL.

## Kiểm thử
1. CI phải build APK MBTiles + font thành công.
2. Cài APK trên Android thật.
3. Bật chế độ máy bay trước khi mở ứng dụng.
4. Kiểm tra tên địa danh và tên đường có dấu tiếng Việt, đặc biệt các chữ ă, â, đ, ê, ô, ơ, ư và các dấu thanh.
5. Pan/zoom ở nhiều mức trong bounds; kiểm tra nhãn không tràn hoặc quá dày.
6. Xác nhận nhãn vẫn hiển thị sau khi đóng/mở lại ứng dụng ở chế độ máy bay.

## Giới hạn
- MBTiles benchmark chỉ có độ phủ chi tiết trong bbox Bắc Giang–Bắc Ninh `105.9,21.0,106.5,21.6` (W,S,E,N), zoom 9–11; các tile z0–8 chỉ phục vụ mức tổng quan. Không có dữ liệu đường chi tiết toàn quốc.
- Chủ dự án xác nhận trên Android thật: tên đường tiếng Việt hiển thị ở Bắc Giang–Bắc Ninh, nhưng không hiển thị tại Hà Nội, Đà Nẵng và TP. Hồ Chí Minh. Kết quả phù hợp với giới hạn coverage của MBTiles, chưa phải bằng chứng lỗi font.
- `font-faces` và Noto Sans đã render được nhãn tiếng Việt trong vùng có dữ liệu; chưa xác minh toàn bộ ký tự/combining marks hoặc mọi loại feature.
- Muốn chẩn đoán chính xác từng đô thị, cần kiểm tra `bounds`, tile matrix và vector features `transportation_name` tại từng vùng; nên benchmark riêng Hà Nội, Đà Nẵng và TP.HCM trước khi sửa style/font.
- Chưa có glyph fallback, font đậm/italic, sprite offline, search hoặc dữ liệu toàn quốc.
