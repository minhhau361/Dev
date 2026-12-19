# TestLogic

Ứng dụng React (Vite + TypeScript) kiểm chứng thuật toán thống kê cục bộ theo các phiên `L`/`H`, đã được thiết kế lại với nút bấm 3D, **Bảng Đường Rồng** (Big Road), **Bảng Hạt** (Bead Plate), hiệu ứng chuyển động mượt và **3 theme** (**Atelier Obsidian**, **Codex CLI**, **Claude Code CLI**).

## Tính năng

- Nhập nhanh hoặc dán lịch sử các phiên `L`/`H`.
- Thuật toán dự đoán giữ nguyên logic gốc: chia nguyên (`Math.trunc(lowCount * 100 / total)`); nếu bằng `50` thì chọn ngẫu nhiên `47`/`53`; yêu cầu tối thiểu `10` phiên.
- **Bảng Đường Rồng** (6 hàng, tự rẽ phải khi tạo đuôi rồng, có đường nối chuỗi và tự cuộn đến phiên mới nhất).
- **Bảng Hạt** (6 hàng theo cột, hạt cầu 3D, tùy chọn hiển thị số thứ tự phiên).
- Tab **Cài đặt** tùy chỉnh 3 theme, bật/tắt hiệu ứng chuyển động và kích thước ô bảng (lưu trong `localStorage`).

Ứng dụng chỉ để kiểm chứng logic, không phải AI và không đảm bảo thắng cược.

## Chạy bản web

```bash
npm install
npm run dev
```

Kiểm tra kiểu dữ liệu và build bản production:

```bash
npm run lint
npm run build
```

## Build file APK Android bằng GitHub Actions

Repo đã được cấu hình sẵn **Capacitor** (`capacitor.config.json`) và workflow `.github/workflows/build-apk.yml`.

1. Đồng bộ (push) code lên nhánh `redesigned` hoặc `main` trên GitHub.
2. Mở tab **Actions** trên repo GitHub của bạn (có thể chạy thủ công qua nút **Run workflow**).
3. Chờ job `build-apk` hoàn tất, sau đó tải file **`TestLogic-debug-apk`** trong mục **Artifacts** và giải nén để lấy `app-debug.apk`.
