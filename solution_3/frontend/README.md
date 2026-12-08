# Patient Record System Frontend

Angular frontend for the Patient Record System. It communicates with the Spring Boot backend through the `/api` development proxy.

## Prerequisites

- Node.js and npm
- Backend running at `http://localhost:8080`

Install dependencies from this directory:

```bash
npm install
```

## Development server

```bash
npm start
```

The application runs at `http://localhost:4200`. Requests under `/api` are proxied to the backend using `proxy.conf.json`.

Sign in with the local demonstration credentials documented in the repository root `README.md`.

## Verification

Run the frontend unit tests once:

```bash
npm test -- --watch=false
```

Build the production bundle:

```bash
npm run build
```
