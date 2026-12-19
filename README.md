# TestLogic

Ứng dụng kiểm chứng thuật toán thống kê cục bộ theo các phiên `L`/`H`, gồm **bản web React** để xem trước nhanh và **bản Android Native Kotlin (Jetpack Compose)** tại thư mục `android-native/` (không dùng WebView để tối ưu hiệu năng 60/120fps).

## Tính năng chính

- Dải **Lịch sử hạt ngang** (`Lịch sử hạt`) thay cho ô nhập văn bản cũ.
- Thuật toán dự đoán giữ nguyên logic gốc: chia nguyên (`lowCount * 100 / total`); nếu bằng `50` thì chọn ngẫu nhiên `47`/`53`; yêu cầu tối thiểu `10` phiên.
- Khu vực **Kết quả** nổi bật toàn chiều ngang (cố định chiều cao, không giật bố cục khi nhập).
- **Bảng Đường Rồng** (Big Road 6 hàng, tự rẽ đuôi rồng, tự cuộn & auto-scale vừa khít 1 màn hình).
- **Bảng Hạt** (Bead Plate 6 hàng, tùy chọn hiện số thứ tự phiên).
- Cụm nút 3D tối ưu cho cả **điện thoại** (hàng L/H lớn dưới ngón tay) và **iPad/tablet** (L bên trái, H bên phải, Dự đoán ở giữa).
- Tab **Cài đặt** với **4 theme**:
  1. **Atelier Obsidian** (tối sâu, ngọc lục bảo / hồng ngọc / hổ phách)
  2. **Codex CLI** (vibe terminal monospace)
  3. **Claude Code CLI** (than ấm terracotta / sage)
  4. **Lite 60fps** (siêu nhẹ, không blur/glow/animation, giữ nguyên nút 3D)
- Tùy chọn bật/tắt **Bảng Đường Rồng**, **Bảng Hạt**, **Giả lập thinking**, **Hiệu ứng chuyển động**, **Số thứ tự trên hạt** và **Kích thước ô bảng**.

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

Workflow `.github/workflows/build-apk.yml` sẽ tự tạo bộ icon APK từ `public/app-icon.jpg` và biên dịch trực tiếp project **Native Kotlin (Jetpack Compose)** trong `android-native/` (không dùng WebView):

1. Đồng bộ code lên nhánh `redesigned` hoặc `main` trên GitHub.
2. Mở tab **Actions** trên GitHub.
3. Chờ job `build-native-apk` hoàn tất và tải **`TestLogic-native-kotlin-apk`** trong mục **Artifacts** để lấy `app-debug.apk`.
