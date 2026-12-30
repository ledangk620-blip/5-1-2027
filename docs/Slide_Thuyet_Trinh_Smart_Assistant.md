# SLIDE THUYẾT TRÌNH BÁO CÁO ĐỒ ÁN NHÀ HÀNG (BUỔI 14)

## Slide 1: Trang tiêu đề
- Đề tài: Smart Restaurant Menu Assistant
- Nhóm sinh viên thực hiện & MSSV
- Giảng viên hướng dẫn môn AI Mobile App - VLSC

## Slide 2: Đặt vấn đề & Bài toán giải quyết
- Khó khăn trong cập nhật thực đơn và tư vấn món ăn cho khách
- Nhu cầu đọc menu từ ảnh chụp và quản lý thực đơn offline

## Slide 3: Kiến trúc ứng dụng (MVVM Architecture)
- Sơ đồ tương tác giữa View <-> ViewModel <-> Repository <-> Room DB / Gemini REST API
- Tối ưu hiệu năng với Kotlin Coroutines & Flow

## Slide 4: Tính năng nổi bật & Demo
- Màn hình 1: Danh sách món ăn & Tìm kiếm thực đơn thời gian thực
- Màn hình 2: Chi tiết món ăn & Tích hợp Gemini Text / Vision API đọc Menu

## Slide 5: Bảo mật & Xử lý ngoại lệ
- Đọc API Key bảo mật từ BuildConfig & local.properties
- Xử lý 4 kịch bản lỗi: Mất mạng, HTTP 400/403/429, từ chối quyền, xoay màn hình
