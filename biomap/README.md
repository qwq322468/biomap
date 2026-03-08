# 🗺️ BioMap — 生態觀察地圖 API

BioMap 是一個**生態觀察地圖後端 API**，讓使用者記錄、分享和搜尋野生動物目擊紀錄。  
使用者可以上傳照片、標記 GPS 座標、依物種/類別/時間篩選，並透過留言與按讚進行社群互動。

---

## 📋 目錄

- [技術棧](#技術棧)
- [系統架構](#系統架構)
- [API 端點總覽](#api-端點總覽)
- [資料庫 Schema](#資料庫-schema)
- [環境設定與本地開發](#環境設定與本地開發)
- [測試](#測試)
- [環境 Profile](#環境-profile)
- [CI/CD](#cicd)

---

## 技術棧

| 分類 | 技術 |
|------|------|
| 框架 | Spring Boot 3.3.2 |
| 語言 | Java 17 |
| 資料庫 | MySQL 8 + Flyway 版本管理 |
| 快取 | Redis |
| 認證 | JWT + Google OAuth2 |
| 檔案儲存 | AWS S3（圖片上傳） |
| 訊息佇列 | AWS SQS（非同步圖片處理） |
| API 文件 | SpringDoc OpenAPI (Swagger UI) |
| 建構工具 | Maven |
| 測試 | JUnit 5 + Mockito + H2（整合測試） |

---

## 系統架構

```
┌─────────────────────────────────────────────────────┐
│                     Client                          │
└───────────────────────┬─────────────────────────────┘
                        │ HTTP / REST
┌───────────────────────▼─────────────────────────────┐
│                  Controller 層                       │
│  AuthController · SightingController · AdminController│
│  CommentController · LikeController                  │
├─────────────────────────────────────────────────────┤
│                  Security 層                         │
│  JwtAuthenticationFilter · OAuth2 Handlers           │
├─────────────────────────────────────────────────────┤
│                  Service 層                          │
│  AuthService · SightingService · ImageUploadService  │
│  CommentService · LikeService · AdminService         │
├──────────────┬──────────────┬────────────────────────┤
│ Repository 層│   AWS SQS    │     Redis Cache         │
│  (JPA/MySQL) │  (非同步圖片) │   (目擊紀錄快取)        │
└──────┬───────┴──────┬───────┴───────┬────────────────┘
       │              │               │
   [MySQL]      [AWS S3/SQS]      [Redis]
```

**非同步圖片上傳流程：**

1. 使用者上傳圖片 → `ImageUploadService` 將檔案暫存至本地，發送訊息至 SQS
2. `SqsImageWorker` 從 SQS 接收訊息 → 驗證檔案 → 上傳至 S3 → 更新資料庫 `photoUrl`

---

## API 端點總覽

### 🔐 認證 (`/api/auth`)

| 方法 | 路徑 | 說明 | 權限 |
|------|------|------|------|
| POST | `/api/auth/signup` | 使用者註冊 | 公開 |
| POST | `/api/auth/signin` | 使用者登入（回傳 JWT） | 公開 |

Google OAuth2 登入入口：`/oauth2/authorize/google`

### 🐾 目擊紀錄 (`/api/sightings`)

| 方法 | 路徑 | 說明 | 權限 |
|------|------|------|------|
| GET | `/api/sightings` | 查詢所有紀錄（分頁 + 篩選） | 公開 |
| GET | `/api/sightings/{id}` | 查詢單筆紀錄 | 公開 |
| POST | `/api/sightings` | 新增紀錄 | USER / ADMIN / MANAGER |
| PUT | `/api/sightings/{id}` | 更新紀錄 | 本人 / ADMIN / MANAGER |
| DELETE | `/api/sightings/{id}` | 刪除紀錄 | 本人 / ADMIN / MANAGER |
| POST | `/api/sightings/{id}/image` | 上傳圖片 | 本人 |

**篩選參數：** `species`、`category`（MAMMAL / BIRD / REPTILE / AMPHIBIAN / FISH / INSECT / OTHER）、`from`、`to`

### 💬 留言 (`/api/sightings/{sightingId}/comments`)

| 方法 | 路徑 | 說明 | 權限 |
|------|------|------|------|
| GET | `/api/sightings/{id}/comments` | 取得留言列表（分頁） | 公開 |
| POST | `/api/sightings/{id}/comments` | 新增留言 | 已登入 |
| DELETE | `/api/sightings/{id}/comments/{commentId}` | 刪除留言 | 本人 |

### ❤️ 按讚 (`/api/sightings/{sightingId}/like`)

| 方法 | 路徑 | 說明 | 權限 |
|------|------|------|------|
| POST | `/api/sightings/{id}/like` | 切換按讚狀態 | 已登入 |

### 🛡️ 管理後台 (`/api/admin`)

| 方法 | 路徑 | 說明 | 權限 |
|------|------|------|------|
| GET | `/api/admin/users` | 取得使用者列表（分頁） | ADMIN / MANAGER |
| PUT | `/api/admin/users/{id}` | 更新使用者角色/狀態 | ADMIN |
| DELETE | `/api/admin/sightings/{id}` | 刪除任何目擊紀錄 | ADMIN / MANAGER |

### 📖 API 文件

啟動應用程式後，造訪 Swagger UI：  
`http://localhost:8081/swagger-ui.html`

---

## 資料庫 Schema

使用 **Flyway** 進行版本管理（`src/main/resources/db/migration/`），共 6 個 migration：

```
users ──────────┐
  │ (role_id)   │ (user_id)
  ▼             ▼
roles        sightings ────────┐
                │              │
                ├── comments   │
                │   (sighting_id, user_id)
                │              │
                └── sighting_likes
                    (sighting_id, user_id)

animal_categories （參考資料表）
```

| 資料表 | 說明 |
|--------|------|
| `users` | 使用者帳號（username、email、password、角色、啟用狀態） |
| `roles` | 角色定義（ROLE_USER、ROLE_ADMIN、ROLE_MANAGER） |
| `sightings` | 目擊紀錄（物種、分類、GPS 座標、觀察時間、照片 URL） |
| `comments` | 留言（關聯到 sighting 與 user） |
| `sighting_likes` | 按讚（複合主鍵：user_id + sighting_id） |
| `animal_categories` | 動物分類參考資料 |

---

## 環境設定與本地開發

### 前置需求

- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7+

### 1. 設定環境變數

在 `biomap/` 根目錄建立 `.env` 檔案（已在 `.gitignore` 中忽略）：

```env
# Server
SERVER_PORT=8081

# MySQL
DB_HOST=localhost
DB_PORT=3306
DB_NAME=bio
DB_USERNAME=root
DB_PASSWORD=your_password

# JWT
JWT_SECRET=your_jwt_secret_base64
JWT_EXPIRATION=3600000

# AWS（本地開發可用假值）
AWS_REGION=ap-northeast-1
AWS_ACCESS_KEY=test
AWS_SECRET_KEY=test
AWS_S3_BUCKET=test
AWS_SQS_QUEUE_URL=https://sqs.ap-northeast-1.amazonaws.com/123456789012/my-queue

# Google OAuth2
GOOGLE_CLIENT_ID=your_client_id
GOOGLE_CLIENT_SECRET=your_client_secret
GOOGLE_REDIRECT_URI=http://localhost:8081/login/oauth2/code/google

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
```

### 2. 建立資料庫

```sql
CREATE DATABASE bio CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 啟動應用程式

```bash
cd biomap
./mvnw spring-boot:run
```

應用程式將啟動於 `http://localhost:8081`。  
Flyway 會在首次啟動時自動建立所有資料表。

---

## 測試

本專案包含**單元測試**與**整合測試**：

- **`AuthServiceTest`**：AuthService 的單元測試（使用 Mockito）
- **`AuthControllerIntegrationTest`**：AuthController 的整合測試（使用 H2 + MockMvc）

```bash
# 執行所有測試
./mvnw test

# 執行含整合測試的完整驗證
./mvnw verify
```

---

## 環境 Profile

| Profile | 用途 | 資料庫 | 說明 |
|---------|------|--------|------|
| `default` | 預設 | 由 `.env` 設定 | 從環境變數讀取所有設定 |
| `local` | 本地開發 | `localhost:3306/bio` | 使用假的 AWS 憑證 |
| `dev` | 開發環境 | `localhost:3306/biomap_dev` | 啟用 Flyway debug log |
| `prod` | 正式環境 | 由環境變數設定 | 使用真實 AWS S3/SQS 憑證 |

```bash
# 使用指定 profile 啟動
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

---

## CI/CD

本專案使用 **GitHub Actions** 進行持續整合，設定檔位於 `.github/workflows/ci.yml`。

### Pipeline 流程

```
push / PR → [Test Job] → [Build Job]
               │              │
         JDK 17 + MySQL   mvn package
         mvn verify        產生 JAR
```

- **觸發條件**：push 到 `main` / `develop`，或任何 Pull Request
- **Test Job**：啟動 MySQL Service Container → 執行 `mvn verify`
- **Build Job**：Test 通過後 → 執行 `mvn package -DskipTests` 產生部署用 JAR

---

## 📄 License

本專案授權條款待定。
