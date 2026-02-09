# 🎓 中央選課系統 (OnePass Course Selection System)

完整的 OAuth2 認證 + RESTful API 課程選課系統

## 📋 系統架構

```
┌─────────────────────────────────────────────────────────────┐
│                      中央選課小幫手 (客戶端)                    │
└─────────────────────────────────────────────────────────────┘
                              ↓↑ OAuth2 / Token
┌─────────────────────────────────────────────────────────────┐
│              認證伺服器 (ncu-onepass-auth:9000)               │
│  • OAuth2 授權伺服器 + OpenID Connect                         │
│  • 用戶登入/登出                                               │
│  • Token 簽名 (RSA-2048)                                      │
└─────────────────────────────────────────────────────────────┘
                              ↓↑ JWT Token
┌─────────────────────────────────────────────────────────────┐
│              資源伺服器 (ncu-api-server:8090)                 │
│  • RESTful API (17 個 CRUD 端點)                             │
│  • 學生選課管理                                                 │
│  • 課程列表查詢                                                 │
└─────────────────────────────────────────────────────────────┘
                              ↓↑
┌─────────────────────────────────────────────────────────────┐
│           資料庫 (MySQL 8.0 Docker, Port 33066)              │
│  • 學生資訊 (student_number, name, department, grade...)    │
│  • 選課紀錄                                                     │
└─────────────────────────────────────────────────────────────┘
```

## 🎯 核心功能

### 1️⃣ 認證系統 (ncu-onepass-auth)
- ✅ OAuth2 授權伺服器 + OpenID Connect
- ✅ RSA-2048 JWT Token 簽名
- ✅ 用戶登入/登出頁面 (Thymeleaf)
- ✅ OAuth2 同意授權頁面
- ✅ InMemory 用戶資料庫
  - 測試帳號: `kevin` / `123456` (學生角色)

### 2️⃣ 課程管理 API (ncu-api-server)
**CRUD 操作:**
- `POST /api/v1/student` - 新增學生
- `GET /api/v1/student` - 列表所有學生 (分頁)
- `GET /api/v1/student/{id}` - 查詢單個學生
- `PUT /api/v1/student/{id}` - 更新學生資訊
- `DELETE /api/v1/student/{id}` - 刪除學生

**查詢功能:**
- `GET /api/v1/student/number/{studentNumber}` - 按學號查詢
- `GET /api/v1/student/department/{department}` - 按系所查詢
- `GET /api/v1/student/grade/{grade}` - 按年級查詢
- `GET /api/v1/student/count` - 統計學生數

**選課操作:**
- `POST /api/v1/student/{id}/enroll/{courseCode}` - 選課
- `POST /api/v1/student/{id}/drop/{courseCode}` - 退課

### 3️⃣ 資料庫設計
```sql
CREATE TABLE students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_number VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    grade INT,
    email VARCHAR(100),
    phone VARCHAR(20),
    enrolled_courses LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_number (student_number),
    INDEX idx_department (department),
    INDEX idx_grade (grade)
);
```

**樣本數據 (5 筆):**
- Kevin Chen (MIS, 2年級) - 選課: CS101, CS201, CS301
- Alice Wang (CS, 3年級) - 選課: CS401, CS501
- Bob Lee (EE, 1年級) - 選課: EE101, EE102
- Carol Liu (MIS, 4年級) - 選課: MIS401, MIS402, MIS403
- David Ho (CS, 2年級) - 選課: CS101, CS201

## 🚀 快速開始

### 前置要求
- Java 17+
- Maven 3.8+
- Gradle 8.0+
- Docker & Docker Compose
- Git

### 1️⃣ 啟動 MySQL 資料庫
```bash
cd "c:\Users\User\Desktop\onepass system"
docker-compose up -d
# MySQL: localhost:33066
# PhpMyAdmin: http://localhost:8080
```

### 2️⃣ 啟動認證伺服器 (Port 9000)
```bash
cd ncu-onepass-auth
./mvnw spring-boot:run
# 或在 IntelliJ 中以 Debug 模式執行 NcuOnepassAuthApplication
```

登入測試:
- URL: http://localhost:9000/login
- 帳號: `kevin`
- 密碼: `123456`

### 3️⃣ 啟動 API 伺服器 (Port 8090)
```bash
cd ncu-api-server
./gradlew bootRun
# 或在 IntelliJ 中以 Debug 模式執行 NcuApiServerApplication
```

### 4️⃣ 測試 OAuth2 流程

**步驟 1: 獲取授權碼**
```
GET http://localhost:9000/oauth2/authorize?
    client_id=course-helper&
    response_type=code&
    scope=openid%20schedule.read&
    redirect_uri=https://oauth.pstmn.io/v1/callback
```

**步驟 2: 交換 Token**
```bash
curl -X POST http://localhost:9000/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=authorization_code&code={授權碼}&client_id=course-helper&client_secret=secret&redirect_uri=https://oauth.pstmn.io/v1/callback"
```

**步驟 3: 調用 API**
```bash
curl -X GET http://localhost:8090/api/v1/student \
  -H "Authorization: Bearer {access_token}"
```

## 📁 專案結構

