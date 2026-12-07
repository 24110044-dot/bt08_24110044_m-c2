# Category CRUD API

## 1. Giới thiệu

Project xây dựng REST API quản lý Category bằng Java 17 và Spring Boot 4.1.2.
API lưu dữ liệu Category vào SQL Server, hỗ trợ upload icon và kiểm tra quan hệ
với Product.

## 2. Công nghệ sử dụng

| Công nghệ | Dependency/cách sử dụng |
|---|---|
| Java 17 | Phiên bản Java trong `pom.xml` |
| Spring Boot 4.1.2 | Parent Maven |
| Spring Web | `spring-boot-starter-webmvc` |
| Spring Data JPA | `spring-boot-starter-data-jpa` |
| Hibernate | ORM đi kèm Spring Data JPA |
| SQL Server | Driver `mssql-jdbc` |
| Lombok | Getter, setter và constructor cho Entity/Model |
| Springdoc OpenAPI | `springdoc-openapi-starter-webmvc-ui` 3.2.1 |
| MultipartFile | Nhận file upload qua Spring Web; không phải dependency riêng |
| Validation | `spring-boot-starter-validation` |
| Apache Commons IO | `commons-io` 2.20.0, xử lý phần mở rộng file |

## 3. Cấu trúc project

```text
src/main/java/com/example/bt08/
├── config/                 # Cấu hình thư mục lưu file
├── controller/             # Điều hướng trang gốc
│   └── api/                # REST API và xử lý ngoại lệ
├── entity/                 # Category, Product và mapping JPA
├── exception/              # Ngoại lệ nghiệp vụ và lưu trữ
├── model/                  # Response dùng chung
├── repository/             # Truy vấn SQL Server qua Spring Data JPA
└── service/                # Nghiệp vụ Category và lưu file
src/main/resources/
└── application.properties  # Cấu hình database, upload, Swagger
src/test/                   # Unit test
.vscode/launch.json         # Cấu hình chạy ứng dụng trong VS Code
uploads/                    # Thư mục icon, được tạo khi ứng dụng khởi động
```

Mỗi package đảm nhiệm chức năng được ghi chú trong cây thư mục; các API
Category được khai báo tại `CategoryAPIController`, còn `/` chuyển hướng tới
Swagger qua `HomeController`.

## 4. Database

Database cấu hình trong `application.properties` là `CategoryCRUD_DB` trên
SQL Server instance `MSI\MSSQLSERVER01`. Hibernate dùng
`spring.jpa.hibernate.ddl-auto=validate`: ứng dụng kiểm tra mapping, không tự
tạo database hoặc thay đổi bảng.

| Bảng | Trường quan trọng |
|---|---|
| `Categories` | `categoryId` (khóa chính), `categoryName`, `icon` |
| `Products` | `productId`, `productName`, `quantity`, `unitPrice`, `images`, `description`, `discount`, `createDate`, `status`, `categoryId` |

Quan hệ: một Category có thể có nhiều Product; mỗi Product tham chiếu một
Category qua `Products.categoryId` → `Categories.categoryId`. API từ chối xóa
Category còn Product liên kết.

Project không có ảnh chụp màn hình database; vì vậy mục hình ảnh không minh họa
bảng SQL Server.

## 5. Các chức năng chính

- Lấy danh sách Category và tìm Category theo ID.
- Thêm Category, có thể upload icon.
- Cập nhật tên và icon; bỏ icon mới thì giữ icon cũ.
- Xóa Category nếu không còn Product tham chiếu; xóa icon liên quan.
- Kiểm tra tên rỗng/trùng, định dạng và dung lượng ảnh; trả lỗi HTTP phù hợp.

Ảnh hỗ trợ JPG, JPEG, PNG, GIF và BMP, tối đa 5 MB. Tên file lưu bằng UUID
trong `uploads`.

## 6. Danh sách API

| HTTP Method | Endpoint | Chức năng |
|---|---|---|
| GET | `/api/category` | Lấy danh sách |
| POST | `/api/category/getCategory` | Tìm theo ID |
| POST | `/api/category/addCategory` | Thêm Category |
| PUT | `/api/category/updateCategory` | Cập nhật Category |
| DELETE | `/api/category/deleteCategory` | Xóa Category |

API tra cứu dùng query parameter `id`; API xóa dùng `categoryId`. API thêm và
cập nhật nhận `multipart/form-data`: `categoryName`, `categoryId` (khi cập
nhật) và `icon` tùy chọn. Tạo thành công trả `201`; dữ liệu hợp lệ trả `200`;
không tìm thấy trả `404`; tên/file không hợp lệ trả `400`; Category còn Product
trả `409`.

## 7. Hình ảnh minh họa kết quả

### Hình 1. Danh sách API trên Swagger UI

![alt text](image-3.png)

*Hình 1: Giao diện Swagger hiển thị các endpoint GET, POST, PUT và DELETE của
Category.*

### Hình 2. Thêm Category và upload icon
![alt text](image-5.png)

## 8. Hướng dẫn chạy project

**Môi trường:** Java 17, Maven Wrapper và SQL Server đang hoạt động.

**SQL Server:** ứng dụng đang dùng Windows Authentication, không cấu hình
username/password. Tài khoản Windows chạy ứng dụng cần quyền truy cập
`CategoryCRUD_DB`; JDBC cần native authentication DLL x64 phù hợp. Cấu hình
hiện tại trong `application.properties`:

```properties
spring.datasource.url=jdbc:sqlserver://MSI\\MSSQLSERVER01;databaseName=CategoryCRUD_DB;integratedSecurity=true;authenticationScheme=NativeAuthentication;encrypt=true;trustServerCertificate=true
```

Trong VS Code, mở project, chọn cấu hình
`Spring Boot-Bt08Application<bt08>` ở **Run and Debug**, nhấn `F5`. Cấu hình
`.vscode/launch.json` thêm native DLL vào `PATH`; khi server sẵn sàng nó mở
Swagger. Trang gốc `/` cũng chuyển hướng tới Swagger.

Chạy bằng Maven trong PowerShell tại thư mục project:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## 9. Kiểm thử API

- **Swagger:** mở Swagger UI, chọn endpoint, bấm **Try it out** rồi
  **Execute**. Với API thêm/cập nhật, nhập các trường form-data và chọn file
  icon nếu cần.
- **Postman:** nhập URL ở bảng API, chọn đúng HTTP Method. API thêm/cập nhật
  dùng **Body → form-data**; API tra cứu và xóa truyền ID trên query string.
- Thử ID không tồn tại để kiểm tra `404`, tên Category trùng để kiểm tra `400`,
  và xóa Category còn Product để kiểm tra `409`.

## 10. Kết luận

Project hoàn thành CRUD API Category, lưu dữ liệu qua Spring Data JPA vào SQL
Server, upload icon vào thư mục `uploads` và cung cấp Swagger UI để kiểm thử.
