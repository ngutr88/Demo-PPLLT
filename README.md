# Sales AOP Demo — Hệ thống Web Quản lý Bán hàng ứng dụng Spring AOP & AspectJ

Sản phẩm Demo minh họa đề tài **Nghiên cứu và Ứng dụng Lập trình hướng lát cắt (Aspect-Oriented Programming – AOP)** theo đúng đặc tả Chương 3 trong báo cáo.

## 1. Công nghệ áp dụng (Bảng 3.1)
- **Frontend:** HTML5, Bootstrap 5, Thymeleaf 3.x, Chart.js
- **Backend:** Java 17+, Spring Boot 3.4.5
- **AOP:** Spring AOP & AspectJ 1.9.x (`@EnableAspectJAutoProxy`, `@Around`, `@Before`, `@AfterThrowing`, `@Order`)
- **Database:** H2 In-Memory (mặc định chạy ngay không cần cài DB; hỗ trợ cấu hình MySQL 8.x trong `application.properties`)

## 2. Kiến trúc phân tách Core Concerns & Cross-Cutting Concerns (Mục 3.2)

### Core Concerns (`com.aopdemo.sales.service`) — Tuân thủ SRP
- `AuthService`: Đăng nhập, đăng ký tài khoản (mã hóa SHA-256).
- `ProductService`: CRUD & tìm kiếm sản phẩm.
- `OrderService`: Tạo đơn hàng, tự động trừ/hoàn tồn kho, cập nhật trạng thái, xóa đơn.
- `DashboardService`: Tổng hợp doanh thu, đơn hàng, cảnh báo tồn kho và số liệu AOP.

### Cross-Cutting Concerns (`com.aopdemo.sales.aspect`)
1. `LoggingAspect` (`@Order(1)`, `@Around`): Chặn mọi Join Point tại `com.aopdemo.sales.service.*` (trừ `AuditLogService`), tự động đo thời gian thực thi (ms), ẩn mật khẩu (`******`), ghi Console theo chuẩn SLF4J và lưu vào bảng `audit_logs`.
2. `AuthorizationAspect` (`@Order(2)`, `@Before`): Chặn trước mọi phương thức gắn `@RequireAuth` hoặc `@RequireRole({Role.ADMIN})`. Chặn tài khoản `STAFF` hoặc khách chưa đăng nhập trước khi logic lõi chạy.
3. `ExceptionHandlingAspect` (`@Order(3)`, `@AfterThrowing`): Bắt và chuẩn hóa log mọi ngoại lệ phát sinh từ tầng Service.

## 3. Hướng dẫn chạy Demo & Kiểm thử

```powershell
# Chạy toàn bộ 10 test (4 test cơ sở + 5 test tích hợp AOP + 1 context test)
.\mvnw.cmd test

# Khởi chạy ứng dụng web tại http://localhost:8080
.\mvnw.cmd spring-boot:run
```

### Tài khoản Demo có sẵn
| Vai trò | Username | Password | Quyền hạn |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `admin` | `admin123` | Toàn quyền (CRUD Sản phẩm, Đơn hàng, Dashboard, Audit Logs) |
| **Nhân viên (Staff)** | `staff` | `staff123` | Xem Dashboard/Sản phẩm, Tạo & xử lý Đơn hàng; **bị `AuthorizationAspect` chặn** khi Thêm/Sửa/Xóa Sản phẩm hoặc Xóa Đơn hàng |
