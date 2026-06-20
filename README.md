# 🍽️ Restaurant Management System

> Một hệ thống quản lý nhà hàng toàn diện (Restaurant Management System) tích hợp đồng bộ giữa Backend **Spring Boot** mạnh mẽ và Frontend **React** hiện đại, hỗ trợ các tính năng thời gian thực (realtime), thanh toán trực tuyến và phân quyền chi tiết.

<p align="center">
  <a href="#-tính-năng-nổi-bật">Tính năng</a> •
  <a href="#-công-nghệ-sử-dung">Công nghệ</a> •
  <a href="#-cấu-trúc-dự-án">Cấu trúc</a> •
  <a href="#%EF%B8%8F-hướng-dẫn-cài-đặt">Cài đặt</a> •
  <a href="#-tài-khoản-thử-nghiệm">Tài khoản</a> •
  <a href="#-cấu-hình--lưu-ý">Cấu hình</a>
</p>

---

## ✨ Tính năng nổi bật

- 📂 **Quản lý Thực đơn & Món ăn**: APIs RESTful chuẩn xác để quản lý danh sách món ăn, giá cả, và danh mục.
- 💬 **Trò chuyện trực tuyến (Real-time Chat)**: Phòng chat thời gian thực giữa khách hàng và nhân viên sử dụng WebSocket + STOMP, lưu trữ dữ liệu trực tiếp trong SQL Server (đã lược bỏ Firebase).
- 💳 **Thanh toán đa dạng**: Hỗ trợ hai phương thức thanh toán phổ biến: tiền mặt (Cash) và Ví điện tử **MoMo**.
- 📣 **Thông báo & Tác vụ ngầm**: Sử dụng **RabbitMQ** và **WebSocket** để xử lý các tác vụ nền bất đồng bộ và đồng bộ dữ liệu trạng thái món ăn tức thì.
- 🔒 **Bảo mật & Phân quyền**: Bảo mật API với **Spring Security** kết hợp với cơ chế **Nimbus JWT Token**. Phân quyền rõ ràng cho Admin, Đầu bếp (Chef) và Khách hàng (User).
- ⚡ **Giới hạn lưu lượng (Rate Limiting)**: Tích hợp thư viện **Bucket4j** giúp bảo vệ API chống spam và tấn công từ chối dịch vụ.
- 🖼️ **Quản lý hình ảnh**: Đồng bộ hóa và lưu trữ hình ảnh món ăn chuyên nghiệp trên dịch vụ đám mây **Cloudinary**.

---

## 🛠️ Công nghệ sử dụng

Hệ thống được xây dựng trên các công nghệ hiện đại và mạnh mẽ:

