# Patient Record System

## Project overview

Patient Record System is a full-stack patient CRUD application built with Spring Boot and Angular.

The application provides:

- User login using seeded demonstration credentials
- Patient list grid
- Patient creation, update, and soft deletion
- Backend patient-note create, pageable list, and update API
- Search by PID or patient first/last name
- Server-side pagination and sorting
- Page-size selection and go-to-page navigation
- Australian address validation
- Australian locale date display
- H2-backed local persistence by default
- Optional PostgreSQL persistence through a Spring profile
- Liquibase-managed database schema with Hibernate validation
- Privacy-safe service-boundary logging through Spring AOP
- Actuator health, application-info, disk, and database-connection observability
- Role-restricted internal actuator endpoints
- REST API integration between Angular and Spring Boot

## Technology stack

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- Spring Security with JWT bearer authentication
- Maven
- H2 in-memory database by default
- PostgreSQL runtime driver and optional PostgreSQL profile
- Angular 22
- TypeScript

## Repository structure

```text
solution_3/
├── README.md
├── docs/
│   ├── technical-requirements.md
│   ├── erd.md
│   └── api-contracts.md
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
- PostgreSQL only when using the optional PostgreSQL profile; PostgreSQL 15 or newer is recommended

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

Use the seeded local demonstration accounts:

| Username | Password | Role | Purpose |
|---|---|---|---|
| `demo` | `Demo123!` | `USER` | Normal patient API access |
| `internal` | `Internal123!` | `INTERNAL` | Patient API and restricted actuator access |

These credentials are intended only for the local seeded demonstration database.

JWT signing keys are generated when the backend starts. Existing tokens are invalidated when the backend restarts.

## Actuator observability

Spring Boot Actuator endpoints are exposed beneath `/actuator`.

Public endpoints:

| Endpoint | Behavior |
|---|---|
| `GET /actuator/health` | Returns only aggregate health status to anonymous and normal users |
| `GET /actuator/info` | Returns controlled application metadata |

All other actuator endpoints require an authenticated user with the `INTERNAL` role. When the internal user calls `/actuator/health`, the response includes database and disk-space health components. Internal users can also inspect detailed metrics, including:

| Metric | Purpose |
|---|---|
| `/actuator/metrics/disk.free` | Free disk bytes |
| `/actuator/metrics/disk.total` | Total disk bytes |
| `/actuator/metrics/hikaricp.connections.active` | Active database-pool connections |
| `/actuator/metrics/hikaricp.connections.idle` | Idle database-pool connections |
| `/actuator/metrics/hikaricp.connections.usage` | Database-connection acquisition/use timing |

Example public health response:

```json
{
  "status": "UP"
}
```

Detailed health information is intentionally hidden from anonymous and normal users because it can reveal internal paths, database details, and resource usage.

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

The schema is created and versioned by Liquibase; Hibernate runs in `validate` mode rather than owning schema creation. The database is seeded with Australian states, the demo user, 50 active sample patients (`P000001` through `P000050`), and sample patient notes. The patient seed data exercises pagination, sorting, wrapping, search behavior, and active-note counts. The next generated patient identifier starts at `P000051`.

## Optional PostgreSQL profile

PostgreSQL support is available through the `postgres` Spring profile. H2 remains the default zero-setup database for the assessment.

Prepare a PostgreSQL database and user, then provide the connection through environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/patientdb` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `patient_app` | Database username |
| `DB_PASSWORD` | blank | Database password; must be supplied for a secured database |

Example local Docker database:

```bash
docker run --name patient-postgres \
  -e POSTGRES_DB=patientdb \
  -e POSTGRES_USER=patient_app \
  -e POSTGRES_PASSWORD=local-password \
  -p 5432:5432 \
  -d postgres:16
```

Run the backend with PostgreSQL from Git Bash or a Unix-like shell:

```bash
cd backend
export DB_PASSWORD=local-password
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

From PowerShell:

```powershell
cd backend
$env:DB_PASSWORD='local-password'
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

If `DB_URL` or `DB_USERNAME` differ from the defaults, export those variables as well.

The PostgreSQL profile disables the H2 console and uses the PostgreSQL `nextval` sequence syntax. Liquibase owns schema creation for both databases, while the portable seed script inserts missing demo rows without duplicating them when the application restarts. PostgreSQL data persists across backend restarts.

For production use, keep Hibernate in validation mode, review Liquibase changes through the normal release process, externalize secrets, and disable demo patient seeding.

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

## Documentation

Detailed design artifacts are maintained in `docs/`:

- `docs/technical-requirements.md` — functional and technical requirements
- `docs/erd.md` — database entity relationship diagram, keys, indexes, and seed data
- `docs/api-contracts.md` — REST API endpoint contracts and payload examples
