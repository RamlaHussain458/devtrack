# DevTrack

A developer learning and project tracker. Track your projects and tasks, set weekly learning goals, and see your study activity at a glance.

> **Status:** work in progress. The React interface runs on sample data, and the Spring Boot API with PostgreSQL is being built. See the roadmap below.

## Features

| Feature | Status |
| --- | --- |
| Dashboard with next task, 14-day study strip and weekly goals | Done (sample data) |
| Projects page with task checklist and status filter | Done (sample data) |
| Learning goals with progress tracking | Done (sample data) |
| Projects REST API with validation and paging | In progress |
| Tasks and learning goals API | Planned |
| Login with JWT | Planned |
| AI learning assistant and GitHub activity | Planned |

## Tech stack

| Layer | Technology |
| --- | --- |
| Frontend | React, Vite, Tailwind CSS, React Router, Vitest |
| Backend | Java 25, Spring Boot 4, Spring Data JPA, Bean Validation |
| Database | PostgreSQL 17, Flyway migrations |
| Testing | JUnit, Testcontainers, Vitest and Testing Library |
| DevOps | Docker Compose, GitHub Actions |
| Planned | Cloudflare Pages, Render, AWS with Terraform |

## Architecture

```
React (browser)  →  Spring Boot REST API  →  PostgreSQL
                    Controller → Service → Repository
```

The backend is a modular monolith organised by feature. Controllers handle HTTP only, services hold the business rules, and repositories talk to the database. Responses use record DTOs, and errors use the standard `ProblemDetail` format. The database schema is managed only by Flyway migrations.

## Project structure

```
devtrack/
  frontend/              React app
  backend/               Spring Boot API
  docker-compose.yml     Local PostgreSQL
  .env.example           Settings template
  .github/workflows/     CI pipeline
```

## Getting started

**Requirements:** Node.js 24, Java 25, Docker Desktop and Git.

```bash
git clone https://github.com/RamlaHussain458/devtrack.git
cd devtrack
```

**1. Database.** Copy the settings template, set your own password in `.env`, and start PostgreSQL:

```bash
cp .env.example .env
docker compose up -d
```

On Windows PowerShell, use `Copy-Item .env.example .env` for the first line.

**2. Backend.** From the `backend` folder:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell, use `.\mvnw.cmd spring-boot:run`. The API starts on `http://localhost:8081`, and the health check is at `http://localhost:8081/actuator/health`.

**3. Frontend.** From the `frontend` folder:

```bash
npm install
npm run dev
```

The app opens on `http://localhost:5173`.

## API

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/v1/projects` | List projects, with `page` and `size` parameters |
| GET | `/api/v1/projects/{id}` | Get one project |
| POST | `/api/v1/projects` | Create a project |
| PUT | `/api/v1/projects/{id}` | Update a project |
| DELETE | `/api/v1/projects/{id}` | Delete a project |

## Running tests

```bash
# frontend (from the frontend folder)
npm test

# backend (from the backend folder, Docker must be running)
./mvnw test
```

## Roadmap

1. Project setup and GitHub (done)
2. React interface and CI (done)
3. Spring Boot API with PostgreSQL (in progress)
4. Connect the frontend to the API and add login
5. Docker images for the app
6. Deploy the frontend, API and database
7. GitHub activity and AI features
8. AWS deployment with Terraform, monitoring and backups
