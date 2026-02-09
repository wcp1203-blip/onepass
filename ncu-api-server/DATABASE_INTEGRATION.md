# 🗄️ 數據庫集成指南 - MySQL + JPA

## 📋 概述

此項目已集成 MySQL 和 Spring Data JPA，用於替代內存存儲。所有學生數據現在會持久化到 MySQL 數據庫。

---

## 📦 已添加的依賴

### build.gradle
```gradle
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
implementation 'com.mysql:mysql-connector-j:8.2.0'
```

---

## 🔧 配置步驟

### 1. 安裝 MySQL

#### Windows (使用 MySQL Community Server)
```powershell
# 下載: https://dev.mysql.com/downloads/mysql/

# 或使用 Chocolatey
choco install mysql-server

# 驗證安裝
mysql --version
```

#### MacOS (使用 Homebrew)
```bash
brew install mysql-server
brew services start mysql
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt-get install mysql-server
sudo systemctl start mysql
```

### 2. 啟動 MySQL 服務

#### Windows
```powershell
# 啟動 MySQL 服務
net start MySQL80

# 或使用 MySQL Workbench 啟動
```

#### MacOS / Linux
```bash
# 已通過 brew services 或 systemctl 啟動
```

### 3. 連接 MySQL 並創建數據庫

```bash
# 連接到 MySQL (使用預設帳號)
mysql -u root -p

# 輸入密碼 (預設: 無密碼，直接按 Enter)
```

### 4. 運行初始化腳本

在 MySQL 命令行中執行：

```sql
-- 方式 1: 直接執行 SQL 文件
source /path/to/database.sql;

-- 方式 2: 分步執行
CREATE DATABASE IF NOT EXISTS ncu_onepass CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ncu_onepass;

-- 複製 database.sql 中的所有 SQL 語句並執行
```

或從命令行：

```bash
mysql -u root -p < database.sql
```

---

## 🔐 配置數據庫連接

編輯 `application.properties`:

```properties
# MySQL 連接配置
spring.datasource.url=jdbc:mysql://localhost:3306/ncu_onepass?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root  # 根據您的 MySQL 密碼修改
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate 配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true
```

### 參數說明

| 參數 | 說明 | 值 |
|------|------|-----|
| `spring.datasource.url` | 數據庫連接 URL | `jdbc:mysql://localhost:3306/ncu_onepass` |
| `spring.datasource.username` | MySQL 用戶名 | `root` |
| `spring.datasource.password` | MySQL 密碼 | 根據您的設置 |
| `spring.jpa.hibernate.ddl-auto` | 數據庫自動更新策略 | `update` (更新) 或 `create` (重建) |
| `spring.jpa.show-sql` | 是否顯示 SQL 語句 | `true` (開發) 或 `false` (生產) |

---

## 🚀 啟動應用

### 1. 確保 MySQL 服務已啟動

```bash
# 測試連接
mysql -u root -p -e "SELECT 1"
```

### 2. 啟動 API Server

```bash
cd ncu-api-server

# 方式 1: Gradle
./gradlew bootRun

# 方式 2: IDE (如 IntelliJ IDEA)
# 直接點擊運行按鈕
```

### 3. 檢查啟動日誌

應該看到類似的日誌：

```
2026-02-09 10:30:00.123  INFO ... HikariPool-1 - Starting...
2026-02-09 10:30:01.234  INFO ... SchemaUpdate - schema update complete
2026-02-09 10:30:02.345  INFO ... DataInitializer - 📊 開始初始化示例數據
2026-02-09 10:30:02.456  INFO ... DataInitializer - ✓ 已創建學生: Kevin Chen (1135220001)
...
2026-02-09 10:30:02.789  INFO ... DataInitializer - ✅ 數據初始化完成！已創建 5 個學生記錄
```

---

## 🧪 驗證數據庫集成

### 方式 1: 使用 MySQL 命令行

```bash
# 連接到數據庫
mysql -u root -p ncu_onepass

# 查詢數據
SELECT * FROM students;

# 統計學生數
SELECT COUNT(*) as total FROM students;
```

### 方式 2: 使用 API 測試

```bash
# 獲取所有學生
curl -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8090/student

# 獲取學生計數
curl -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8090/student/count
```

### 方式 3: 使用 MySQL Workbench

1. 打開 MySQL Workbench
2. 新建連接: `localhost:3306` (用戶: root)
3. 選擇 `ncu_onepass` 數據庫
4. 運行查詢

---

## 📊 數據庫架構

### Students 表

```sql
CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,           -- 主鍵
    student_number VARCHAR(20) NOT NULL UNIQUE,     -- 學號 (唯一)
    name VARCHAR(100) NOT NULL,                     -- 姓名
    department VARCHAR(50) NOT NULL,                -- 部門
    grade INT NOT NULL,                             -- 年級
    email VARCHAR(100),                             -- 郵箱
    phone VARCHAR(20),                              -- 電話
    enrolled_courses LONGTEXT,                      -- 選課列表
    created_at DATETIME NOT NULL,                   -- 創建時間
    updated_at DATETIME NOT NULL,                   -- 更新時間
    
    -- 索引
    KEY idx_student_number (student_number),
    KEY idx_department (department),
    KEY idx_grade (grade)
);
```

---

## 🔄 數據持久化策略

### Hibernate 自動更新 (ddl-auto)

| 值 | 說明 | 用途 |
|-----|-----|------|
| `none` | 不做任何操作 | 生產環境 |
| `validate` | 僅驗證架構 | 測試驗證 |
| `update` | 更新表 | 開發環境 (推薦) |
| `create` | 每次刪除並重建表 | 新建項目 |
| `create-drop` | 創建後關閉應用時刪除表 | 測試專用 |

**推薦配置**: `update` (開發), `validate` (生產)

---

## 📝 常見問題

### Q1: 無法連接到 MySQL

**解決方案**:
1. 檢查 MySQL 服務是否啟動
2. 驗證用戶名和密碼
3. 檢查防火牆設置
4. 確認數據庫 `ncu_onepass` 已創建

### Q2: 表結構未更新

**解決方案**:
1. 檢查 `spring.jpa.hibernate.ddl-auto` 配置
2. 刪除表並重新創建 (使用 `create` 策略)
3. 手動執行 SQL 腳本更新表結構

### Q3: 性能問題

**解決方案**:
1. 確認索引已創建
2. 關閉 `show-sql` (生產環境)
3. 使用連接池 (HikariCP)
4. 考慮分頁查詢大數據集

### Q4: 數據丟失

**解決方案**:
1. 定期備份數據庫
2. 檢查 `ddl-auto` 設置是否為 `create` 或 `drop`
3. 使用事務管理

---

## 🔍 監控和調試

### 啟用 SQL 日誌

在 `application.properties` 中:

```properties
# 顯示 SQL 語句
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# 顯示綁定參數
spring.jpa.properties.hibernate.use_sql_comments=true
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

### 查看連接池信息

```properties
# HikariCP 配置
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

---

## 🎯 下一步

1. **性能優化**: 添加緩存 (Redis)
2. **備份策略**: 定期備份數據庫
3. **監控**: 添加數據庫監控和告警
4. **遷移**: 制定數據遷移計劃
5. **安全**: 使用環境變量管理敏感信息

---

## 📚 參考資源

- [Spring Data JPA 文檔](https://spring.io/projects/spring-data-jpa)
- [MySQL 官方文檔](https://dev.mysql.com/doc/)
- [Hibernate 用戶指南](https://hibernate.org/orm/documentation/)
- [HikariCP 文檔](https://github.com/brettwooldridge/HikariCP)
