# BÁO CÁO ĐỒ ÁN MÔN HỌC PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI

**TÊN ĐỀ TÀI:** SMART MEDICINE REMINDER (ỨNG DỤNG ĐẶT LỊCH & NHẮC UỐNG THUỐC THÔNG MINH)  
**TRƯỜNG:** CAO ĐẲNG VĂN LANG SÀI GÒN (VLSC)  
**MÔN HỌC:** PHÁT TRIỂN ỨNG DỤNG DI ĐỘNG TÍCH HỢP AI  
**MỐC NỘP:** BUỔI 14 — HỒ SƠ ĐỒ ÁN TỔNG HỢP  

---

## 1. GIỚI THIỆU ĐỀ TÀI
Ứng dụng **Smart Medicine Reminder** hỗ trợ bệnh nhân, người cao tuổi và gia đình quản lý lịch uống thuốc hàng ngày, nhắc nhở thông báo đúng giờ via **AlarmManager** và tích hợp **Google Gemini AI API (Text & Vision Multimodal)** để tư vấn liều dùng, tác dụng phụ và đọc đơn thuốc từ ảnh chụp.

## 2. KIẾN TRÚC MÃ NGUỒN (MVVM ARCHITECTURE)
- **Model:** `NoteEntity` (Lịch uống thuốc), `GeminiRequest`, `GeminiResponse`
- **View:** `MainActivity`, `NoteDetailActivity`, `NoteAdapter` (ListAdapter + DiffUtil)
- **ViewModel:** `NoteViewModel`, `NoteUiState` (Sealed interface)
- **Repository:** `NoteRepository` (Gom dữ liệu Room DB lịch uống thuốc và Retrofit Client)
- **Local DB:** `Room Database` (KSP annotation processor)
- **Alarm & Notification:** `AlarmManager`, `MedicineAlarmReceiver`, `NotificationManager`
- **Networking:** `Retrofit 2`, `OkHttp`, `Gson`, Header `x-goog-api-key`

## 3. TÍNH NĂNG NÒNG CỐT
1. **Quản lý Lịch Uống Thuốc CRUD:** Thêm lịch mới, Đọc danh sách/Tìm kiếm tên thuốc, Chỉnh sửa liều dùng/giờ uống, Xóa lịch.
2. **Hệ thống Nhắc Nhở Tự Động:** Đặt báo thức `AlarmManager` phát thông báo cục bộ khi tới giờ uống thuốc.
3. **Trợ lý Gemini Text API:** Tư vấn cách dùng thuốc, lời khuyên và tóm tắt tác dụng phụ.
4. **Trợ lý Gemini Multimodal API:** Chụp ảnh đơn thuốc hoặc vỏ hộp thuốc để Gemini Vision trích xuất tên thuốc & liều dùng.
5. **Offline Resilience:** Mất mạng vẫn tra cứu lịch và phát thông báo nhắc uống thuốc mượt mà offline.

## 4. KẾT QUẢ KIỂM THỬ & TỐI ƯU
- Kiểm thử 4 kịch bản lỗi (Mất mạng, HTTP error codes 400/403/429, Quyền camera/storage/notification, Xoay màn hình).
- Đã rà soát bảo mật: Khóa `GEMINI_API_KEY` lưu trong `local.properties`, không push lên GitHub.
