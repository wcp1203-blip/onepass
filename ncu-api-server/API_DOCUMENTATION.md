# 📚 OnePass API Server - 完整 CRUD 操作文档

## 📋 API 端點列表

所有端點都需要有效的 OAuth2 Token 和 `schedule.read` 권한。

### 基礎 URL
```
http://localhost:8090
```

---

## 🔍 讀取操作 (READ)

### 1. 獲取課程表 (原始端點)
```
GET /student/schedule
```
**權限**: `schedule.read`
**描述**: 獲取登入用戶的課程表

**響應**:
```json
{
  "success": true,
  "code": 200,
  "message": "課程表獲取成功",
  "data": {
    "student_id": "1135220XX",
    "name": "Kevin",
    "department": "MIS",
    "schedule": "Mon: Java, Tue: Cryptography, Wed: Algorithms"
  }
}
```

---

### 2. 獲取所有學生
```
GET /student
```
**權限**: `schedule.read`
**描述**: 獲取系統中所有學生的列表

**響應**:
```json
{
  "success": true,
  "code": 200,
  "message": "學生列表獲取成功",
  "data": [
    {
      "id": 1,
      "student_number": "1135220001",
      "name": "Kevin Chen",
      "department": "MIS",
      "grade": 2,
      "email": "kevin@ncu.edu.tw",
      "phone": "0912345678",
      "enrolled_courses": "CS101,CS201,CS301",
      "created_at": 1707432000,
      "updated_at": 1707432000
    },
    ...
  ]
}
```

---

### 3. 根據 ID 獲取學生詳情
```
GET /student/{id}
```
**參數**: 
- `id` (路徑參數, 必需): 學生 ID

**權限**: `schedule.read`
**描述**: 根據學生 ID 獲取特定學生的詳細信息

**範例**:
```
GET /student/1
```

**響應**:
```json
{
  "success": true,
  "code": 200,
  "message": "學生詳情獲取成功",
  "data": {
    "id": 1,
    "student_number": "1135220001",
    "name": "Kevin Chen",
    "department": "MIS",
    "grade": 2,
    "email": "kevin@ncu.edu.tw",
    "phone": "0912345678",
    "enrolled_courses": "CS101,CS201,CS301",
    "created_at": 1707432000,
    "updated_at": 1707432000
  }
}
```

---

### 4. 根據學號獲取學生
```
GET /student/number/{studentNumber}
```
**參數**: 
- `studentNumber` (路徑參數, 必需): 學號

**權限**: `schedule.read`

**範例**:
```
GET /student/number/1135220001
```

---

### 5. 根據部門獲取學生
```
GET /student/department/{department}
```
**參數**: 
- `department` (路徑參數, 必需): 部門名稱 (例: MIS, CS, EE)

**權限**: `schedule.read`

**範例**:
```
GET /student/department/MIS
```

---

### 6. 根據年級獲取學生
```
GET /student/grade/{grade}
```
**參數**: 
- `grade` (路徑參數, 必需): 年級 (1-4)

**權限**: `schedule.read`

**範例**:
```
GET /student/grade/2
```

---

### 7. 獲取學生總數
```
GET /student/count
```
**權限**: `schedule.read`

**響應**:
```json
{
  "success": true,
  "code": 200,
  "message": "學生計數成功",
  "data": {
    "total": 5
  }
}
```

---

## ✅ 創建操作 (CREATE)

### 創建新學生
```
POST /student
Content-Type: application/json
```
**權限**: `schedule.read`
**描述**: 創建一個新的學生記錄

**請求體**:
```json
{
  "student_number": "1135220006",
  "name": "Emma Brown",
  "department": "MIS",
  "grade": 1,
  "email": "emma@ncu.edu.tw",
  "phone": "0956123456",
  "enrolled_courses": ""
}
```

**響應** (201 Created):
```json
{
  "success": true,
  "code": 200,
  "message": "學生創建成功",
  "data": {
    "id": 6,
    "student_number": "1135220006",
    "name": "Emma Brown",
    "department": "MIS",
    "grade": 1,
    "email": "emma@ncu.edu.tw",
    "phone": "0956123456",
    "enrolled_courses": "",
    "created_at": 1707432100,
    "updated_at": 1707432100
  }
}
```

---

## ✏️ 更新操作 (UPDATE)

### 更新學生資訊
```
PUT /student/{id}
Content-Type: application/json
```
**參數**: 
- `id` (路徑參數, 必需): 學生 ID

**權限**: `schedule.read`
**描述**: 更新現有學生的信息

**請求體**:
```json
{
  "student_number": "1135220001",
  "name": "Kevin Chen (Updated)",
  "department": "MIS",
  "grade": 3,
  "email": "kevin.new@ncu.edu.tw",
  "phone": "0912999999",
  "enrolled_courses": "CS101,CS201,CS301,CS401"
}
```

