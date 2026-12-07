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
├── controller/             # Điều hướng trang gốc và REST API
│   └── api/                # CategoryAPIController, ProductAPIController, xử lý ngoại lệ
├── entity/                 # Category, Product và mapping JPA
├── exception/              # Ngoại lệ nghiệp vụ và lưu trữ
├── model/                  # Response và ProductRequest
├── repository/             # Truy vấn SQL Server qua Spring Data JPA
└── service/                # Nghiệp vụ Category, Product và lưu file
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
- CRUD Product, liên kết mỗi Product với một Category.
- Đọc ảnh lưu trong `uploads` qua `/admin/products/images/{filename}`.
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
| GET | `/api/product` | Lấy danh sách Product |
| GET | `/api/product/{id}` | Tìm Product theo ID |
| POST | `/api/product` | Thêm Product |
| PUT | `/api/product/{id}` | Cập nhật Product |
| DELETE | `/api/product/{id}` | Xóa Product |
| GET | `/admin/products/images/{filename}` | Trả ảnh theo tên file trong `uploads` |

API tra cứu dùng query parameter `id`; API xóa dùng `categoryId`. API thêm và
cập nhật nhận `multipart/form-data`: `categoryName`, `categoryId` (khi cập nhật)
và `icon` tùy chọn. Product nhận JSON gồm `productName`, `quantity`,
`unitPrice`, `images` (chuỗi tùy chọn), `description`, `discount`, `status` và
`categoryId`; `createDate` được server tự gán khi tạo và giữ nguyên khi cập
nhật. Tạo thành công trả `201`; đọc/cập nhật/xóa thành công trả `200`; không
tìm thấy Product hoặc Category trả `404`; dữ liệu không hợp lệ trả `400`;
Category còn Product trả `409`.

Để hiển thị ảnh Product, lưu tên file trong `images` và dùng URL
`/admin/products/images/{filename}`. Endpoint này chỉ trả file ảnh đã có trong
`uploads`; Product API hiện không upload ảnh Product.

## 7. Hình ảnh minh họa kết quả

### Hình 1. Danh sách API trên Swagger UI

![Swagger UI hiển thị danh sách endpoint quản lý Category](./image-3.png)

*Hình 1: Swagger UI liệt kê các API GET, POST, PUT và DELETE của Category.*

### Hình 2. Nhập thông tin Category và chọn icon

![Form-data thêm Category với tên Máy tính và file laptop.jpg](./image-4.png)

*Hình 2: Form Swagger nhập tên “Máy tính” và chọn file `laptop.jpg` làm icon.*

### Hình 3. Kết quả thêm Category

![Phản hồi HTTP 201 khi thêm Category thành công](./image-5.png)

*Hình 3: API trả HTTP 201, mã Category mới và tên file icon được lưu.*

### Hình 4. Tra cứu ảnh Product theo tên file

![Swagger UI gọi GET /admin/products/images/{filename} với tên file ảnh](./image-6.png)

*Hình 4: Swagger hiển thị endpoint GET `/admin/products/images/{filename}` và
ô nhập tên file ảnh trong thư mục `uploads`. Ảnh chụp thể hiện bước chuẩn bị
request, chưa thể hiện response sau khi bấm Execute.*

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
  Category dùng **Body → form-data**; Product dùng **Body → raw → JSON** với
  `categoryId` trỏ tới Category đang có.
- Thử ID không tồn tại để kiểm tra `404`, dữ liệu Product sai/Category không
  tồn tại để kiểm tra `400`/`404`, và xóa Category còn Product để kiểm tra `409`.

## 10. Kết luận

Project cung cấp CRUD API cho Category và Product, lưu dữ liệu qua Spring Data
JPA vào SQL Server, upload icon Category vào thư mục `uploads` và cung cấp
Swagger UI để kiểm thử.
