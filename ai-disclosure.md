# AI Disclosure Log (Báo Cáo Sử Dụng AI) — Smart Assistant App

**Môn học:** Phát triển Ứng dụng Di động Tích hợp AI (Mobile App) — VLSC  
**Mốc nộp:** Buổi 11 (MVP)  

---

## 1. Các Công Cụ AI Được Sử Dụng Trong Dự Án

| Công cụ AI | Mục đích sử dụng | Phạm vi áp dụng | Người thực hiện |
| :--- | :--- | :--- | :--- |
| **Google Gemini 1.5 Flash (API)** | Tích hợp tính năng AI trực tiếp vào ứng dụng | Tóm tắt ghi chú, lập danh sách công việc tự động từ văn bản/hình ảnh | Cả nhóm (đặc biệt: AI Engineer) |
| **Android Studio AI / Copilot** | Hỗ trợ gợi ý cú pháp Kotlin, thiết kế khung MVVM & Room DB | Xây dựng các Data Class, DAO, ViewModel và Adapter | Cả nhóm |

---

## 2. Chi Tiết Các Tác Vụ Có Sự Hỗ Trợ Của AI

### **A. Trong Mã Nguồn Ứng Dụng (In-App Generative AI Features):**
- **Text Processing Flow:** Gửi văn bản mô tả của người dùng qua `GeminiApiService` với header `x-goog-api-key` để tóm tắt nội dung ghi chú và tạo gợi ý thông minh.
- **Multimodal Flow:** Hỗ trợ gửi dữ liệu hình ảnh (Base64 Inline Data) kèm prompt tới Gemini Multimodal API để trích xuất văn bản từ tài liệu/slide.

### **B. Trong Quá Trình Phát Triển (Development Process Assistance):**
- Gợi ý cấu trúc dự án chuẩn **MVVM (Model - View - ViewModel - Repository)**.
- Gợi ý định dạng JSON Request/Response cho Gemini REST API (`GeminiRequest`, `GeminiResponse`).
- Thiết lập Room Database (`@Entity`, `@Dao`, `@Database`) và mã quản lý luồng dữ liệu `Flow<List<NoteEntity>>`.

---

## 3. Tuân Thủ Bảo Mật & Đạo Đức AI

1. **Bảo mật API Key:** 
   - Tuyệt đối không hardcode khóa `GEMINI_API_KEY` vào mã nguồn hoặc push lên GitHub.
   - Khóa được đọc tự động từ `local.properties` (được loại trừ qua `.gitignore`) đưa vào `BuildConfig.GEMINI_API_KEY`.
2. **Kiểm tra Mã Nguồn:**
   - Toàn bộ đoạn mã do AI gợi ý đã được thành viên nhóm review, chỉnh sửa và kiểm thử biên dịch trước khi gộp vào nhánh `develop`.

---

## 4. Nhật Ký Cập Nhật (Change Log)

- **Buổi 11 (MVP):**
  - Khởi tạo khung MVVM, tích hợp thành công luồng gọi Gemini Text/Multimodal API qua Retrofit.
  - Tích hợp Room Database lưu trữ danh sách ghi chú cục bộ.
