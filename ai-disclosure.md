# AI Disclosure Log (Báo Cáo Sử Dụng AI) — Ứng Dụng Quản Lý Lịch Uống Thuốc

**Môn học:** Phát triển Ứng dụng Di động Tích hợp AI (Mobile App) — VLSC  
**Sinh viên thực hiện:** Lê Nguyễn Đăng Khoa — MSSV: 2500112301  
**Mốc nộp:** Buổi 14 (Hồ sơ tổng hợp 60% điểm)  

---

## 1. Các Công Cụ AI Được Sử Dụng Trong Dự Án

| Công cụ AI | Mục đích sử dụng | Phạm vi áp dụng | Người thực hiện |
| :--- | :--- | :--- | :--- |
| **Google Gemini 1.5 Flash (API)** | Tích hợp tính năng AI tư vấn sử dụng thuốc & đọc đơn thuốc từ ảnh chụp | Tư vấn liều dùng, cảnh báo tương tác thuốc, tóm tắt chỉ định bác sĩ & đọc chữ từ ảnh đơn thuốc (OCR) | Lê Nguyễn Đăng Khoa (2500112301) |
| **Android Studio AI / Copilot** | Hỗ trợ gợi ý cú pháp Kotlin, thiết kế khung MVVM & Room DB & AlarmManager | Xây dựng các Data Class, DAO, ViewModel, AlarmScheduler và Notification Receiver | Lê Nguyễn Đăng Khoa (2500112301) |

---

## 2. Chi Tiết Các Tác Vụ Có Sự Hỗ Trợ Của AI

### **A. Trong Mã Nguồn Ứng Dụng (In-App Generative AI Features):**
- **Text Processing Flow:** Gửi thông tin tên thuốc/liều lượng qua `GeminiApiService` với header `x-goog-api-key` để nhận hướng dẫn sử dụng và lưu ý an toàn.
- **Multimodal Flow:** Hỗ trợ gửi ảnh chụp đơn thuốc/hộp thuốc (Base64 + FileProvider HD) kèm prompt tới Gemini Multimodal API để trích xuất tên thuốc và liều dùng tự động.

### **B. Trong Quá Trình Phát Triển (Development Process Assistance):**
- Gợi ý cấu trúc dự án chuẩn **MVVM (Model - View - ViewModel - Repository)**.
- Thiết lập thông báo nhắc giờ uống thuốc tự động qua `AlarmManager` và `NotificationManager`.
- Thiết lập Room Database (`@Entity`, `@Dao`, `@Database`) và mã quản lý luồng dữ liệu `Flow<List<NoteEntity>>`.

---

## 3. Tuân Thủ Bảo Mật & Đạo Đức AI

1. **Bảo mật API Key:** 
   - Tuyệt đối không hardcode khóa `GEMINI_API_KEY` vào mã nguồn hoặc push lên GitHub.
   - Khóa được đọc tự động từ `local.properties` (được loại trừ qua `.gitignore`) đưa vào `BuildConfig.GEMINI_API_KEY`.
2. **Kiểm tra Mã Nguồn:**
   - Toàn bộ đoạn mã do AI gợi ý đã được sinh viên Lê Nguyễn Đăng Khoa (2500112301) review, chỉnh sửa và kiểm thử biên dịch thành công 100%.
