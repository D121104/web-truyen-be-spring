# 📚 Web Truyện — Backend (Spring Boot)

> RESTful API backend for a Vietnamese online comic/novel reading platform. Migrated from NestJS to Spring Boot.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-brightgreen?style=flat-square&logo=springboot)
![MongoDB](https://img.shields.io/badge/MongoDB-6.0-green?style=flat-square&logo=mongodb)
![Redis](https://img.shields.io/badge/Redis-7.2-red?style=flat-square&logo=redis)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

---

## 📋 Table of Contents

- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Modules](#-modules)
- [Getting Started](#-getting-started)
- [Environment Variables](#-environment-variables)
- [API Overview](#-api-overview)
- [Docker Setup](#-docker-setup)
- [Notes](#-notes)

---

## 🛠 Tech Stack

| Layer         | Technology                                          |
|---------------|-----------------------------------------------------|
| Language      | Java 21                                             |
| Framework     | Spring Boot 3.4.5                                   |
| Database      | MongoDB 6.0 (Spring Data MongoDB)                   |
| Cache         | Redis 7.2 (Spring Data Redis)                       |
| Security      | Spring Security, JWT (`jjwt` 0.12.6), OAuth2 Client |
| File Storage  | Cloudinary                                          |
| Email         | Spring Mail (SMTP / Gmail)                          |
| Template      | Thymeleaf (email templates)                         |
| Payment       | PayOS                                               |
| Build Tool    | Maven                                               |
| Utilities     | Lombok                                              |

---

## 🏗 Architecture

```
src/main/java/com/webtruyen/bespring/
├── config/              # Spring configuration (Security, Redis, Cloudinary, CORS, ...)
├── controller/          # REST controllers (one sub-package per domain)
├── dto/                 # Request / Response DTOs
├── repository/          # Spring Data MongoDB repositories
├── service/             # Business logic (one sub-package per domain)
├── security/            # JWT filter, UserDetails, OAuth2 handler
├── shared/              # Shared utilities, enums, constants
└── common/              # Common response wrapper, exception handlers
```

---

## 📦 Modules

| Module              | Description                                                   |
|---------------------|---------------------------------------------------------------|
| `auth`              | Register, login, logout, token refresh, Google OAuth2         |
| `users`             | User profile management, role-based access                    |
| `books`             | Book (truyện) CRUD, search, pagination                        |
| `chapters`          | Chapter management, access control for premium content        |
| `categories`        | Book category / genre management                              |
| `comments`          | Nested comment tree using left/right nested-set model         |
| `translator-groups` | Translator group management                                   |
| `otps`              | OTP generation, email delivery, and verification              |
| `payment`           | PayOS payment link creation and webhook handling              |
| `buy-histories`     | User purchase history for premium chapters                    |
| `reading-history`   | Reading progress tracking (Redis-backed)                      |
| `upload`            | File upload to Cloudinary                                     |

---

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose (for MongoDB + Redis)

### 1. Clone the repository

```bash
git clone https://github.com/your-org/web-truyen-be-spring.git
cd web-truyen-be-spring
```

### 2. Configure environment variables

```bash
cp .env.example .env
# Edit .env and fill in your credentials
```

### 3. Start infrastructure services

```bash
docker-compose up -d
```

### 4. Run the application

```bash
mvn spring-boot:run
```

The API will be available at: **`http://localhost:8080/api`**

---

## ⚙️ Environment Variables

All configuration is externalized via environment variables. Copy `.env.example` to `.env` and update each value.

| Variable               | Description                            | Example / Default                                |
|------------------------|----------------------------------------|--------------------------------------------------|
| `PORT`                 | Server port                            | `8080`                                           |
| `MONGODB_URI`          | MongoDB connection string              | `mongodb://localhost:27017/web_truyen`           |
| `JWT_SECRET`           | Access token signing secret            | *(strong random string)*                         |
| `JWT_ACCESS_TOKEN_EXPIRED` | Access token TTL                   | `1d`                                             |
| `JWT_REFRESH_SECRET`   | Refresh token signing secret           | *(strong random string)*                         |
| `JWT_REFRESH_EXPIRES_IN` | Refresh token TTL                    | `30d`                                            |
| `FRONTEND_URL`         | Allowed CORS origin                    | `http://localhost:3000`                          |
| `MAIL_HOST`            | SMTP host                              | `smtp.gmail.com`                                 |
| `MAIL_PORT`            | SMTP port                              | `587`                                            |
| `MAIL_USER`            | SMTP username                          | `your@gmail.com`                                 |
| `MAIL_PASS`            | SMTP password / App password           | *(Gmail App Password)*                           |
| `CLOUD_NAME`           | Cloudinary cloud name                  | —                                                |
| `API_KEY`              | Cloudinary API key                     | —                                                |
| `API_SECRET`           | Cloudinary API secret                  | —                                                |
| `GOOGLE_CLIENT_ID`     | Google OAuth2 client ID                | —                                                |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 client secret            | —                                                |
| `GOOGLE_CALLBACK_URL`  | Google OAuth2 redirect URI             | `http://localhost:8080/api/auth/google/callback` |
| `REDIS_URL`            | Redis connection URL                   | `redis://localhost:6379`                         |
| `CLIENT_ID`            | PayOS client ID                        | —                                                |
| `API_KEY_PAYOS`        | PayOS API key                          | —                                                |
| `CHECKSUM_KEY`         | PayOS checksum key                     | —                                                |
| `PAYOS_URL`            | PayOS base URL                         | `https://api-merchant.payos.vn`                  |

---

## 🌐 API Overview

Base URL: `http://localhost:8080/api`

| Method | Endpoint                          | Description                      | Auth Required |
|--------|-----------------------------------|----------------------------------|:-------------:|
| GET    | `/health`                         | Health check                     | ❌             |
| POST   | `/auth/register`                  | Register new user                | ❌             |
| POST   | `/auth/login`                     | Login, returns JWT               | ❌             |
| POST   | `/auth/refresh`                   | Refresh access token             | ❌             |
| POST   | `/auth/logout`                    | Invalidate refresh token         | ✅             |
| GET    | `/auth/google`                    | Initiate Google OAuth2           | ❌             |
| GET    | `/auth/google/callback`           | Google OAuth2 callback           | ❌             |
| GET    | `/books`                          | List / search books              | ❌             |
| POST   | `/books`                          | Create book                      | ✅ (Admin)     |
| GET    | `/books/:id`                      | Get book detail                  | ❌             |
| GET    | `/chapters/:id`                   | Get chapter content              | ✅             |
| GET    | `/categories`                     | List categories                  | ❌             |
| POST   | `/comments`                       | Post a comment                   | ✅             |
| GET    | `/reading-history`                | Get reading history              | ✅             |
| POST   | `/payment`                        | Create payment link (PayOS)      | ✅             |
| POST   | `/payment/webhook`                | PayOS webhook receiver           | ❌             |
| POST   | `/upload`                         | Upload image to Cloudinary       | ✅             |
| POST   | `/otps/send`                      | Send OTP via email               | ❌             |
| POST   | `/otps/verify`                    | Verify OTP                       | ❌             |

> 🔐 Authentication uses **Bearer JWT** in the `Authorization` header. The refresh token is stored in an `httpOnly` cookie (`refresh_token`).

---

## 🐳 Docker Setup

The `docker-compose.yml` spins up the required infrastructure:

```yaml
services:
  mongodb:   # MongoDB 6.0  → port 27017
  redis:     # Redis 7.2    → port 6379
```

```bash
# Start
docker-compose up -d

# Stop
docker-compose down

# Reset volumes
docker-compose down -v
```

---

## 📝 Notes

- **Google OAuth2**: The callback endpoint is fully scaffolded. Ensure the redirect URI is registered in your Google Cloud Console OAuth credentials.
- **JWT Storage**: Access token is returned in the response body; refresh token is set as an `httpOnly` cookie (`refresh_token`) to mitigate XSS.
- **Nested Comments**: The comment tree uses a **nested-set model** (`left` / `right` fields), preserving the behavior from the original NestJS service.
- **Reading History**: Stored in Redis for fast read/write; keys are scoped per user.
- **PayOS Webhooks**: The `/payment/webhook` endpoint verifies requests using the `CHECKSUM_KEY` before processing.
- **DTO Compatibility**: DTO shapes and route paths are intentionally kept close to the original NestJS API to minimize frontend changes.
