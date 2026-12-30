# BÁO CÁO ĐỒ ÁN MÔN HỌC PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI

**TÊN ĐỀ TÀI:** SMART RESTAURANT MENU ASSISTANT (TRỢ LÝ THỰC ĐƠN NHÀ HÀNG THÔNG MINH)  
**TRƯỜNG:** CAO ĐẲNG VĂN LANG SÀI GÒN (VLSC)  
**MÔN HỌC:** PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI  
**MỐC NỘP:** BUỔI 14 — HỒ SƠ ĐỒ ÁN TỔNG HỢP  

---

## 1. GIỚI THIỆU ĐỀ TÀI
Ứng dụng **Smart Restaurant Menu Assistant** hỗ trợ quản lý nhà hàng và thực khách quản lý thực đơn món ăn, tìm kiếm thông tin dinh dưỡng/giá cả và tích hợp **Google Gemini AI API (Text & Vision Multimodal)** để tạo bài viết mô tả món ăn hấp dẫn, gợi ý thực đơn và trích xuất chữ từ ảnh chụp thực đơn.

## 2. KIẾN TRÚC MÃ NGUỒN (MVVM ARCHITECTURE)
- **Model:** `NoteEntity` (Món ăn/Thực đơn), `GeminiRequest`, `GeminiResponse`
- **View:** `MainActivity`, `NoteDetailActivity`, `NoteAdapter` (ListAdapter + DiffUtil)
- **ViewModel:** `NoteViewModel`, `NoteUiState` (Sealed interface)
- **Repository:** `NoteRepository` (Gom dữ liệu Room DB thực đơn và Retrofit Client)
- **Local DB:** `Room Database` (KSP annotation processor)
- **Networking:** `Retrofit 2`, `OkHttp`, `Gson`, Header `x-goog-api-key`

## 3. TÍNH NĂNG NÒNG CỐT
1. **Quản lý Thực đơn CRUD:** Tạo món mới, Đọc danh sách/Tìm kiếm món ăn, Chỉnh sửa thông tin/giá cả, Xóa món.
2. **Trợ lý Gemini Text API:** Tạo mô tả món ăn hấp dẫn và tóm tắt thành phần tự động.
3. **Trợ lý Gemini Multimodal API:** Chụp ảnh Menu hoặc món ăn để Gemini Vision trích xuất danh sách món và giá cả.
4. **Offline Resilience:** Mất mạng vẫn tra cứu và chỉnh sửa thực đơn cục bộ mượt mà qua Room DB.

## 4. KẾT QUẢ KIỂM THỬ & TỐI ƯU
- Kiểm thử 4 kịch bản lỗi (Mất mạng, HTTP error codes 400/403/429, Quyền camera/storage, Xoay màn hình).
- Đã rà soát bảo mật: Khóa `GEMINI_API_KEY` lưu trong `local.properties`, không push lên GitHub.
