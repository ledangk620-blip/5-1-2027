# AI Disclosure Log (Báo Cáo Sử Dụng AI) — Smart Medicine Reminder

**Môn học:** Phát triển Ứng dụng Di động Tích hợp AI (Mobile App) — VLSC  
**Mốc nộp:** Buổi 14 (Hồ sơ tổng hợp 60% điểm)  

---

## 1. Các Công Cụ AI Được Sử Dụng Trong Dự Án

| Công cụ AI | Mục đích sử dụng | Phạm vi áp dụng | Người thực hiện |
| :--- | :--- | :--- | :--- |
| **Google Gemini 1.5 Flash (API)** | Tích hợp tính năng AI tư vấn thuốc & đọc ảnh đơn thuốc | Tư vấn liều dùng, tóm tắt lưu ý thuốc & trích xuất chữ từ ảnh đơn thuốc | Cả nhóm (đặc biệt: AI Engineer) |
| **Android Studio AI / Copilot** | Hỗ trợ gợi ý cú pháp Kotlin, thiết kế khung MVVM, AlarmManager & Room DB | Xây dựng các Data Class, DAO, ViewModel, Receiver và Adapter | Cả nhóm |

---

## 2. Chi Tiết Các Tác Vụ Có Sự Hỗ Trợ Của AI

### **A. Trong Mã Nguồn Ứng Dụng (In-App Generative AI Features):**
- **Text Processing Flow:** Gửi thông tin tên thuốc qua `GeminiApiService` với header `x-goog-api-key` để tư vấn cách dùng, công dụng và chống chỉ định.
- **Multimodal Flow:** Hỗ trợ gửi ảnh chụp đơn thuốc/vỏ hộp thuốc (Base64 + FileProvider HD) kèm prompt tới Gemini Multimodal API để trích xuất tên thuốc & liều dùng tự động.

### **B. Trong Quá Trình Phát Triển (Development Process Assistance):**
- Gợi ý cấu trúc dự án chuẩn **MVVM (Model - View - ViewModel - Repository)**.
- Gợi ý định dạng JSON Request/Response cho Gemini REST API (`GeminiRequest`, `GeminiResponse`).
- Thiết lập Room Database (`@Entity`, `@Dao`, `@Database`), AlarmManager và mã quản lý luồng dữ liệu `Flow<List<NoteEntity>>`.

---

## 3. Tuân Thủ Bảo Mật & Đạo Đức AI

1. **Bảo mật API Key:** 
   - Tuyệt đối không hardcode khóa `GEMINI_API_KEY` vào mã nguồn hoặc push lên GitHub.
   - Khóa được đọc tự động từ `local.properties` (được loại trừ qua `.gitignore`) đưa vào `BuildConfig.GEMINI_API_KEY`.
2. **Kiểm tra Mã Nguồn:**
   - Toàn bộ đoạn mã do AI gợi ý đã được thành viên nhóm review, chỉnh sửa và kiểm thử biên dịch thành công 100%.
