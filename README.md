# Finance Dashboard

Full-stack finance dashboard assignment with a Spring Boot backend and React frontend. It provides JWT authentication, role-based access control, financial record management, dashboard summary APIs, validation, persistence, and a role-aware browser UI.

This project started from your login/register work and was refactored into a finance-focused backend so the final submission matches the assignment instead of the earlier order-processing domain.

## Stack

<p align="left">
  <img src="https://img.shields.io/badge/Java21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/SpringBoot3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white"/>
  <img src="https://img.shields.io/badge/SpringSecurity-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white"/>
  <img src="https://img.shields.io/badge/JWT-black?style=for-the-badge&logo=JSON%20web%20tokens"/>
  <img src="https://img.shields.io/badge/SpringDataJPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white"/>
</p>

<p align="left">
  <img src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white"/>
  <img src="https://img.shields.io/badge/H2-09476B?style=for-the-badge&logo=h2database&logoColor=white"/>
</p>

<p align="left">
  <img src="https://img.shields.io/badge/OpenAPI-6BA539?style=for-the-badge&logo=openapiinitiative&logoColor=white"/>
  <img src="https://img.shields.io/badge/Swagger_UI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black"/>
  <img src="https://img.shields.io/badge/JUnit5-25A162?style=for-the-badge&logo=junit5&logoColor=white"/>
  <img src="https://img.shields.io/badge/MockMvc-FF6F00?style=for-the-badge"/>
</p>

<p align="left">
  <img src="https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB"/>
  <img src="https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white"/>
  <img src="https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white"/>
</p>

## Role Model

- `VIEWER`
  - Can access dashboard summary APIs
  - Can access own profile
- `ANALYST`
  - Can access dashboard summary APIs
  - Can read financial records
  - Can access own profile
- `ADMIN`
  - Full access to users, records, and dashboard APIs

User status is also enforced:

- `ACTIVE`
- `INACTIVE`

Inactive users cannot authenticate successfully.

## Main Features

- Public registration and login with JWT response
- Admin-managed user lifecycle
  - create users
  - list users
  - change role
  - change active/inactive status
- Financial record CRUD
  - amount
  - type (`INCOME`, `EXPENSE`)
  - category
  - record date
  - description
- Record filtering
  - by type
  - by category
  - by start date / end date
- Dashboard summary API
  - total income
  - total expenses
  - net balance
  - total record count
  - category-wise totals
  - monthly trends
  - recent activity
- Centralized validation and error responses
- Seeded default admin account for local testing

## API Overview

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Users

- `GET /api/users/me`
- `POST /api/users` `ADMIN`
- `GET /api/users` `ADMIN`
- `PATCH /api/users/{userId}/role` `ADMIN`
- `PATCH /api/users/{userId}/status` `ADMIN`

### Financial Records

- `POST /api/records` `ADMIN`
- `GET /api/records` `ANALYST, ADMIN`
- `GET /api/records/{id}` `ANALYST, ADMIN`
- `PUT /api/records/{id}` `ADMIN`
- `DELETE /api/records/{id}` `ADMIN`

Query params supported on `GET /api/records`:

- `type`
- `category`
- `startDate`
- `endDate`

### Dashboard

- `GET /api/dashboard/summary` `VIEWER, ANALYST, ADMIN`

Optional query params:

- `startDate`
- `endDate`

## Sample Requests

### Register

```http
POST /api/auth/register
Content-Type: application/json

{
  "fullName": "Asha Verma",
  "email": "asha@example.com",
  "password": "Password123"
}
```

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "admin@finance.local",
  "password": "Admin@12345"
}
```

### Create Financial Record

```http
POST /api/records
Authorization: Bearer <token>
Content-Type: application/json

{
  "amount": 1200.00,
  "type": "INCOME",
  "category": "Salary",
  "recordDate": "2026-04-01",
  "description": "April payroll"
}
```

## Error Shape

All handled errors return a consistent structure:

```json
{
  "timestamp": "2026-04-03T09:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/auth/register",
  "details": [
    "email: Email must be valid"
  ]
}
```

## Local Run

### 1. Start the backend

Start PostgreSQL first:

```bash
docker compose up -d postgres
```

Then run the backend:

```bash
./mvnw spring-boot:run
```

### 2. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open the frontend at `http://localhost:5173`.

The Vite dev server proxies `/api` requests to `http://localhost:8080`.

### 3. Open API docs

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`


### 4. Default admin

- Email: `admin@finance.local`
- Password: `Admin@12345`

## Environment Variables

- `SERVER_PORT`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_DATASOURCE_DRIVER`
- `APP_JWT_SECRET`
- `APP_JWT_EXPIRATION_MS`
- `APP_CORS_ALLOWED_ORIGINS`
- `APP_BOOTSTRAP_ADMIN_EMAIL`
- `APP_BOOTSTRAP_ADMIN_PASSWORD`
- `APP_BOOTSTRAP_ADMIN_NAME`

Default PostgreSQL values:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/zorvyn
SPRING_DATASOURCE_USERNAME=somu
SPRING_DATASOURCE_PASSWORD=somu
SPRING_DATASOURCE_DRIVER=org.postgresql.Driver
```

## Testing

```bash
./mvnw test
```

Current automated coverage includes:

- application context boot
- admin access to record creation
- viewer denial on record creation
- viewer access to dashboard summary

## Assumptions and Tradeoffs

- Public self-registration creates a `VIEWER` user by default. Elevated roles are assigned only by admins.
- PostgreSQL is the default datastore. Tests use H2 through test resources so they can run without a local database.
- Summary aggregation is implemented in the service layer for clarity and simplicity rather than database-specific reporting queries.
- Pagination and authentication refresh flows were left out to keep the submission focused on the core assignment requirements.

## Assignment Mapping

- User and role management: implemented through admin user APIs, `Roles`, and `UserStatus`
- Financial records management: implemented through `FinancialRecord` CRUD and filters
- Dashboard summary APIs: implemented through `/api/dashboard/summary`
- Access control: enforced with Spring Security JWT + `@PreAuthorize`
- Validation and error handling: implemented with Bean Validation and global exception handling
- Data persistence: implemented with JPA and PostgreSQL-compatible config
