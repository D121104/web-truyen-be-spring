# Comprehensive Migration Analysis

## Source Project Overview

- Source: `E:\web_truyen\backend`
- Framework: NestJS 11
- Data: MongoDB + Redis
- Auth: JWT (access + refresh cookie), Local strategy, Google strategy
- Integrations: Mail (SMTP), Cloudinary, PayOS
- Modules:
  - auth
  - users
  - books
  - chapters
  - categories
  - comments
  - translator.groups
  - otps
  - payment
  - reading-history
  - upload
  - buy.histories

## Endpoint Coverage (Migrated)

- `/auth/*`
  - `POST /auth/login`
  - `GET /auth/profile`
  - `POST /auth/register`
  - `GET /auth/google`
  - `GET /auth/google/callback`
  - `GET /auth/refresh`
  - `POST /auth/logout`
  - `POST /auth/active-email`
  - `POST /auth/forgot-password`
- `/users/*`
  - CRUD + change password + follow/unfollow + forgot password view
- `/books/*`
  - CRUD + `many` + `top` + like/unlike + group binding
- `/chapters/*`
  - CRUD + buy chapter
- `/categories/*`
  - CRUD
- `/comments/*`
  - create/list/by-book/by-parent/delete with nested-set tree logic
- `/translator.groups/*`
  - CRUD + by-user + by-id
- `/otps`
  - create OTP and send email
- `/payment/*`
  - create payment + check payment callback + stubs
- `/reading-history/*`
  - save/get/delete via Redis list
- `/image/upload`
  - multi-file upload to Cloudinary
- `/buy.histories/*`
  - CRUD

## Data Model Mapping

NestJS Mongoose schemas were mapped to Spring Data MongoDB `@Document`:

- `User`
- `Book`
- `Chapter` + `ChapterViewHistory`
- `Category`
- `Comment`
- `TranslatorGroup`
- `OtpToken`
- `BuyHistory`

## Preserved Business Logic

- JWT access + refresh token generation
- Refresh token cookie flow (`refresh_token`)
- Password hashing with BCrypt
- Chapter purchase coin deduction and ownership check
- Book likes and user likeBooks synchronization
- Book top ranking by period (`day/week/month/all`)
- Comment nested-set tree insertion/removal (`left/right`)
- OTP generation with expiration and mail sending
- Reading history Redis dedup by `bookId`
- PayOS signature generation (HMAC SHA256) and callback coin top-up

## Migration Risks / Gaps

- Google OAuth endpoint is scaffolded; full OAuth2 login callback processing still needs provider registration and Spring OAuth2 flow completion.
- Dynamic filtering is implemented, but not all `api-query-params` syntax variants are fully replicated.
- Some placeholder payment list/detail/update/remove endpoints remain stubs (same as source's incomplete behavior).
- Mail templates from NestJS Handlebars were simplified to plain message/template usage in Spring.

## Build Validation

- Maven compile executed in target project.
- Result: `BUILD SUCCESS`.

## Suggested Next Steps

1. Wire full Google OAuth2 login (`spring-security-oauth2-client` + success handler issuing JWT).
2. Add integration tests for comments nested-set, payment callback, and chapter purchase race conditions.
3. Add migration data scripts if existing Mongo collections require normalization.
4. Add Swagger/OpenAPI docs for new Spring Boot backend.
