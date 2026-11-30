# RentVideo API

Spring Boot REST API for video catalogue and rental management. MySQL stores users, videos, and rental history.

## Run locally

Create a MySQL database named `rentvideo_db`, then configure:

- `DB_URL` (defaults to `jdbc:mysql://localhost:3306/rentvideo_db`)
- `DB_USERNAME` and `DB_PASSWORD`
- `JWT_SECRET` (required; at least 32 UTF-8 bytes)
- `ADMIN_EMAIL` and `ADMIN_PASSWORD` (optional; configure both to bootstrap an administrator)

The application hashes passwords with BCrypt. The configured administrator is created only when the email is not already present. Do not use example credentials or a development JWT secret in production.

On Windows, start with `.\gradlew.bat bootRun`; run tests with `.\gradlew.bat test`.

## Authentication and authorization

Register with `POST /auth/register`, passing `email`, `password`, `firstName`, and `lastName`. `role` is optional and defaults to `CUSTOMER`. Public registration cannot grant `ADMIN`; an authenticated administrator may register an admin account. Log in using HTTP Basic credentials on `POST /auth/login` (`Authorization: Basic base64(email:password)`). Use the returned access token as `Authorization: Bearer <token>`.

Available video browsing is public. Video management requires `ADMIN`; rental and return operations require an authenticated `CUSTOMER` or `ADMIN`. Users can only return their own rentals.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/auth/register` | Register a customer, or an admin-created account |
| POST | `/auth/login` | Exchange Basic credentials for a JWT |
| GET | `/videos` | Browse available videos (supports `page`, `size`, and `sort`) |
| GET | `/videos/{videoId}` | Get an available video |
| POST | `/videos` | Create a video (ADMIN) |
| PUT | `/videos/{videoId}` | Update a video (ADMIN) |
| DELETE | `/videos/{videoId}` | Delete a video without rental history (ADMIN) |
| POST | `/videos/{videoId}/rent` | Rent an available video |
| POST | `/books/{videoId}/return` | Return a video rented by the caller |
| POST | `/videos/{videoId}/return` | Alias for the return endpoint |
| GET | `/rentals/me` | View the caller's rental history |

The rental table retains returned rentals (`returnedAt` is set on return). The user row is locked during rental changes to serialize concurrent requests for that user and enforce the two-active-rental limit; the video row is locked to prevent simultaneous rentals of the same copy.
