# DevTrack

[![CI](https://github.com/RamlaHussain458/devtrack/actions/workflows/ci.yml/badge.svg)](https://github.com/RamlaHussain458/devtrack/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F)
![React](https://img.shields.io/badge/React-Vite-61DAFB)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791)

A developer learning and project tracker. Keep track of your projects and tasks, set weekly learning goals, log study time, and see your activity at a glance.

> **Status:** work in progress. The React interface runs on a Spring Boot API backed by PostgreSQL. Login, containerised deployment and cloud hosting are next. See the [roadmap](#roadmap).

<!-- Add a screenshot once you have one: ![Dashboard](docs/dashboard.png) -->

## Table of contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [API](#api)
- [Testing](#testing)
- [Project structure](#project-structure)
- [Engineering practices](#engineering-practices)
- [Roadmap](#roadmap)

## Features

| Feature | Status |
| --- | --- |
| Today screen with your next task, 14-day study strip and weekly goal progress | Available |
| Projects with status filter and task checklists | Available |
| Learning goals with weekly targets and one-click study logging | Available |
| Loading, empty and error states, with retry when the API is unreachable | Available |
| User accounts and login (JWT) | In progress |
| GitHub activity and AI learning assistant | Planned |

## Tech stack

| Layer | Technology |
| --- | --- |
| Frontend | React, Vite, Tailwind CSS, React Router, TanStack Query |
| Backend | Java 25, Spring Boot 4, Spring Data JPA, Bean Validation |
| Database | PostgreSQL 17, Flyway migrations |
| Testing | JUnit, Testcontainers, Vitest, Testing Library |
| DevOps | Docker Compose, GitHub Actions |
| Planned | Cloudflare Pages, Render, AWS with Terraform |

## Architecture

```mermaid
flowchart LR
    Browser["React app"] -->|"JSON over HTTP"| API["Spring Boot REST API"]
    API --> DB[("PostgreSQL")]
    Flyway["Flyway migrations"] -.->|"create and change tables"| DB
```

The backend is a modular monolith organised by feature (`project`, `task`, `learning`). Each feature has a controller (HTTP only), a service (business rules and transactions), a repository (database access) and record DTOs (the API shape, separate from the database entities). Errors use the standard `ProblemDetail` format.

## Getting started

**Requirements:** Git, Node.js 24, Java 25 and Docker Desktop.

```bash
git clone https://github.com/RamlaHussain458/devtrack.git
cd devtrack
```

**1. Settings and database.** Copy the settings template, choose your own database password in `.env`, then start PostgreSQL:

```bash
cp .env.example .env
docker compose up -d
```

On Windows PowerShell, use `Copy-Item .env.example .env` for the first line.

**2. Backend.** From the `backend` folder:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell, use `.\mvnw.cmd spring-boot:run`. The API listens on `http://localhost:8081`, and the health check is at `http://localhost:8081/actuator/health`. Flyway creates the tables on first start.

**3. Frontend.** From the `frontend` folder:

```bash
npm install
npm run dev
```

Open `http://localhost:5173`. In development, Vite forwards `/api` requests to the backend, so no extra setup is needed.

## Configuration

Settings come from environment variables. For local development they are read from a `.env` file in the repository root, which is never committed.

| Variable | Purpose | Default |
| --- | --- | --- |
| `DB_PASSWORD` | PostgreSQL password, shared by Docker Compose and the API | none, required |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` | Database connection | `localhost`, `5432`, `devtrack`, `devtrack` |
| `SERVER_PORT` | API port | `8081` |

## API

All paths start with `/api/v1`. List endpoints for projects are paged with `page` and `size` (maximum 100).

| Method | Path | Description |
| --- | --- | --- |
| GET, POST | `/projects` | List or create projects |
| GET, PUT, DELETE | `/projects/{id}` | Read, update or delete a project |
| GET, POST | `/projects/{projectId}/tasks` | List or create tasks |
| PUT, DELETE | `/projects/{projectId}/tasks/{taskId}` | Update or delete a task |
| GET, POST | `/learning-goals` | List goals with this week's progress, or create one |
| DELETE | `/learning-goals/{goalId}` | Delete a goal |
| POST | `/learning-goals/{goalId}/sessions` | Log a study session |
| GET | `/activity?days=14` | Study minutes per day, with zeros for empty days |

Validation errors return `400`, unknown or inaccessible records return `404`.

## Testing

```bash
# Frontend, from the frontend folder
npm test

# Backend, from the backend folder (Docker must be running)
./mvnw test
```

Backend tests run against a real PostgreSQL started by Testcontainers, so they exercise the actual migrations and queries. GitHub Actions runs both suites on every pull request.

## Project structure

```
devtrack/
  frontend/              React application
    src/api/             HTTP client and API functions
    src/hooks/           Data fetching and mutations (TanStack Query)
    src/pages/           Today, Projects, Learning
    src/components/      Shared interface components
  backend/               Spring Boot API
    src/main/java/com/devtrack/
      common/            Shared error handling and paging
      project/           Projects
      task/              Tasks
      learning/          Learning goals, study sessions, activity
    src/main/resources/db/migration/   Flyway migrations
  docker-compose.yml     Local PostgreSQL
  .env.example           Settings template
  .github/workflows/     CI pipeline
```

## Engineering practices

- **Schema as code.** Flyway migrations are the only way the database schema changes. Hibernate only validates it.
- **No secrets in Git.** Credentials live in a gitignored `.env`. Production secrets will come from the host's environment settings.
- **Pull requests only.** `main` is protected. Work happens on feature branches and merges after CI passes.
- **Conventional Commits.** Messages look like `feat: add projects page` or `fix: read database password from .env`.
- **Tested with real infrastructure.** Integration tests use Testcontainers instead of an in-memory database.

## Roadmap

- [x] Repository, project setup and CI
- [x] React interface: Today, Projects and Learning screens
- [x] Spring Boot API with PostgreSQL and Flyway
  - [x] Projects
  - [x] Tasks
  - [x] Learning goals, study sessions and activity
- [x] Connect the frontend to the API with loading and error states
- [ ] Authentication
  - [ ] Registration and login with JWT
  - [ ] Per-user data isolation
- [ ] Docker images for the frontend and API
- [ ] Deployment
  - [ ] Frontend, API and managed database online
  - [ ] HTTPS and custom domain
- [ ] GitHub activity integration
- [ ] AI learning assistant and task suggestions
- [ ] AWS deployment with Terraform
  - [ ] Monitoring and alerts
  - [ ] Backups