# SLIDE THUYẾT TRÌNH BÁO CÁO ĐỒ ÁN QUẢN LÝ LỊCH UỐNG THUỐC (BUỔI 14)

## Slide 1: Trang tiêu đề
- Đề tài: Ứng Dụng Quản Lý Lịch Uống Thuốc & Trợ Lý Tư Vấn Sức Khỏe AI
- Sinh viên thực hiện: Lê Nguyễn Đăng Khoa — MSSV: 2500112301
- Giảng viên hướng dẫn môn AI Mobile App - VLSC

## Slide 2: Đặt vấn đề & Bài toán giải quyết
- Khó khăn trong việc nhớ lịch uống thuốc đúng giờ của bệnh nhân và người cao tuổi
- Nhu cầu nhắc nhở chính xác và đọc đơn thuốc từ ảnh chụp

## Slide 3: Kiến trúc ứng dụng (MVVM Architecture)
- Sơ đồ tương tác giữa View <-> ViewModel <-> Repository <-> Room DB / AlarmManager / Gemini REST API
- Tối ưu hiệu năng với Kotlin Coroutines & Flow

## Slide 4: Tính năng nổi bật & Demo
- Màn hình 1: Danh sách lịch uống thuốc & Tìm kiếm thời gian thực
- Màn hình 2: Chi tiết đơn thuốc, đặt giờ nhắc & Trợ lý AI Gemini đọc đơn thuốc từ camera

## Slide 5: Bảo mật & Xử lý ngoại lệ
- Đọc API Key bảo mật từ BuildConfig & local.properties
- Xử lý 4 kịch bản lỗi: Mất mạng, HTTP 400/403/429, từ chối quyền thông báo/camera, xoay màn hình
