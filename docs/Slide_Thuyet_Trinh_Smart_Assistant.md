# SLIDE THUYẾT TRÌNH BÁO CÁO ĐỒ ÁN (BUỔI 14)

## Slide 1: Trang tiêu đề
- Đề tài: Smart Study & Task Assistant
- Nhóm sinh viên thực hiện & MSSV
- Giảng viên hướng dẫn môn AI Mobile App - VLSC

## Slide 2: Đặt vấn đề & Bài toán giải quyết
- Khó khăn của sinh viên trong quản lý bài giảng & ghi chú
- Nhu cầu tóm tắt nhanh tài liệu và làm việc offline

## Slide 3: Kiến trúc ứng dụng (MVVM Architecture)
- Sơ đồ tương tác giữa View <-> ViewModel <-> Repository <-> Room DB / Gemini REST API
- Tối ưu hiệu năng với Kotlin Coroutines & Flow

## Slide 4: Tính năng nổi bật & Demo
- Màn hình 1: Danh sách ghi chú & Tìm kiếm thời gian thực
- Màn hình 2: Chi tiết ghi chú & Tích hợp Gemini Text / Vision API

## Slide 5: Bảo mật & Xử lý ngoại lệ
- Đọc API Key bảo mật từ BuildConfig & local.properties
- Xử lý 4 kịch bản lỗi: Mất mạng, HTTP 400/403/429, từ chối quyền, xoay màn hình
