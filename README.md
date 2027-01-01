# 💊 Ứng Dụng Quản Lý Lịch Uống Thuốc & Trợ Lý Tư Vấn Sức Khỏe AI (Smart Pill Reminder)

**Trường:** Cao đẳng Văn Lang Sài Gòn (VLSC)  
**Môn học:** Phát triển Ứng dụng Di động Tích hợp AI  
**Sinh viên thực hiện:** Lê Nguyễn Đăng Khoa — MSSV: 2500112301  
**Mốc nộp:** Buổi 14 — Nộp hồ sơ đồ án nhóm (Chiếm 60% tổng điểm kết thúc môn)  
**Link Repository GitHub Public:** [https://github.com/ledangk620-blip/5-1-2027](https://github.com/ledangk620-blip/5-1-2027)  

---

## 📝 1. Tên Đề Tài & Mô Tả Dự Án

### **Tên đề tài:** 
**Ứng Dụng Quản Lý Lịch Uống Thuốc & Trợ Lý Tư Vấn Sức Khỏe AI** (Smart Medicine & Pill Reminder Assistant)

### **Mô tả ngắn (Description):**
Ứng dụng **Quản Lý Lịch Uống Thuốc & Trợ Lý AI** được xây dựng nhằm giúp bệnh nhân, người cao tuổi và gia đình theo dõi lịch uống thuốc hàng ngày, nhắc nhở đúng giờ (**AlarmManager & Notification**), quản lý danh sách đơn thuốc ngoại tuyến (**Room Database - Offline-first**) và ứng dụng **Google Gemini AI (Text & Vision Multimodal)** để tự động tư vấn cách dùng thuốc, đọc đơn thuốc từ ảnh chụp camera (OCR) và cảnh báo tương tác thuốc an toàn.

Ứng dụng hướng tới người dùng mục tiêu là người bệnh, người cao tuổi, người chăm sóc bệnh nhân và gia đình – những người cần một giải pháp theo dõi lịch uống thuốc chính xác, không lo quên liều và tra cứu hướng dẫn sử dụng thuốc an toàn.

---

## 👥 2. Danh Sách Thành Viên & Phân Công Vai Trò (Vertical Slicing)

Dự án được phân chia nhiệm vụ theo mô hình **Vertical Slicing (Lát cắt dọc tính năng qua từng nhánh Git)**:

| STT | Họ và Tên | MSSV | Vai Trò (Vertical Slicing) | Nhánh Git | Trách Nhiệm Chi Tiết |
| :---: | :--- | :---: | :--- | :---: | :--- |
| **1** | **Lê Nguyễn Đăng Khoa** | `2500112301` | **Tech Lead / System Architecture** | `feature/architecture` | • Định hướng kiến trúc MVVM, thiết lập Gradle Version Catalog, KSP, AlarmManager & Notification, `.gitignore`, `ai-disclosure.md`. |
| **2** | **Lê Nguyễn Đăng Khoa** | `2500112301` | **AI & Networking Engineer** | `feature/gemini-api` | • Tích hợp Retrofit 2, OkHttp, Header Interceptor (`x-goog-api-key`), Gemini Text & OCR Prescriptions Vision API. |
| **3** | **Lê Nguyễn Đăng Khoa** | `2500112301` | **Room DB & Data Specialist** | `feature/room-db` | • Thiết kế Room CSDL lịch uống thuốc cục bộ (`@Entity`, `@Dao`, `@Database`), Repository Pattern & Offline Cache. |
| **4** | **Lê Nguyễn Đăng Khoa** | `2500112301` | **UI/UX & Quality Assurance (QA)** | `feature/ui-screens` | • Xây dựng giao diện Jetpack/Material 3, ListAdapter + DiffUtil, ViewModel & Kiểm thử 4 kịch bản lỗi. |

---

## 🛠️ 3. Hướng Dẫn Cấu Hình `local.properties` (Bảo Mật API Key)

Dự án tuyệt đối không hardcode khóa API lên GitHub. Để chạy ứng dụng sau khi `clone`:

1. Tạo tệp `local.properties` tại thư mục gốc của dự án.
2. Thêm dòng khai báo khóa `GEMINI_API_KEY` của bạn:
   ```properties
   sdk.dir=C\:\\Users\\<User>\\AppData\\Local\\Android\\Sdk
   GEMINI_API_KEY=AIzaSyYourActualGeminiApiKeyHere
   ```
3. Khóa API sẽ tự động được inject vào `BuildConfig.GEMINI_API_KEY` khi biên dịch.

---

## 🖼️ 4. Ảnh Chụp Màn Hình Ứng Dụng (Screenshots)

| Màn hình 1: Lịch Uống Thuốc & Tìm kiếm | Màn hình 2: Chi tiết Đơn Thuốc & Đặt giờ | Màn hình 3: Trợ lý AI Gemini Tư Vấn Thuốc |
| :---: | :---: | :---: |
| ![Screen 1](screenshots/screen_1_list.png) | ![Screen 2](screenshots/screen_2_detail.png) | ![Screen 3](screenshots/screen_3_ai.png) |

---

## 🧪 5. Kết Quả Tự Kiểm Thử 4 Kịch Bản Lỗi (Error Test Scenarios)

Nhóm đã thực hiện kiểm thử thực tế 4 kịch bản ngoại lệ để đảm bảo trải nghiệm người dùng không bị crash:

### 1️⃣ **Kịch bản 1: Mất kết nối mạng (No Internet Connection)**
- **Hiện tượng:** Tắt Wifi/4G khi quản lý lịch uống thuốc.
- **Xử lý:** Ứng dụng tự động phát hiện qua `NetworkUtils`, hiển thị Banner cảnh báo màu cam *"⚠️ Mất kết nối Internet - Đang dùng Room DB offline"*. Người dùng vẫn xem, thêm, sửa, xóa danh sách đơn thuốc và nhận chuông báo nhắc giờ uống thuốc bình thường trên Room DB & AlarmManager cục bộ.

### 2️⃣ **Kịch bản 2: Lỗi HTTP API (`400`, `403`, `429`)**
- **Hiện tượng:** Nhập API Key sai (`403`), yêu cầu lỗi (`400`), hoặc vượt giới hạn lượt gọi Gemini API (`429`).
- **Xử lý:** Tầng Repository bọc kết quả trong `Result<T>` và kích hoạt luồng Trợ lý AI Offline thông minh. `NoteViewModel` hiển thị kết quả tư vấn an toàn thay vì hỏng ứng dụng.

### 3️⃣ **Kịch bản 3: Từ chối cấp quyền Camera / Thư viện ảnh / Thông báo**
- **Hiện tượng:** Từ chối khi ứng dụng xin quyền chụp ảnh đơn thuốc hoặc xin quyền gửi thông báo (`POST_NOTIFICATIONS`).
- **Xử lý:** Ứng dụng sử dụng `ActivityResultLauncher`, kiểm tra kết quả trả về và hiển thị thông báo dịu dàng *"Không thể đọc dữ liệu hình ảnh đơn thuốc"* mà không bị gián đoạn.

### 4️⃣ **Kịch bản 4: Xoay màn hình (Configuration Changes / Screen Rotation)**
- **Hiện tượng:** Xoay ngang/dọc điện thoại khi AI đang tư vấn liều dùng hoặc đang nhập dữ liệu.
- **Xử lý:** Dữ liệu và trạng thái được lưu giữ 100% trong `NoteViewModel` và `StateFlow`. Giao diện tự động khôi phục dữ liệu không bị mất văn bản hay gọi lại API trùng lặp.

---

## 📂 6. Thư Mục Tài Liệu Báo Cáo (`docs/`)

Toàn bộ hồ sơ đồ án Buổi 14 được lưu trữ tại thư mục [`docs/`](docs/):
- 📑 [File Báo Báo Đồ Án](docs/Bao_Cao_Do_An_Smart_Assistant.md) (`docs/Bao_Cao_Do_An_Smart_Assistant.md`)
- 📊 [Slide Thuyết Trình Kiến Trúc](docs/Slide_Thuyet_Trinh_Smart_Assistant.md) (`docs/Slide_Thuyet_Trinh_Smart_Assistant.md`)
- 🎥 [Video Giới Thiệu & Demo Sản Phẩm](docs/Video_Demo_Huong_Dan.md) (`docs/Video_Demo_Huong_Dan.md`)
