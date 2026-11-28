# Job Portal Backend

A REST API for job seekers and recruiters, built with Java 21, Spring Boot 4, Spring Security, JWT, MySQL, Flyway, Docker, and Testcontainers.

## Features

- Job seeker registration, BCrypt password storage, login, and stateless JWT authentication.
- Recruiter onboarding through company creation; company and job ownership checks.
- Job CRUD with soft deletion, job-skill relationships, dynamic filters, pagination, and sorting.
- PDF resume upload to a persistent volume, private download, and ownership checks.
- Job applications with duplicate protection, resume selection, and a constrained status workflow.
- Consistent API errors, request validation, execution-time logging, OpenAPI, and health checks.

## Run locally

1. Install JDK 21 and Docker Desktop.
2. Start MySQL: `docker compose up -d mysql`.
3. Start the API from the IDE using the `dev` profile, or run `./mvnw spring-boot:run`.
4. Open Swagger UI at `http://localhost:8080/swagger-ui/index.html`.

The development profile uses local-only database credentials and JWT secret values. Do not reuse them outside local development.

## Run the full container stack

Copy `.env.example` to `.env`, replace the example secrets, then run `docker compose up --build`. The API uses the `prod` profile, Flyway migrations, a persistent database volume, and a separate resume volume. Set `APP_JWT_SECRET` to a random value of at least 32 characters. For deployed environments, inject secrets from a secret manager and use TLS at the ingress or reverse proxy.

## Main API flow

1. Register a job seeker at `POST /api/auth/register` with `fullName`, `email`, `password`, and `role: "JOB_SEEKER"`.
2. Login at `POST /api/auth/login`; send the returned access token as `Authorization: Bearer <token>`.
3. A user who wants to recruit creates their company at `POST /api/companies`. That action changes the account role to `RECRUITER`; log in again to receive a token with current access.
4. Recruiters create jobs at `POST /api/jobs`. A new job starts in `DRAFT`; set `status` to `PUBLISHED` to expose it in public search.
5. Job seekers upload a PDF to `POST /api/resumes` as multipart form data with the key `file`.
6. Apply at `POST /api/jobs/{jobId}/applications` with a `resumeId` and optional `coverLetter`.
7. Recruiters review applicants at `GET /api/jobs/{jobId}/applications` and update the status at `PATCH /api/applications/{id}/status`.

## Search and paging

`GET /api/jobs?title=java&location=remote&type=FULL_TIME&skill=spring&page=0&size=20&sort=createdAt,desc`

Supported employment types are `FULL_TIME`, `PART_TIME`, `CONTRACT`, `INTERNSHIP`, and `TEMPORARY`.

## Security behavior

- Registration only creates job seeker accounts. A recruiter role is granted when an authenticated user creates a company profile.
- Public job and company detail routes are read-only. Write routes require a role and services verify record ownership.
- Resume files are restricted to PDF, limited by `APP_UPLOAD_MAX_SIZE_MB`, stored under generated UUID filenames, and downloadable by the owner or a recruiter whose job has an application using that resume.
- Jobs are soft-deleted so application history stays in the database.
- Applications are unique per job seeker and job. Recruiter status changes follow `APPLIED → IN_REVIEW → INTERVIEW → OFFERED → HIRED`, with rejection allowed from active review steps. Job seekers may withdraw an active application.

## Tests

Run `./mvnw test`. Repository integration tests use Testcontainers and require Docker to be available. Unit tests can run without Docker.

## Health and API docs

- Health: `/actuator/health`
- OpenAPI JSON: `/v3/api-docs`
- Swagger UI: `/swagger-ui/index.html`
