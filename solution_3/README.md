# Xtramile Patient Web Application

## Project overview

This solution implements the Xtramile patient web application coding exercise as a full-stack CRUD application.

The application will provide:

- Patient list grid
- Patient creation, update, and soft deletion
- Search by PID or patient name
- Server-side pagination and sorting
- Australian address validation
- User login using seeded demonstration credentials
- H2-backed local persistence
- REST API integration between Angular and Spring Boot

## Technology stack

- Java 17
- Spring Boot 3.x
- Spring Data JPA
- Spring Security
- Spring REST API
- Maven
- H2 database
- Angular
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
│   ├── .mvn/
│   └── src/
│       ├── main/
│       │   ├── java/com/antasena/
│       │   │   ├── PatientApplication.java
│       │   │   ├── auth/
│       │   │   ├── common/
│       │   │   ├── config/
│       │   │   └── patient/
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│           └── java/com/antasena/
│               ├── PatientApplicationTests.java
│               ├── auth/
│               └── patient/
└── frontend/
    ├── angular.json
    ├── package.json
    ├── tsconfig.json
    └── src/
        ├── index.html
        ├── main.ts
        └── app/
```

## Local development

Start the backend:

```bash
cd backend
./mvnw spring-boot:run
```

Start the frontend:

```bash
cd frontend
npm start
```

The Angular development server runs on `http://localhost:4200` and proxies `/api` requests to the Spring Boot backend on `http://localhost:8080`.

Useful verification commands:

```bash
cd backend && ./mvnw test
cd frontend && npm run build
cd frontend && npm test -- --watch=false
```

## Documentation

Detailed design artifacts are maintained in `docs/`:

- `docs/technical-requirements.md` — functional and technical requirements
- `docs/erd.md` — database entity relationship diagram, keys, indexes, and seed data
- `docs/api-contracts.md` — REST API endpoint contracts and payload examples
