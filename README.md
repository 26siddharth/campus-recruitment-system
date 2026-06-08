# Campus Recruitment System (Training & Placement Management System)

Full-stack application with **Spring Boot** backend and **MySQL** database. Frontend: HTML, CSS, Bootstrap, JavaScript (Fetch API).

## Prerequisites

- **Java 17**
- **Maven 3.6+**
- **MySQL 8** (or 5.7)

## Database Setup

1. Install and start MySQL.
2. Create database (optional; app can create it if allowed):
   ```sql
   CREATE DATABASE IF NOT EXISTS campus_recruitment_db;
   ```
3. Update `src/main/resources/application.properties` if needed:
   - `spring.datasource.url` – JDBC URL
   - `spring.datasource.username` – MySQL user
   - `spring.datasource.password` – MySQL password

Default in the project:
- URL: `jdbc:mysql://localhost:3306/campus_recruitment_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- Username: `root`
- Password: `root`

## How to Run

### 1. Backend

```bash
cd campus-recruitment-system
mvn spring-boot:run
```

Server runs at **http://localhost:8080**.

### 2. Frontend

Open in a browser:

- **http://localhost:8080**

Static files are served from `src/main/resources/static/` (index.html, css, js).

## Default Admin

On first run, a default admin user is created:

- **Email:** `admin@campus.com`
- **Password:** `admin123`

Use this to log in as Admin and approve students/companies.

## Roles

| Role    | Description                          |
|---------|--------------------------------------|
| ADMIN   | Training & Placement Officer – approve users, view drives/applications, reports |
| STUDENT | Update profile, upload resume, view drives, apply, track applications, placement history |
| COMPANY | Register, post drives, view applicants, shortlist/select/reject |

## API Overview

- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`
- **Student:** `/api/students/profile`, `/api/students/drives`, `/api/students/drives/{id}/apply`, `/api/students/applications`, `/api/students/placements`, `POST /api/students/resume`
- **Company:** `/api/companies/drives` (GET/POST), `/api/companies/drives/{id}/applicants`, `PUT /api/companies/applications/{id}/status`
- **Admin:** `/api/admin/pending-approvals`, `POST /api/admin/users/{id}/approve`, `/api/admin/drives`, `/api/admin/applications`, `/api/admin/report`

All endpoints except `/api/auth/**` and static resources require **JWT** in header: `Authorization: Bearer <token>`.

## Project Structure

```
src/main/java/com/campus/recruitment/
├── config/          # Security, Web, DataInitializer
├── controller/      # Auth, Student, Company, Admin
├── dto/             # Request/Response DTOs
├── entity/          # JPA entities
├── exception/       # Global exception handler
├── repository/      # JPA repositories
├── security/        # JWT, UserPrincipal, filters
└── service/         # Business logic
src/main/resources/
├── application.properties
└── static/          # index.html, css/, js/
sql/
├── schema.sql       # Reference DDL
└── sample-data.sql
```

## Build

```bash
mvn clean package
java -jar target/campus-recruitment-system-1.0.0.jar
```

## Notes

- JWT secret and expiration are in `application.properties` (`jwt.secret`, `jwt.expiration-ms`). Change them in production.
- Resume uploads are stored under `file.upload-dir` (default: `uploads/resumes`).
- Student eligibility for a drive is checked by CGPA, branch, backlogs, and placement status when they apply.
