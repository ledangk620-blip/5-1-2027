# SLIDE THUYẾT TRÌNH BÁO CÁO ĐỒ ÁN NHẮC UỐNG THUỐC (BUỔI 14)

## Slide 1: Trang tiêu đề
- Đề tài: Smart Medicine Reminder
- Nhóm sinh viên thực hiện & MSSV
- Giảng viên hướng dẫn môn AI Mobile App - VLSC

## Slide 2: Đặt vấn đề & Bài toán giải quyết
- Nguy cơ quên lịch uống thuốc và uống sai liều lượng ở người bệnh/người cao tuổi
- Nhu cầu nhắc nhở đúng giờ và đọc đơn thuốc từ ảnh chụp

## Slide 3: Kiến trúc ứng dụng (MVVM Architecture)
- Sơ đồ tương tác giữa View <-> ViewModel <-> Repository <-> Room DB / AlarmManager / Gemini REST API
- Tối ưu hiệu năng với Kotlin Coroutines & Flow

## Slide 4: Tính năng nổi bật & Demo
- Màn hình 1: Danh sách lịch uống thuốc trong ngày & Tìm kiếm real-time
- Màn hình 2: Chi tiết thuốc, đặt giờ nhắc & Tích hợp Gemini Text / Vision OCR đơn thuốc

## Slide 5: Bảo mật & Xử lý ngoại lệ
- Đọc API Key bảo mật từ BuildConfig & local.properties
- Xử lý 4 kịch bản lỗi: Mất mạng, HTTP 400/403/429, từ chối quyền, xoay màn hình