### 💻 Backend (Spring Boot Ecosystem)
* [![Java](https://img.shields.io/badge/Java_17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.oracle.com/java/) — Ngôn ngữ lập trình chính và nền tảng JDK 17.
* [![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.3.5-6DB33F?style=flat-square&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot) — Framework phát triển ứng dụng Java Web.
* [![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security) — Quản lý xác thực và phân quyền người dùng.
* [![JWT](https://img.shields.io/badge/Nimbus_JWT-000000?style=flat-square&logo=json-web-tokens&logoColor=white)](https://connect2id.com/products/nimbus-jose-jwt) — Token bảo mật cho REST APIs.
* [![Hibernate](https://img.shields.io/badge/Hibernate_JPA-59666C?style=flat-square&logo=hibernate&logoColor=white)](https://hibernate.org/) — Quản lý ORM và tương tác cơ sở dữ liệu.
* [![RabbitMQ](https://img.shields.io/badge/RabbitMQ_AMQP-FF6600?style=flat-square&logo=rabbitmq&logoColor=white)](https://www.rabbitmq.com/) — Message broker xử lý tác vụ bất đồng bộ.
* [![WebSocket](https://img.shields.io/badge/WebSocket_STOMP-010101?style=flat-square&logo=socket.io&logoColor=white)](https://spring.io/guides/gs/messaging-stomp-websocket/) — Truyền tải dữ liệu thời gian thực.
* [![Bucket4j](https://img.shields.io/badge/Bucket4j_RateLimiter-FF4F00?style=flat-square&logo=speedtest&logoColor=white)](https://github.com/bucket4j/bucket4j) — Cơ chế chống spam API.
* [![Cloudinary](https://img.shields.io/badge/Cloudinary-3448C5?style=flat-square&logo=cloudinary&logoColor=white)](https://cloudinary.com/) — Quản lý và lưu trữ hình ảnh món ăn trực tuyến.

### 🎨 Frontend (React App)
* [![React](https://img.shields.io/badge/React_19.2-20232A?style=flat-square&logo=react&logoColor=61DAFB)](https://react.dev/) — Thư viện xây dựng giao diện người dùng.
* [![Ant Design](https://img.shields.io/badge/Ant_Design-0170FE?style=flat-square&logo=antdesign&logoColor=white)](https://ant.design/) — Thư viện UI components chất lượng cao.
* [![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS_3.4-38B2AC?style=flat-square&logo=tailwind-css&logoColor=white)](https://tailwindcss.com/) — Tiện ích CSS giúp tùy biến giao diện nhanh chóng.
* [![Bootstrap](https://img.shields.io/badge/Bootstrap_4.6-7952B3?style=flat-square&logo=bootstrap&logoColor=white)](https://getbootstrap.com/) & [React Bootstrap](https://react-bootstrap.github.io/) — Grid system và components responsive.
* [![Axios](https://img.shields.io/badge/Axios-5A29E4?style=flat-square&logo=axios&logoColor=white)](https://axios-http.com/) — HTTP client gọi RESTful APIs từ backend.
* [![Lucide React](https://img.shields.io/badge/Lucide_React-F5A623?style=flat-square&logo=feather&logoColor=white)](https://lucide.dev/) — Bộ icon vector hiện đại.

### 🗄️ Database, Infrastructure & Tools
* [![SQL Server](https://img.shields.io/badge/MS_SQL_Server-CC2927?style=flat-square&logo=microsoft-sql-server&logoColor=white)](https://www.microsoft.com/en-us/sql-server) — Hệ quản trị cơ sở dữ liệu quan hệ lưu trữ dữ liệu chính.
* [![Docker](https://img.shields.io/badge/Docker_Compose-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/) — Ảo hóa và quản lý container dịch vụ bổ trợ.

---

## 📂 Cấu trúc dự án

```text
RestaurantManagementSystem/
 ├── 📂 RestaurantApp/           # Backend Spring Boot (Maven)
 │    ├── 📂 src/                # Mã nguồn Java & Resources (Properties, Templates...)
 │    ├── 📂 native/             # Chứa DLL hỗ trợ SQL Server Windows Auth
 │    ├── 📄 Dockerfile          # Cấu hình container cho Backend
 │    └── 📄 pom.xml             # Quản lý dependencies của Spring Boot
 ├── 📂 restaurant-app/          # Frontend React
 │    ├── 📂 src/                # Components, Pages, WebSocket logic, APIs
 │    ├── 📂 public/             # File tĩnh & HTML Template
 │    ├── 📄 .env.example        # File mẫu cấu hình biến môi trường
 │    └── 📄 package.json        # Danh sách thư viện Node.js (React, AntD, Tailwind)
 ├── 📂 assets/                  # Tài liệu và hình ảnh hiển thị (Banners, v.v.)
 ├── 📄 docker-compose.yml       # Cấu hình khởi chạy nhanh SQL Server & RabbitMQ
 ├── 📄 restaurantdb_sqlserver.sql # Script khởi tạo Database
 ├── 📄 run-backend.bat          # File thực thi khởi chạy nhanh Backend trên Windows
 └── 📄 run-frontend.bat         # File thực thi khởi chạy nhanh Frontend trên Windows
```

---

## ⚙️ Hướng dẫn cài đặt

> [!IMPORTANT]
> **Yêu cầu hệ thống tối thiểu:**
> - Hệ điều hành Windows (khuyên dùng khi chạy local).
> - Đã cài đặt **JDK 17** và **Node.js** (đã cấu hình PATH).
> - **SQL Server** đang hoạt động tại cổng mặc định `localhost:1433`.
> - Đã cài đặt và chạy cơ sở dữ liệu `restaurantdb` (xem chi tiết ở mục bên dưới).

---

### 1. Chạy Backend (Spring Boot)

#### Cách 1: Khởi động nhanh (Khuyên dùng trên Windows)
Nhấp đúp chuột hoặc chạy file script `.bat` tại thư mục gốc của dự án:
```powershell
.\run-backend.bat
```
*(Cách này sẽ tự động nạp thư viện Native SQL Server Windows Authentication và khởi chạy ứng dụng).*

#### Cách 2: Khởi chạy thủ công từ terminal
Nếu muốn chạy trực tiếp bằng Maven Wrapper (không cần cài đặt Maven thủ công, Maven sẽ tự tải về):
```powershell
cd RestaurantApp
.\mvnw.cmd spring-boot:run
```

Khi chạy thành công, API backend sẽ hoạt động tại:
```text
http://localhost:8080
```
Bạn có thể kiểm tra danh sách món ăn qua API:
👉 [http://localhost:8080/api/dishes](http://localhost:8080/api/dishes)

> [!TIP]
> **Xử lý xung đột cổng (Port 8080):**
> Nếu cổng `8080` bị chiếm dụng, bạn có thể tìm và tắt tiến trình đang chiếm dụng cổng này:
> ```powershell
> # Tìm ID tiến trình (PID) đang chạy ở port 8080
> Get-NetTCPConnection -LocalPort 8080 | Select-Object OwningProcess
> 
> # Tắt tiến trình đó
> Stop-Process -Id <PID> -Force
> ```

---

### 2. Chạy Frontend (React)

#### Cách 1: Khởi động nhanh
Mở một terminal mới tại thư mục gốc của dự án và chạy:
```powershell
.\run-frontend.bat
```

#### Cách 2: Khởi chạy thủ công từ terminal
Di chuyển vào thư mục frontend và khởi động dự án:
```powershell
cd restaurant-app
npm install
npm start
```

> [!NOTE]
> **Sau khi giải nén project:** Thư mục `restaurant-app/node_modules`, `restaurant-app/build` và `RestaurantApp/target` được chủ động loại bỏ để giảm dung lượng. Đây là file sinh tự động, không phải mã nguồn. Hãy chạy `npm install` một lần trước khi chạy frontend; Maven Wrapper sẽ tự tạo lại `target` khi chạy backend. Không cần đưa các thư mục này vào file `.zip` khi nộp hoặc chuyển project.

Khi chạy thành công, ứng dụng React sẽ tự động mở trên trình duyệt tại:
```text
http://localhost:3000
```

---

## 🔑 Tài khoản thử nghiệm

Hệ thống đã được tạo sẵn dữ liệu thử nghiệm tương ứng với các vai trò khác nhau. Hãy đăng nhập để trải nghiệm:

| Vai trò (Role) | Tài khoản (Username) | Mật khẩu (Password) | Quyền hạn & Chức năng |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `admin` | `123` | Quản lý toàn bộ hệ thống, thực đơn, nhân viên, doanh thu. |
| **Đầu bếp (Chef)** | `bep1` | `123` | Theo dõi đơn món từ khách hàng, thay đổi trạng thái chế biến. |
| **Khách hàng (User)** | `khach3` | `123` | Đặt bàn, gọi món, nhắn tin với nhân viên và thanh toán. |

---

## 🔧 Cấu hình & Lưu ý

### 1. Cấu hình biến môi trường Frontend
Đảm bảo file `restaurant-app/.env` chứa đầy đủ cấu hình kết nối tới REST API và Websocket như sau:
```env
REACT_APP_BASE_URL=http://localhost:8080/api
REACT_APP_FALLBACK_BASE_URL=http://localhost:8081/api
REACT_APP_SOCKET=http://localhost:8080/ws
REACT_APP_FALLBACK_SOCKET=http://localhost:8081/ws
```
*(Sau khi thay đổi file `.env`, bạn cần dừng và chạy lại Frontend bằng lệnh `npm start` để cập nhật).*

### 2. Cấu hình Cơ sở dữ liệu (Database Connection)
File cấu hình database của backend nằm tại: `RestaurantApp/src/main/resources/application.properties`

* **Mặc định (Dùng Windows Authentication)**:
  Sử dụng tài khoản Windows đang đăng nhập để kết nối với SQL Server mà không cần cung cấp user/password:
  ```properties
  spring.datasource.url=${DB_URL:jdbc:sqlserver://localhost:1433;databaseName=restaurantdb;encrypt=true;trustServerCertificate=true;integratedSecurity=true}
  spring.datasource.username=${DB_USERNAME:}
  spring.datasource.password=${DB_PASSWORD:}
  ```

* **Kết nối bằng tài khoản SQL Server (`sa`)**:
  Nếu bạn không muốn sử dụng Windows Authentication, hãy chỉnh sửa như sau:
  ```properties
  spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=restaurantdb;encrypt=true;trustServerCertificate=true
  spring.datasource.username=sa
  spring.datasource.password=mat_khau_sql_server_cua_ban
  ```

---

### 3. Hướng dẫn Nhập (Import) Cơ sở dữ liệu
File script database `restaurantdb_sqlserver.sql` đã được định dạng chuẩn **UTF-8 BOM** và các chuỗi Tiếng Việt đều sử dụng ký tự `N'...'` để tránh lỗi hiển thị font.

* **Sử dụng SQL Server Management Studio (SSMS)**:
  `File` > `Open` > `File...` > Chọn `restaurantdb_sqlserver.sql` > Nhấp nút `Execute`.

* **Sử dụng dòng lệnh `sqlcmd` (Windows)**:
  * Nếu dùng Windows Authentication:
    ```powershell
    sqlcmd -S localhost -E -f 65001 -i restaurantdb_sqlserver.sql
    ```
  * Nếu dùng tài khoản `sa`:
    ```powershell
    sqlcmd -S localhost -U sa -P "mat_khau_sql_server_cua_ban" -f 65001 -i restaurantdb_sqlserver.sql
    ```

---

### 4. Các lưu ý bổ sung
- **RabbitMQ**: Khi chạy local, tác vụ gửi nhận tin nhắn thông qua RabbitMQ mặc định tắt (`RABBITMQ_AUTO_STARTUP=false`) để tránh spam log lỗi nếu bạn chưa cài RabbitMQ. Để kích hoạt, hãy bật RabbitMQ và cấu hình `RABBITMQ_AUTO_STARTUP=true` trong file `application.properties`.
- **Docker**: Bạn có thể sử dụng `docker-compose.yml` để dựng nhanh môi trường SQL Server và RabbitMQ. Khi chạy backend thông qua Docker container, cổng backend mặc định sẽ ánh xạ tới `http://localhost:8081`.
- **Cloudinary**: Để tính năng tải lên hình ảnh món ăn hoạt động tốt nhất, hãy cấu hình key kết nối Cloudinary của bạn trong file cấu hình backend.

---
<p align="center">Chúc bạn có trải nghiệm tuyệt vời khi phát triển và thử nghiệm dự án! 🚀</p>
