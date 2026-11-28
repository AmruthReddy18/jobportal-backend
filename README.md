# Job Portal Backend

A RESTful backend for a job portal where job seekers can discover and apply for jobs, and recruiters can manage companies, job listings, and applications. Built as a personal project to demonstrate Java and Spring Boot backend development.

**Developer:** Mula Venkata Amruth Reddy

## Features

- Job seeker registration and login with BCrypt password hashing and JWT authentication.
- Role-based access for job seekers and recruiters, with ownership checks for recruiter-managed resources.
- Company profiles and job listing management, including soft deletion.
- Job search with filters, pagination, and sorting.
- PDF resume upload, validation, private storage, and access-controlled download.
- Job applications with duplicate prevention and a defined status workflow.
- Flyway database migrations, consistent API errors, request validation, and execution-time logging.
- OpenAPI/Swagger documentation and an Actuator health endpoint.

## Technology stack

- Java 21, Spring Boot 4, Maven
- Spring Web MVC, Spring Security, Spring Data JPA, Hibernate
- JWT, BCrypt, Bean Validation
- MySQL 8, Flyway
- Docker Compose
- JUnit, Mockito, Testcontainers
- Springdoc OpenAPI / Swagger UI

## Run with Docker Compose

### Prerequisites

- Docker Desktop with Docker Compose
- Git, if cloning this repository

### Configure environment

Create a `.env` file in the repository root. For example, open PowerShell in the project folder and run `notepad .env`, then add your own local values:

```dotenv
MYSQL_ROOT_PASSWORD=replace-with-a-local-root-password
DB_NAME=jobportal_db
DB_USERNAME=jobportal_user
DB_PASSWORD=replace-with-a-local-database-password
APP_JWT_SECRET=replace-with-a-random-secret-of-at-least-32-characters
APP_JWT_EXPIRATION_MINUTES=60
APP_PORT=8081
```

Use private values for local development. Do not commit `.env` or put real secrets in this README. `.env` is excluded by `.gitignore`.

### Start the application

From the repository root, run:

```powershell
docker compose up --build -d
```

Compose builds the Spring Boot JAR into the API image, starts MySQL, waits for the database health check, and then starts the API with the `prod` Spring profile. Flyway applies database migrations during application startup.

Check container status and API logs:

```powershell
docker compose ps
docker compose logs -f api
```

With `APP_PORT=8081`, use:

- Swagger UI: <http://localhost:8081/swagger-ui/index.html>
- Health check: <http://localhost:8081/actuator/health>
- OpenAPI JSON: <http://localhost:8081/v3/api-docs>

Stop the containers while retaining database and resume data:

```powershell
docker compose down
```

To also erase the database and uploaded resume volumes, run `docker compose down -v`.

## Run Spring Boot locally

Local execution uses the `dev` profile. MySQL must be running and reachable at `localhost:3306`. Start MySQL with `docker compose up -d mysql`, then provide `DB_USERNAME`, `DB_PASSWORD`, and `APP_JWT_SECRET` as environment variables in your terminal or IDE run configuration. Spring Boot does not automatically load values from `.env` when launched directly from an IDE.

Run the application from PowerShell:

```powershell
./mvnw.cmd spring-boot:run
```

The local API uses port `8080` by default. Swagger UI is available at <http://localhost:8080/swagger-ui/index.html>.

## Main API endpoints

| Method | Endpoint | Purpose | Access |
|---|---|---|---|
| `POST` | `/api/auth/register` | Register a job seeker | Public |
| `POST` | `/api/auth/login` | Log in and receive a JWT | Public |
| `GET` | `/api/auth/me` | Get the authenticated user | Authenticated |
| `POST` | `/api/companies` | Create a company profile and enable recruiter access | Authenticated |
| `GET` | `/api/companies/{id}` | View a company | Public |
| `GET`, `PUT`, `DELETE` | `/api/companies/me` | View, update, or delete your company profile | Recruiter |
| `GET` | `/api/jobs` | Search published jobs | Public |
| `GET` | `/api/jobs/{id}` | View a job | Public |
| `GET` | `/api/jobs/mine` | List your jobs | Recruiter |
| `POST`, `PUT`, `DELETE` | `/api/jobs`, `/api/jobs/{id}` | Create, update, or soft-delete jobs | Recruiter |
| `POST` | `/api/resumes` | Upload a PDF resume (`multipart/form-data`, field `file`) | Job seeker |
| `GET` | `/api/resumes` | List your resumes | Job seeker |
| `GET` | `/api/resumes/{id}/download` | Download an authorized resume | Owner or eligible recruiter |
| `DELETE` | `/api/resumes/{id}` | Delete your resume | Job seeker |
| `POST` | `/api/jobs/{jobId}/applications` | Apply to a job with a resume ID | Job seeker |
| `GET` | `/api/applications/mine` | List your applications | Job seeker |
| `GET` | `/api/jobs/{jobId}/applications` | List applicants for your job | Recruiter |
| `PATCH` | `/api/applications/{id}/status` | Update an application status | Recruiter |
| `PATCH` | `/api/applications/{id}/withdraw` | Withdraw your application | Job seeker |

For request schemas and interactive calls, open Swagger UI. Authenticated requests use `Authorization: Bearer <token>`.

### Job search example

```text
GET /api/jobs?title=java&location=remote&type=FULL_TIME&skill=spring&page=0&size=20&sort=createdAt,desc
```

Employment types: `FULL_TIME`, `PART_TIME`, `CONTRACT`, `INTERNSHIP`, `TEMPORARY`.

## Recruiter and seeker workflow

1. Register and log in as a job seeker; use the returned JWT for authenticated calls.
2. A user who wants recruiter access creates a company profile, then logs in again to receive a token with the recruiter role.
3. The recruiter creates and publishes a job.
4. The job seeker uploads a PDF resume and applies to the published job using the resume ID.
5. The recruiter views applicants and updates application statuses.

## Tests

Run the test suite from PowerShell:

```powershell
./mvnw.cmd test
```

The repository integration tests use Testcontainers and require Docker to be available.

## Project structure

```text
src/main/java/com/amruth/jobportal/
├── auth/          # registration, login, JWT filter and services
├── application/  # job application workflow
├── company/      # recruiter company profiles
├── job/          # jobs, skills, search and pagination
├── resume/       # PDF resume upload and download
├── user/         # users, roles and repository
└── config/       # security, OpenAPI and application configuration

src/main/resources/
├── application*.yml
└── db/migration/ # Flyway SQL migrations
```

## Security and scope

- Keep real credentials in environment variables or a secret manager; never commit them.
- Resume uploads are restricted to PDF files and checked for size and content signature.
- Job and company write operations enforce recruiter ownership.
- Application records prevent duplicate applications for the same seeker and job.
- This is a portfolio project foundation; production deployment still requires environment-specific secrets, HTTPS, monitoring, and operational configuration.
