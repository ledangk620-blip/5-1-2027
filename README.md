# 📱 Smart Assistant App - Ứng Dụng Trợ Lý Thông Minh & Quản Lý Công Việc

---

## 📝 1. Tên Đề Tài & Mô Tả Dự Án

### **Tên đề tài:** 
**Smart Study & Task Assistant** (Ứng dụng Quản lý & Hỗ trợ Học tập/Làm việc Thông minh)

### **Mô tả ngắn (Description):**
Ứng dụng **Smart Study & Task Assistant** được phát triển nhằm giải quyết bài toán quản lý thời gian, ghi chú và lập kế hoạch công việc chưa hiệu quả của người dùng trong môi trường học tập và làm việc hiện đại. Hiện nay, người dùng thường mất nhiều thời gian cho việc ghi chép thủ công, tổng hợp kiến thức từ nhiều nguồn và dễ bỏ lỡ các mốc hạn quan trọng. 

Ứng dụng hướng tới **người dùng mục tiêu** là *học sinh, sinh viên và người đi làm (knowledge workers)* – những người có nhu cầu sắp xếp lịch trình cá nhân, ghi chú nhanh và tìm kiếm một giải pháp hỗ trợ tư duy, tóm tắt tài liệu thông minh. Với mô hình kết hợp **Offline-first (Room Database)** và **AI Trực tuyến (Google Gemini API)**, ứng dụng mang lại trải nghiệm mượt mà, lưu trữ dữ liệu an toàn cục bộ và mở rộng khả năng xử lý thông tin vượt trội nhờ trí tuệ nhân tạo.

---

## 👥 2. Danh Sách Thành Viên & Phân Công Vai Trò (Vertical Slicing)

Dự án được phân chia nhiệm vụ theo mô hình **Vertical Slicing (Lát cắt dọc tính năng)**, đảm bảo mỗi thành viên làm chủ một phân vùng chuyên môn từ logic đến tích hợp và kiểm thử:

| STT | Họ và Tên | MSSV | Vai Trò (Vertical Slicing) | Trách Nhiệm Chi Tiết |
| :---: | :--- | :---: | :--- | :--- |
| **1** | **[Họ tên Trưởng nhóm]** | `[MSSV]` | **Tech Lead / System Architecture** | • Định hướng kiến trúc tổng thể (Clean Architecture / MVVM).<br>• Thiết lập dự án gốc, cấu hình Dependency Injection (Hilt/Koin) và Navigation.<br>• Phụ trách Module Quản lý Hệ thống & Core App Framework. |
| **2** | **[Họ tên Thành viên 2]** | `[MSSV]` | **AI & Networking Engineer** | • Tích hợp Google Gemini API (Text & Multimodal).<br>• Phụ trách tầng Networking (Retrofit, OkHttp, Ktor), xử lý API Key, Streaming Response và Prompt Engineering.<br>• Xử lý ngoại lệ kết nối mạng và chuyển đổi dữ liệu AI. |
| **3** | **[Họ tên Thành viên 3]** | `[MSSV]` | **Room DB & Data Specialist** | • Thiết kế CSDL cục bộ với Room Database (Entities, DAOs, Database Migrations).<br>• Phụ trách Repository Pattern và bộ cache offline.<br>• Xử lý truy vấn dữ liệu, tìm kiếm full-text và đồng bộ hóa trạng thái dữ liệu. |
| **4** | **[Họ tên Thành viên 4]** | `[MSSV]` | **UI/UX & Quality Assurance (QA)** | • Xây dựng giao diện người dùng theo chuẩn Material 3 (Jetpack Compose / XML Layouts).<br>• Phụ trách trải nghiệm người dùng (UX flow, animations, theme Dark/Light).<br>• Viết Unit Tests & UI Tests (Espresso/Compose Test), kiểm thử hiệu năng và đảm bảo chất lượng. |

---

## 🤖 3. Hướng Tích Hợp AI Dự Kiến (Google Gemini API)

Ứng dụng tận dụng sức mạnh của **Google Gemini API** với hai nhóm tính năng cốt lõi:

### 📄 **A. Gemini Text API (Xử lý Văn bản & Ngôn ngữ)**
1. **Tóm tắt & Trích xuất Ý chính (Text Summarization):**
   - Tự động phân tích các bài ghi chú, bài báo dài hoặc tài liệu học tập để đưa ra danh sách các điểm chính (*bullet points*) ngắn gọn.
2. **Lập Kế hoạch & Nhắc nhở Tự động (Smart Scheduling):**
   - Người dùng nhập mô tả thô (Ví dụ: *"Tuần sau tui có bài thi Android vào thứ 5 và cần nộp báo cáo môn AI vào thứ 6"*), Gemini Text API sẽ trích xuất thời gian, môn học và tự động đề xuất danh sách việc cần làm (To-Do list) lên lịch ứng dụng.
3. **Trợ lý Hỏi & Đáp (Interactive AI Tutor / Assistant):**
   - Giải đáp thắc mắc chuyên môn, gợi ý hướng giải quyết bài tập hoặc đề xuất dàn ý cho bài viết/báo cáo.

### 🖼️ **B. Gemini Multimodal API (Xử lý Đa phương thức - Text & Vision)**
1. **Đọc & Trích xuất Tài liệu từ Hình ảnh (Image-to-Text & OCR Semantic):**
   - Người dùng chụp ảnh slide bài giảng, trang sách hoặc ghi chú viết tay. Gemini Multimodal API phân tích hình ảnh, đọc chữ và chuyển đổi thành ghi chú có định dạng Markdown.
2. **Giải Thích Chi Tiết Biểu Đồ & Hình Ảnh (Visual Explanation):**
   - Phân tích các hình ảnh sơ đồ, biểu đồ hoặc công thức học tập từ camera/thư viện ảnh để cung cấp giải thích chi tiết cho người dùng.
3. **Tự động Phân Loại & Gắn Tag Hình Ảnh (Smart Visual Tagging):**
   - Phân loại hình ảnh tài liệu được tải lên thành các chủ đề tương ứng (ví dụ: *Toán học, Lập trình, Hóa học, Lịch công việc*) và tự động gán nhãn dữ liệu.

---

## 🛠️ 4. Công Nghệ Sử Dụng (Tech Stack Dự Kiến)

- **Ngôn ngữ:** Kotlin
- **Kiến trúc:** MVVM / Clean Architecture
- **UI Framework:** Jetpack Compose (hoặc Material Design Components)
- **Local Database:** Room Database
- **Asynchronous:** Kotlin Coroutines & Flow
- **Networking:** Retrofit2 / OkHttp3 / Google AI SDK for Android
- **AI Engine:** Google Gemini SDK (`com.google.ai.client.generativeai`)
