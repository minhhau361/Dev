# TestLogic

Ứng dụng React (Vite + TypeScript) để kiểm chứng thuật toán thống kê cục bộ, được viết lại từ ứng dụng Android Kotlin gốc.

## Tính năng

- Nhập hoặc thêm nhanh các phiên `L`/`H`.
- Tính hai tỷ lệ theo logic đã trích xuất: chia nguyên (`Math.trunc(lowCount * 100 / total)`); nếu kết quả bằng 50 thì dùng random 47/53.
- Cần ít nhất 10 phiên.

Ứng dụng chỉ để kiểm chứng logic, không phải AI và không đảm bảo thắng cược.

## Chạy và Build

```bash
npm install
npm run dev
```

Để kiểm tra kiểu dữ liệu và build bản production:

```bash
npm run lint
npm run build
```