```
onepass-system/
├── ncu-onepass-auth/                          # 認證伺服器 (Maven + Spring Boot 3.2.1)
│   ├── src/main/java/com/ncu/ncuonepassauth/
│   │   ├── NcuOnepassAuthApplication.java     # 啟動類
│   │   ├── config/
│   │   │   └── SecurityConfig.java            # OAuth2 + 安全配置
│   │   └── controller/
│   │       ├── LoginController.java           # 登入頁面
│   │       └── OAuth2ConsentController.java   # 授權同意頁面
│   ├── src/main/resources/
│   │   ├── application.properties             # 應用配置
│   │   └── templates/
│   │       ├── login.html                     # 登入表單
│   │       ├── oauth2-consent.html            # 授權同意頁
│   │       └── index.html                     # 首頁
│   └── pom.xml                                # Maven 依賴
│
├── ncu-api-server/                             # API 伺服器 (Gradle + Spring Boot 4.0.1)
│   ├── src/main/java/com/ncu/ncuapiserver/
│   │   ├── NcuApiServerApplication.java       # 啟動類
│   │   ├── entity/
│   │   │   └── Student.java                   # JPA Entity
│   │   ├── dto/
│   │   │   ├── StudentDTO.java                # 資料轉移物件
│   │   │   └── ApiResponse.java               # 統一 API 響應
│   │   ├── repository/
│   │   │   └── StudentRepository.java         # JPA Repository
│   │   ├── service/
│   │   │   └── StudentService.java            # 業務邏輯層
│   │   ├── controller/
│   │   │   └── StudentController.java         # REST 控制器 (17 個端點)
│   │   └── component/
│   │       └── DataInitializer.java           # 啟動時初始化樣本數據
│   ├── src/main/resources/
│   │   ├── application.properties             # 應用配置
│   │   └── database.sql                       # 資料庫初始化腳本
│   └── build.gradle                           # Gradle 依賴
│
├── docker-compose.yml                         # Docker 容器編排
│   ├── MySQL 8.0 (port 33066)
│   └── PhpMyAdmin (port 8080)
│
├── .gitignore
├── README.md
└── API_DOCUMENTATION.md                       # API 完整文檔
```

## 🔧 技術棧

### 認證伺服器
- **Framework**: Spring Boot 3.2.1
- **Security**: Spring Security 6.x + OAuth2 Authorization Server
- **Templates**: Thymeleaf
- **Build Tool**: Maven 3.8+
- **Java**: OpenJDK 17

### API 伺服器
- **Framework**: Spring Boot 4.0.1
- **Security**: Spring Security 6.x (Resource Server)
- **ORM**: Spring Data JPA + Hibernate 6.4.0
- **Database**: MySQL 8.0 + MySQL Connector/J 8.2.0
- **Build Tool**: Gradle 8.0+
- **Java**: OpenJDK 17
- **Utilities**: Lombok, Jackson

### 基礎設施
- **Container**: Docker & Docker Compose
- **Database**: MySQL 8.0
- **Version Control**: Git + GitHub

## 📊 API 響應格式

所有 API 返回統一的 JSON 格式:

```json
{
  "success": true,
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "student_number": "1135220001",
    "name": "Kevin Chen",
    "department": "MIS",
    "grade": 2,
    "email": "kevin@ncu.edu.tw",
    "phone": "0912345678",
    "enrolled_courses": "CS101,CS201,CS301",
    "created_at": "2026-02-09 22:04:19",
    "updated_at": "2026-02-09 22:04:19"
  }
}
```

## 🔐 安全特性

1. **OAuth2 標準認證流程**
   - Authorization Code Grant
   - JWT Token 簽名 (RSA-2048)
   - Token 過期管理

2. **API 權限控制**
   ```java
   @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
   ```

3. **CORS 支持** (可配置)

4. **密碼加密** (Spring Security 預設)

## 🧪 測試

### 使用 Postman 測試

1. **導入 OAuth2 流程**
   - 配置 Client ID: `course-helper`
   - 配置 Client Secret: `secret`
   - 授權 URL: `http://localhost:9000/oauth2/authorize`
   - Token URL: `http://localhost:9000/oauth2/token`

2. **測試 API 端點**
   - 所有 API 請求需附帶 Bearer Token
   - 使用 `Authorization: Bearer {token}` 標頭

### 單元測試

API Server 包含:
```
src/test/java/com/ncu/ncuapiserver/
└── NcuApiServerApplicationTests.java
```

## 📚 文檔

- [API 完整文檔](./API_DOCUMENTATION.md) - 17 個端點詳細說明
- [資料庫集成指南](./ncu-api-server/DATABASE_INTEGRATION.md) - JPA 配置細節
- [OAuth2 配置說明](./ncu-onepass-auth/OAUTH2_CONFIG.md) - 認證伺服器詳解

## 🐛 常見問題

### Q: Hibernate MySQL8Dialect 找不到?
**A:** 已在 `build.gradle` 中添加明確的 Hibernate 6.4.0 依賴

### Q: OAuth2ConsentService Bean 缺失?
**A:** 已在 `SecurityConfig.java` 中添加 InMemory 實現

### Q: Docker MySQL 連接拒絕?
**A:** 確認 MySQL 容器已啟動: `docker-compose ps`

### Q: 如何更改資料庫連接?
**A:** 編輯 `ncu-api-server/src/main/resources/application.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:33066/ncu_onepass
spring.datasource.username=root
spring.datasource.password=root
```

## 🚀 部署

### Docker 容器化 (計畫中)

```dockerfile
# 認證伺服器
FROM openjdk:17-slim
COPY ncu-onepass-auth/target/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
EXPOSE 9000

# API 伺服器
FROM openjdk:17-slim
COPY ncu-api-server/build/libs/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
EXPOSE 8090
```

### Kubernetes 部署 (計畫中)

## 📝 提交歷史

初始提交: 完整的 OAuth2 + RESTful API 課程選課系統

## 🤝 貢獻

歡迎提交 Issues 和 Pull Requests!

## 📄 許可證

MIT License

## 👤 作者

NCU 學生 - 課程選課系統專案

---

**最後更新**: 2026-02-09  
**狀態**: ✅ 系統可正常運行 (需 IntelliJ 啟動)
