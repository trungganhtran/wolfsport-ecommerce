# WolfSport - Website bán dụng cụ thể thao

## Yêu cầu
- JDK 17, MySQL 8.x (khuyến nghị MySQL Community/Workbench, XAMPP/MariaDB có thể lỗi tương thích)
- Có internet ở lần chạy đầu (tải thư viện Maven)

## Cài đặt
1. Mở MySQL Workbench, chọn File > Open SQL Script > `database/wolfsport_backup.sql`, bấm nút tia sét.
2. Mở `src/main/resources/application.properties`, sửa `spring.datasource.username` và `spring.datasource.password` cho đúng MySQL của máy.
3. Mở terminal trong thư mục project, chạy:  `mvnw.cmd spring-boot:run`  (Linux/Mac: `./mvnw spring-boot:run`)
4. Mở trình duyệt: http://localhost:8080

## Tài khoản
- Admin: admin@wolfsport.com / <mật khẩu của bạn>
- Khách hàng: an@gmail.com / <mật khẩu của bạn>