# 💊 Smart Medicine Reminder - Ứng Dụng Đặt Lịch & Nhắc Nhở Uống Thuốc Thông Minh

**Trường:** Cao đẳng Văn Lang Sài Gòn (VLSC)  
**Môn học:** Phát triển Ứng dụng Di động Tích hợp AI  
**Mốc nộp:** Buổi 14 — Nộp hồ sơ đồ án nhóm (Chiếm 60% tổng điểm kết thúc môn)  
**Link Repository GitHub Public:** [https://github.com/ledangk620-blip/5-1-2027](https://github.com/ledangk620-blip/5-1-2027)  

---

## 📝 1. Tên Đề Tài & Mô Tả Dự Án

### **Tên đề tài:** 
**Smart Medicine Reminder** (Ứng dụng Đặt Lịch & Nhắc Nhở Uống Thuốc Thông Minh)

### **Mô tả ngắn (Description):**
Ứng dụng **Smart Medicine Reminder** kết hợp giữa hệ thống lưu trữ cục bộ **Room Database (Offline-first)**, hệ thống nhắc nhở tự động **AlarmManager & Local Notification** và trí tuệ nhân tạo **Google Gemini AI (Text & Vision Multimodal)** giúp bệnh nhân và người cao tuổi quản lý lịch uống thuốc hàng ngày, nhắc nhở đúng giờ và tư vấn cách dùng thuốc an toàn.

Ứng dụng hướng tới đối tượng người dùng mục tiêu là người bệnh, người cao tuổi, người bận rộn và người chăm sóc sức khỏe gia đình – những người cần một giải pháp đặt lịch uống thuốc chuẩn xác, tra cứu tác dụng phụ và đọc thông tin từ ảnh chụp đơn thuốc/vỏ hộp thuốc.

---

## 👥 2. Danh Sách Thành Viên & Phân Công Vai Trò (Vertical Slicing)

Dự án được phân chia nhiệm vụ theo mô hình **Vertical Slicing (Lát cắt dọc tính năng qua từng nhánh Git)**:

| STT | Họ và Tên | MSSV | Vai Trò (Vertical Slicing) | Nhánh Git | Trách Nhiệm Chi Tiết |
| :---: | :--- | :---: | :--- | :---: | :--- |
| **1** | **[Họ tên Trưởng nhóm]** | `[MSSV]` | **Tech Lead / System Architecture** | `feature/architecture` | • Định hướng kiến trúc MVVM, thiết lập Gradle Version Catalog, KSP, `.gitignore`, `ai-disclosure.md`. |
| **2** | **[Họ tên Thành viên 2]** | `[MSSV]` | **AI & Networking Engineer** | `feature/gemini-api` | • Tích hợp Retrofit 2, OkHttp, Header Interceptor (`x-goog-api-key`), Gemini Text & OCR Medicine Vision API. |
| **3** | **[Họ tên Thành viên 3]** | `[MSSV]` | **Room DB & Data Specialist** | `feature/room-db` | • Thiết kế Room CSDL lịch uống thuốc (`@Entity`, `@Dao`, `@Database`), Repository Pattern & Offline Cache. |
| **4** | **[Họ tên Thành viên 4]** | `[MSSV]` | **UI/UX & Quality Assurance (QA)** | `feature/ui-screens` | • Xây dựng giao diện Jetpack/Material 3, ListAdapter + DiffUtil, AlarmManager & Kiểm thử 4 kịch bản lỗi. |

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

| Màn hình 1: Lịch Uống Thuốc & Tìm kiếm | Màn hình 2: Chi tiết & Đặt giờ | Màn hình 3: Trợ lý AI Gemini Vision |
| :---: | :---: | :---: |
| ![Screen 1](screenshots/screen_1_list.png) | ![Screen 2](screenshots/screen_2_detail.png) | ![Screen 3](screenshots/screen_3_ai.png) |

---

## 🧪 5. Kết Quả Tự Kiểm Thử 4 Kịch Bản Lỗi (Error Test Scenarios)

Nhóm đã thực hiện kiểm thử thực tế 4 kịch bản ngoại lệ để đảm bảo trải nghiệm người dùng không bị vỡ/crash:

### 1️⃣ **Kịch bản 1: Mất kết nối mạng (No Internet Connection)**
- **Hiện tượng:** Người dùng tắt Wifi/4G khi tra cứu lịch uống thuốc.
- **Xử lý:** Ứng dụng tự động phát hiện qua `NetworkUtils`, hiển thị Banner cảnh báo màu cam *"⚠️ Mất kết nối Internet - Đang dùng Room DB offline"*. Người dùng vẫn xem, thêm, sửa, xóa lịch uống thuốc và hệ thống `AlarmManager` vẫn thông báo đúng giờ offline.

### 2️⃣ **Kịch bản 2: Lỗi HTTP API (`400`, `403`, `429`)**
- **Hiện tượng:** Nhập API Key sai (`403`), yêu cầu lỗi (`400`), hoặc vượt giới hạn lượt gọi Gemini API (`429`).
- **Xử lý:** Tầng Repository bọc kết quả trong `Result<T>` và bắt mã HTTP. `NoteViewModel` chuyển trạng thái sang `NoteUiState.Error`, hiển thị Toast/Banner thông báo rõ ràng cho người dùng thay vì làm hỏng ứng dụng.

### 3️⃣ **Kịch bản 3: Từ chối cấp quyền Camera / Thư viện ảnh / Notification**
- **Hiện tượng:** Từ chối khi ứng dụng xin quyền chụp ảnh đơn thuốc hoặc xin quyền gửi thông báo.
- **Xử lý:** Ứng dụng sử dụng `ActivityResultLauncher`, kiểm tra kết quả và hiển thị thông báo dịu dàng *"Không thể đọc dữ liệu hình ảnh vỏ hộp thuốc"* mà không bị gián đoạn luồng công việc.

### 4️⃣ **Kịch bản 4: Xoay màn hình (Configuration Changes / Screen Rotation)**
- **Hiện tượng:** Xoay ngang/dọc điện thoại khi AI đang tư vấn cách dùng thuốc hoặc đang nhập giờ uống.
- **Xử lý:** Dữ liệu và trạng thái được lưu giữ 100% trong `NoteViewModel` và `StateFlow`. Giao diện tự động khôi phục dữ liệu không bị mất văn bản hay gọi lại API trùng lặp.

---

## 📂 6. Thư Mục Tài Liệu Báo Cáo (`docs/`)

Toàn bộ hồ sơ đồ án Buổi 14 được lưu trữ tại thư mục [`docs/`](docs/):
- 📑 [File Báo Báo Đồ Án](docs/Bao_Cao_Do_An_Smart_Assistant.md) (`docs/Bao_Cao_Do_An_Smart_Assistant.md`)
- 📊 [Slide Thuyết Trình Kiến Trúc](docs/Slide_Thuyet_Trinh_Smart_Assistant.md) (`docs/Slide_Thuyet_Trinh_Smart_Assistant.md`)
- 🎥 [Video Giới Thiệu & Demo Sản Phẩm](docs/Video_Demo_Huong_Dan.md) (`docs/Video_Demo_Huong_Dan.md`)