**響應**:
```json
{
  "success": true,
  "code": 200,
  "message": "學生資訊更新成功",
  "data": {
    "id": 1,
    "student_number": "1135220001",
    "name": "Kevin Chen (Updated)",
    "department": "MIS",
    "grade": 3,
    "email": "kevin.new@ncu.edu.tw",
    "phone": "0912999999",
    "enrolled_courses": "CS101,CS201,CS301,CS401",
    "created_at": 1707432000,
    "updated_at": 1707432100
  }
}
```

---

## ❌ 刪除操作 (DELETE)

### 刪除學生
```
DELETE /student/{id}
```
**參數**: 
- `id` (路徑參數, 必需): 學生 ID

**權限**: `schedule.read`
**描述**: 刪除一個學生記錄

**範例**:
```
DELETE /student/6
```

**響應**:
```json
{
  "success": true,
  "code": 200,
  "message": "學生刪除成功",
  "data": null
}
```

---

## 📝 選課相關操作

### 為學生選課
```
POST /student/{id}/enroll/{courseCode}
```
**參數**: 
- `id` (路徑參數, 必需): 學生 ID
- `courseCode` (路徑參數, 必需): 課程代碼

**權限**: `schedule.read`

**範例**:
```
POST /student/1/enroll/CS401
```

**響應**:
```json
{
  "success": true,
  "code": 200,
  "message": "選課成功",
  "data": {
    "id": 1,
    "enrolled_courses": "CS101,CS201,CS301,CS401",
    ...
  }
}
```

---

### 為學生退課
```
POST /student/{id}/drop/{courseCode}
```
**參數**: 
- `id` (路徑參數, 必需): 學生 ID
- `courseCode` (路徑參數, 必需): 課程代碼

**權限**: `schedule.read`

**範例**:
```
POST /student/1/drop/CS301
```

---

## 🔐  錯誤響應

### 400 Bad Request
```json
{
  "success": false,
  "code": 400,
  "message": "學號已存在: 1135220001",
  "data": null
}
```

### 404 Not Found
```json
{
  "success": false,
  "code": 404,
  "message": "學生不存在: 999",
  "data": null
}
```

### 401 Unauthorized (缺少 Token)
```json
{
  "error": "invalid_token",
  "error_description": "An error occurred while attempting to decode the Jwt: Malformed token"
}
```

---

## 🧪 Postman 測試

### 1. 獲取 Token

首先，在 Auth Server 登入並獲取 Token:

```
POST http://localhost:9000/oauth2/token
Authorization: Basic Y291cnNlLWhlbHBlcjpzZWNyZXQ=
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code
&code=YOUR_CODE_HERE
&redirect_uri=https://oauth.pstmn.io/v1/callback
```

或者使用授權碼流程：
1. 訪問: `http://localhost:9000/oauth2/authorize?client_id=course-helper&response_type=code&scope=schedule.read&redirect_uri=https://oauth.pstmn.io/v1/callback`
2. 登入 (kevin/123456)
3. 授權應用
4. 從重定向 URL 複製 `code`
5. 使用上述請求獲取 Token

### 2. 設定 Authorization Header

在 Postman 中，選擇 Authorization 標籤：
- Type: `Bearer Token`
- Token: `複製上面獲得的 access_token`

### 3. 測試 API

現在可以正常訪問所有端點了。

---

## 📊 示例數據

系統啟動時自動初始化以下 5 個示例學生：

| 學號 | 姓名 | 部門 | 年級 |
|------|------|------|------|
| 1135220001 | Kevin Chen | MIS | 2 |
| 1135220002 | Alice Wang | CS | 3 |
| 1135220003 | Bob Lee | EE | 1 |
| 1135220004 | Carol Liu | MIS | 4 |
| 1135220005 | David Ho | CS | 2 |

---

## 🚀 快速開始

1. **啟動 Auth Server**:
   ```
   cd ncu-onepass-auth
   mvn spring-boot:run
   ```

2. **啟動 API Server**:
   ```
   cd ncu-api-server
   ./gradlew bootRun
   ```

3. **登入並獲取 Token**:
   訪問 `http://localhost:9000/login`
   使用帳號: `kevin` / 密碼: `123456`

4. **測試 API**:
   使用 Postman 或 curl 測試上述端點

---

## 📝 筆記

- 所有時間戳記都以 Unix 時間格式 (秒) 表示
- 學生資訊存儲在內存中，重啟應用會丟失數據 (未來可整合資料庫)
- 學號在系統中必須唯一
- 選課列表以逗號分隔的課程代碼表示
