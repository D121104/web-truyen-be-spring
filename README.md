# Web Truyen Backend (Spring Boot)

This project is a migration of `E:\web_truyen\backend` (NestJS + MongoDB + Redis) to Spring Boot.

## Tech Stack

- Java 21
- Spring Boot 3.4
- Spring Web, Validation, Security
- Spring Data MongoDB
- Spring Data Redis
- Spring Mail
- JWT (`jjwt`)
- Cloudinary

## Run

1. Create environment variables from `.env.example`
2. Start dependencies (MongoDB + Redis)
3. Run:

```bash
mvn spring-boot:run
```

App base URL: `http://localhost:8080/api`

## Health

- `GET /health` -> `{ "status": "ok" }`

## Migrated Modules

- Auth
- Users
- Books
- Chapters
- Categories
- Comments
- Translator Groups
- OTPs
- Payment (PayOS integration)
- Reading History (Redis)
- Upload (Cloudinary)
- Buy Histories

## Notes

- Google OAuth callback endpoint is scaffolded; full OAuth flow still needs provider-side integration setup.
- DTO shape and route paths are kept close to NestJS source to reduce frontend impact.
- JWT refresh token is stored in `httpOnly` cookie `refresh_token`.
- The comments module preserves the nested-set tree behavior (`left/right`) from the original service.
# web-truyen-be-spring
