# TestLogic

Ứng dụng kiểm chứng thuật toán thống kê cục bộ theo các phiên `L`/`H`, gồm **bản web React** (`src/`) và **bản Android Native Kotlin (Jetpack Compose)** tại thư mục `android-native/` (**không dùng WebView** để tối ưu hiệu năng 60/120fps).

## Tính năng chính

- Dải **Lịch sử hạt ngang** chỉ hiển thị **15 hạt gần nhất** (`Lịch sử hạt`), nhưng thuật toán luôn tính trên toàn bộ lịch sử đã nhập.
- Thuật toán dự đoán giữ nguyên logic gốc: chia nguyên (`lowCount * 100 / total`); nếu bằng `50` thì chọn ngẫu nhiên `47`/`53`; yêu cầu tối thiểu `10` phiên.
- **8 style hiển thị tỷ lệ dự đoán** rộng và rõ nét: `Hero`, `Spotlight`, `Dashboard`, `Vòng tròn`, `Tối giản rộng`, `Hai thẻ`, `Thanh đôi`, `Thu gọn` kèm tùy chỉnh chiều cao.
- **Bảng Đường Rồng** (Big Road 6 hàng) & **Bảng Hạt** (Bead Plate 6 hàng) với **4 style bảng** (`Cổ điển`, `Đặc màu`, `Tối giản`, `Viền rõ`), tỷ lệ chia bảng và kích thước ô bảng tùy chỉnh.
- **Cá nhân hóa bố cục & nút bấm**: tỉ lệ UI/UX (`85% – 115%`), mật độ khoảng cách, vị trí cụm nút (`Dưới cùng` / `Phía trên`), bố cục (`Tự động`, `2 hàng dọc`, `1 hàng ngang`, `Đảo H↔L`), chiều cao nút và **4 style nút** (`Nổi 3D`, `Phẳng`, `Viền nét`, `Bo tròn`).
- **4 style animation** (`Đàn hồi`, `Mượt`, `Thu phóng`, `Tức thì`), **6 animation thinking** (`Quét tia`, `Sóng radar`, `Sóng cột`, `Quỹ đạo L/H`, `Terminal CLI`, `Ánh quét`) kèm xem trước trực tiếp, và **animation mở app** (`Vòng cầu`, `Nhịp icon`, `Rèm mở`, `Tắt`) kèm nút **Xem thử**.
- **14 theme**: `Atelier Obsidian`, `Codex CLI`, `Claude Code CLI`, `Lite 60fps`, `Arctic Daylight`, `Tokyo Midnight`, `Nord Frost`, `Emerald Forest`, `Retro Amber`, `Dracula Velvet`, `Deep Ocean`, `Rosewood Luxe`, `Warm Paper`, `Synthwave Grid`.
- **4 style icon APK** (`Obsidian`, `Ngọc lục`, `Hồng ngọc`, `Tối giản Mono`) chuyển đổi trực tiếp icon màn hình chính Android qua `activity-alias`.

Ứng dụng chỉ để kiểm chứng logic, không phải AI và không đảm bảo thắng cược.

## Chạy bản web

```bash
npm install
npm run dev
```

Kiểm tra kiểu dữ liệu và build web:

```bash
npm run lint
npm run build
```

## Build APK Native Kotlin bằng GitHub Actions

Workflow `.github/workflows/build-apk.yml` sẽ chạy `scripts/generate-android-icons.py` để tạo đủ 4 bộ icon launcher và biên dịch trực tiếp project **Native Kotlin (Jetpack Compose)** trong `android-native/` (không dùng WebView):

1. Đồng bộ code lên nhánh `redesigned` hoặc `main` trên GitHub.
2. Mở tab **Actions** trên GitHub.
3. Chờ job `build-native-apk` hoàn tất và tải **`TestLogic-native-kotlin-apk`** trong mục **Artifacts** để lấy `app-debug.apk`.
