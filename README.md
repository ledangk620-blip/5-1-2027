# 📱 Smart Assistant App - Ứng Dụng Trợ Lý Thông Minh & Quản Lý Công Việc

**Trường:** Cao đẳng Văn Lang Sài Gòn (VLSC)  
**Môn học:** Phát triển Ứng dụng Di động Tích hợp AI  
**Mốc nộp:** Buổi 14 — Nộp hồ sơ đồ án nhóm (Chiếm 60% tổng điểm kết thúc môn)  
**Link Repository GitHub Public:** [https://github.com/ledangk620-blip/5-1-2027](https://github.com/ledangk620-blip/5-1-2027)  

---

## 📝 1. Tên Đề Tài & Mô Tả Dự Án

### **Tên đề tài:** 
**Smart Study & Task Assistant** (Ứng dụng Quản lý & Hỗ trợ Học tập/Làm việc Thông minh)

### **Mô tả ngắn (Description):**
Ứng dụng **Smart Study & Task Assistant** kết hợp giữa lưu trữ cục bộ ngoại tuyến **Room Database (Offline-first)** và trí tuệ nhân tạo **Google Gemini AI (Text & Vision Multimodal)** giúp người dùng quản lý thời gian, ghi chú học tập và lập kế hoạch làm việc mượt mà. 

Ứng dụng hướng tới người dùng mục tiêu là sinh viên và người đi làm – những người cần một giải pháp lưu trữ an toàn, tìm kiếm ghi chú thông minh và trợ lý AI hỗ trợ tóm tắt văn bản, trích xuất chữ từ ảnh chụp tài liệu/slide bài giảng.

---

## 👥 2. Danh Sách Thành Viên & Phân Công Vai Trò (Vertical Slicing)

Dự án được phân chia nhiệm vụ theo mô hình **Vertical Slicing (Lát cắt dọc tính năng qua từng nhánh Git)**:

| STT | Họ và Tên | MSSV | Vai Trò (Vertical Slicing) | Nhánh Git | Trách Nhiệm Chi Tiết |
| :---: | :--- | :---: | :--- | :---: | :--- |
| **1** | **[Họ tên Trưởng nhóm]** | `[MSSV]` | **Tech Lead / System Architecture** | `feature/architecture` | • Định hướng kiến trúc MVVM, thiết lập Gradle Version Catalog, KSP, `.gitignore`, `ai-disclosure.md`. |
| **2** | **[Họ tên Thành viên 2]** | `[MSSV]` | **AI & Networking Engineer** | `feature/gemini-api` | • Tích hợp Retrofit 2, OkHttp, Header Interceptor (`x-goog-api-key`), Gemini Text & Vision API. |
| **3** | **[Họ tên Thành viên 3]** | `[MSSV]` | **Room DB & Data Specialist** | `feature/room-db` | • Thiết kế Room CSDL cục bộ (`@Entity`, `@Dao`, `@Database`), Repository Pattern & Offline Cache. |
| **4** | **[Họ tên Thành viên 4]** | `[MSSV]` | **UI/UX & Quality Assurance (QA)** | `feature/ui-screens` | • Xây dựng giao diện Jetpack/Material 3, ListAdapter + DiffUtil, ViewModel & Kiểm thử 4 kịch bản lỗi. |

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

| Màn hình 1: Danh sách & Tìm kiếm | Màn hình 2: Chi tiết & Soạn thảo | Màn hình 3: Trợ lý AI Gemini Multimodal |
| :---: | :---: | :---: |
| ![Screen 1](screenshots/screen_1_list.png) | ![Screen 2](screenshots/screen_2_detail.png) | ![Screen 3](screenshots/screen_3_ai.png) |

---

## 🧪 5. Kết Quả Tự Kiểm Thử 4 Kịch Bản Lỗi (Error Test Scenarios)

Nhóm đã thực hiện kiểm thử thực tế 4 kịch bản ngoại lệ để đảm bảo trải nghiệm người dùng không bị vỡ/crash:

### 1️⃣ **Kịch bản 1: Mất kết nối mạng (No Internet Connection)**
- **Hiện tượng:** Người dùng tắt Wifi/4G khi sử dụng app.
- **Xử lý:** Ứng dụng tự động phát hiện qua `NetworkUtils`, hiển thị Banner cảnh báo màu cam *"⚠️ Mất kết nối Internet - Đang dùng Room DB offline"*. Người dùng vẫn xem, thêm, sửa, xóa ghi chú bình thường trên Room DB cục bộ.

### 2️⃣ **Kịch bản 2: Lỗi HTTP API (`400`, `403`, `429`)**
- **Hiện tượng:** Nhập API Key sai (`403`), yêu cầu lỗi (`400`), hoặc vượt giới hạn lượt gọi Gemini API (`429`).
- **Xử lý:** Tầng Repository bọc kết quả trong `Result<T>` và bắt mã HTTP. `NoteViewModel` chuyển trạng thái sang `NoteUiState.Error`, hiển thị Toast/Banner thông báo rõ ràng cho người dùng thay vì làm hỏng ứng dụng (Crash).

### 3️⃣ **Kịch bản 3: Từ chối cấp quyền Camera / Thư viện ảnh**
- **Hiện tượng:** Người dùng bấm từ chối khi app xin quyền đọc ảnh/máy ảnh.
- **Xử lý:** Ứng dụng sử dụng `ActivityResultLauncher` thế hệ mới, kiểm tra kết quả trả về `null` và hiển thị thông báo dịu dàng *"Không thể đọc dữ liệu hình ảnh"* mà không bị gián đoạn luồng công việc.

### 4️⃣ **Kịch bản 4: Xoay màn hình (Configuration Changes / Screen Rotation)**
- **Hiện tượng:** Người dùng xoay ngang/dọc điện thoại khi AI đang phản hồi hoặc đang nhập văn bản.
- **Xử lý:** Dữ liệu và trạng thái được lưu giữ 100% trong `NoteViewModel` và `StateFlow`. Giao diện tự động khôi phục dữ liệu không bị mất văn bản hay gọi lại API trùng lặp.

---

## 📂 6. Thư Mục Tài Liệu Báo Cáo (`docs/`)

Toàn bộ hồ sơ đồ án Buổi 14 được lưu trữ tại thư mục [`docs/`](docs/):
- 📑 [File Báo Báo Đồ Án](docs/Bao_Cao_Do_An_Smart_Assistant.md) (`docs/Bao_Cao_Do_An_Smart_Assistant.md`)
- 📊 [Slide Thuyết Trình Kiến Trúc](docs/Slide_Thuyet_Trinh_Smart_Assistant.md) (`docs/Slide_Thuyet_Trinh_Smart_Assistant.md`)
- 🎥 [Video Giới Thiệu & Demo Sản Phẩm](docs/Video_Demo_Huong_Dan.md) (`docs/Video_Demo_Huong_Dan.md`)
