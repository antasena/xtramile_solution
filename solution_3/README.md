# Patient Record System

## Project overview

Patient Record System is a full-stack patient CRUD application built with Spring Boot and Angular.

The application provides:

- User login using seeded demonstration credentials
- Patient list grid
- Patient creation, update, and soft deletion
- Search by PID or patient first/last name
- Server-side pagination and sorting
- Page-size selection and go-to-page navigation
- Australian address validation
- Australian locale date display
- H2-backed local persistence
- REST API integration between Angular and Spring Boot

## Technology stack

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- Spring Security with JWT bearer authentication
- Maven
- H2 in-memory database
- Angular 22
- TypeScript

## Repository structure

```text
solution_3/
├── README.md
├── docs/
│   ├── technical-requirements.md
│   ├── erd.md
│   ├── api-contracts.md
│   └── thunder-client.env
├── backend/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   └── src/
└── frontend/
    ├── angular.json
    ├── package.json
    └── src/
```

## Prerequisites

- Java 17 or newer
- Node.js and npm

## Local development

### 1. Start the backend

From Git Bash or a Unix-like shell:

```bash
cd backend
./mvnw spring-boot:run
```

From Windows Command Prompt or PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### 2. Start the frontend

```bash
cd frontend
npm install
npm start
```

The frontend runs on:

```text
http://localhost:4200
```

The Angular development server proxies `/api` requests to `http://localhost:8080`.

## Demo login

Use the seeded local demonstration account:

| Username | Password |
|---|---|
| `demo` | `Demo123!` |

JWT signing keys are generated when the backend starts. Existing tokens are invalidated when the backend restarts.

## Local database

The application uses an in-memory H2 database. Data is reset whenever the backend restarts.

H2 console:

```text
http://localhost:8080/h2-console
```

Connection details:

| Setting | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:patientdb` |
| Username | `sa` |
| Password | blank |

The database is seeded with Australian states, the demo user, and sample patient `P000001`.

## Verification commands

Backend tests:

```bash
cd backend
./mvnw test
```

Frontend tests:

```bash
cd frontend
npm test -- --watch=false
```

Frontend production build:

```bash
cd frontend
npm run build
```

## HTTP client environment

A Thunder Client-compatible environment file is available at:

```text
docs/thunder-client.env
```

It defines the local API base URL, seeded PID, demo credentials, and an empty `accessToken` variable.

## Documentation

Detailed design artifacts are maintained in `docs/`:

- `docs/technical-requirements.md` — functional and technical requirements
- `docs/erd.md` — database entity relationship diagram, keys, indexes, and seed data
- `docs/api-contracts.md` — REST API endpoint contracts and payload examples
