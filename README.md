# Lịch Việt AI — Ứng dụng Báo thức, Nhắc việc AI & Lịch Âm/Dương

Ứng dụng di động (PWA — cài đặt trực tiếp lên màn hình chính iOS/Android hoặc đóng gói APK bằng Capacitor/TWA) với các tính năng:
- **Lịch Âm / Dương Việt Nam**: Thuật toán thiên văn Hồ Ngọc Đức tính chính xác ngày Âm lịch, Can Chi (năm/tháng/ngày) và đánh dấu rõ các ngày lễ Dương lịch & Âm lịch (Tết Nguyên Đán, Rằm, Mùng 1, Giỗ Tổ Hùng Vương 10/3 ÂL, 30/4, 1/5, 2/9, Trung Thu 15/8 ÂL, Ông Công Ông Táo 23/12 ÂL...).
- **Báo thức thông minh**: Hẹn giờ theo ngày lặp, lưu cục bộ, phát chuông báo và hỗ trợ báo thức gắn với lịch hẹn.
- **Nhắc việc bằng AI**: Phân tích câu lệnh tiếng Việt tự nhiên (hỗ trợ hiểu ngày Âm lịch như *"15/11 âm lịch"*, *"ngày mai"*, *"thứ 2, 4, 6"*).
- **Đồng bộ Google Calendar**: Hỗ trợ cấu hình Google OAuth2 Client ID để đọc/ghi sự kiện hai chiều với Google Calendar API v3.

## Cách cài đặt lên điện thoại (PWA)
1. Deploy thư mục `LichVietAI` lên Netlify / Vercel / GitHub Pages (hoặc mở qua HTTPS).
2. **Trên Android (Chrome)**: Mở link -> bấm menu `⋮` -> **Cài đặt ứng dụng (Install app)**.
3. **Trên iPhone (Safari)**: Mở link -> bấm nút **Chia sẻ (Share)** -> **Thêm vào MH chính (Add to Home Screen)**.

## Cách kích hoạt đồng bộ Google Calendar thật
1. Tạo project trên [Google Cloud Console](https://console.cloud.google.com/), bật **Google Calendar API**.
2. Tạo **OAuth 2.0 Client ID** (loại Web application), thêm domain của bạn vào *Authorized JavaScript origins*.
3. Mở app -> tab **Google** -> dán `Google Client ID` vào ô cấu hình và bấm **Kết nối Google**.
