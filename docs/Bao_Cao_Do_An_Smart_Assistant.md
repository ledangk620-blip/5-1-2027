# BÁO CÁO ĐỒ ÁN MÔN HỌC PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI

**TÊN ĐỀ TÀI:** SMART STUDY & TASK ASSISTANT (TRỢ LÝ HỌC TẬP & QUẢN LÝ CÔNG VIỆC THÔNG MINH)  
**TRƯỜNG:** CAO ĐẲNG VĂN LANG SÀI GÒN (VLSC)  
**MÔN HỌC:** PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI  
**MỐC NỘP:** BUỔI 14 — HỒ SƠ ĐỒ ÁN TỔNG HỢP  

---

## 1. GIỚI THIỆU ĐỀ TÀI
Ứng dụng **Smart Study & Task Assistant** hỗ trợ học sinh, sinh viên và người đi làm quản lý thời gian, ghi chú học tập và lập kế hoạch công việc hiệu quả nhờ sự kết hợp giữa kiến trúc ngoại tuyến **Room Database (Offline-first)** và **Google Gemini AI API (Text & Vision Multimodal)**.

## 2. KIẾN TRÚC MÃ NGUỒN (MVVM ARCHITECTURE)
- **Model:** `NoteEntity`, `GeminiRequest`, `GeminiResponse`
- **View:** `MainActivity`, `NoteDetailActivity`, `NoteAdapter` (ListAdapter + DiffUtil)
- **ViewModel:** `NoteViewModel`, `NoteUiState` (Sealed interface)
- **Repository:** `NoteRepository` (Gom dữ liệu Room DB và Retrofit Client)
- **Local DB:** `Room Database` (KSP annotation processor)
- **Networking:** `Retrofit 2`, `OkHttp`, `Gson`, Header `x-goog-api-key`

## 3. TÍNH NĂNG NÒNG CỐT
1. **Quản lý Ghi chú CRUD:** Tạo mới, Đọc danh sách/Tìm kiếm, Chỉnh sửa, Xóa ghi chú.
2. **Trợ lý Gemini Text API:** Tóm tắt tự động ghi chú dài, đưa ra ý chính bài học.
3. **Trợ lý Gemini Multimodal API:** Chọn ảnh từ thư viện để trích xuất văn bản (OCR) và tóm tắt.
4. **Offline Resilience:** Mất mạng vẫn truy cập và chỉnh sửa dữ liệu cục bộ mượt mà qua Room DB.

## 4. KẾT QUẢ KIỂM THỬ & TỐI ƯU
- Kiểm thử 4 kịch bản lỗi (Mất mạng, HTTP error codes 400/403/429, Quyền camera/storage, Xoay màn hình).
- Đã rà soát bảo mật: Khóa `GEMINI_API_KEY` lưu trong `local.properties`, không push lên GitHub.
