# BÁO CÁO ĐỒ ÁN MÔN HỌC PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI

**TÊN ĐỀ TÀI:** ỨNG DỤNG QUẢN LÝ LỊCH UỐNG THUỐC & TRỢ LÝ TƯ VẤN SỨC KHỎE AI (SMART PILL REMINDER)  
**TRƯỜNG:** CAO ĐẲNG VĂN LANG SÀI GÒN (VLSC)  
**MÔN HỌC:** PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI  
**SINH VIÊN THỰC HIỆN:** LÊ NGUYỄN ĐĂNG KHOA — MSSV: 2500112301  
**MỐC NỘP:** BUỔI 14 — HỒ SƠ ĐỒ ÁN TỔNG HỢP  

---

## 1. GIỚI THIỆU ĐỀ TÀI
Ứng dụng **Ứng Dụng Quản Lý Lịch Uống Thuốc & Trợ Lý Tư Vấn Sức Khỏe AI** hỗ trợ người bệnh và gia đình theo dõi lịch uống thuốc hàng ngày, phát thông báo nhắc giờ chính xác (**AlarmManager & Notification**) và tích hợp **Google Gemini AI API (Text & Vision Multimodal)** để tư vấn liều dùng an toàn và trích xuất chữ từ ảnh chụp đơn thuốc.

## 2. KIẾN TRÚC MÃ NGUỒN (MVVM ARCHITECTURE)
- **Model:** `NoteEntity` (Lịch uống thuốc / Đơn thuốc), `GeminiRequest`, `GeminiResponse`
- **View:** `MainActivity`, `NoteDetailActivity`, `NoteAdapter` (ListAdapter + DiffUtil)
- **ViewModel:** `NoteViewModel`, `NoteUiState` (Sealed interface)
- **Repository:** `NoteRepository` (Gom dữ liệu Room DB đơn thuốc và Retrofit Client)
- **Local DB & Alarm:** `Room Database` (KSP), `AlarmManager` & `MedicineAlarmReceiver`
- **Networking:** `Retrofit 2`, `OkHttp`, `Gson`, Header `x-goog-api-key`

## 3. TÍNH NĂNG NÒNG CỐT
1. **Quản lý Lịch uống thuốc CRUD:** Thêm lịch mới, Đọc danh sách/Tìm kiếm tên thuốc, Chỉnh sửa giờ uống/liều dùng, Xóa lịch.
2. **Nhắc nhở tự động:** Đặt giờ báo thức qua `AlarmManager` và phát thông báo (`Notification`) khi tới giờ uống thuốc.
3. **Trợ lý Gemini Text API:** Tư vấn cách dùng thuốc an toàn, lưu ý tác dụng phụ và chế độ ăn uống.
4. **Trợ lý Gemini Multimodal API:** Chụp ảnh đơn thuốc để Gemini Vision trích xuất tên thuốc và liều dùng tự động.
5. **Offline Resilience:** Mất mạng vẫn truy cập lịch uống thuốc và nhận chuông báo mượt mà qua Room DB & AlarmManager.

## 4. KẾT QUẢ KIỂM THỬ & TỐI ƯU
- Kiểm thử 4 kịch bản lỗi (Mất mạng, HTTP error codes 400/403/429, Quyền camera/thông báo, Xoay màn hình).
- Đã rà soát bảo mật: Khóa `GEMINI_API_KEY` lưu trong `local.properties`, không push lên GitHub.
