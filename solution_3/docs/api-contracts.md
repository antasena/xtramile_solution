# API Contracts

## Authentication API

Base path: `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/login` | Authenticate a system user and return an access token |

### Login request

```json
{
  "username": "demo",
  "password": "Demo123!"
}
```

### Login response

```json
{
  "accessToken": "jwt-token-value",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "username": "demo"
}
```

### Demo user

The local H2 database is seeded with these demonstration accounts:

| Username | Password | Role | Notes |
|---|---|---|---|
| `demo` | `Demo123!` | `USER` | Local demo only; database stores a BCrypt hash |
| `internal` | `Internal123!` | `INTERNAL` | Local actuator/internal demo only; database stores a BCrypt hash |

## Endpoint authentication

Patient and state endpoints require the bearer token returned by login:

```http
Authorization: Bearer <accessToken>
```

Only `POST /api/auth/login`, the public actuator health/info endpoints, and the local H2 console are unauthenticated.

## Actuator endpoints

Base path: `/actuator`

| Endpoint | Access | Description |
|---|---|---|
| `GET /actuator/health` | Public | Aggregate application health status |
| `GET /actuator/info` | Public | Controlled application metadata |
| `GET /actuator/metrics` | `INTERNAL` role | List available operational metrics |
| `GET /actuator/metrics/{name}` | `INTERNAL` role | Inspect one operational metric |
| Other `/actuator/**` endpoints | `INTERNAL` role | Restricted operational endpoints |

Public or ordinary-user health response:

```json
{
  "status": "UP"
}
```

A caller with the `INTERNAL` role receives health components and details, including database status and disk usage:

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "H2",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 511451664384,
        "free": 401940832256,
        "threshold": 10485760,
        "path": "application-path",
        "exists": true
      }
    }
  }
}
```

Useful internal usage metrics include:

| Metric | Description |
|---|---|
| `disk.free` | Free disk bytes |
| `disk.total` | Total disk bytes |
| `hikaricp.connections.active` | Currently active database-pool connections |
| `hikaricp.connections.idle` | Currently idle database-pool connections |
| `hikaricp.connections.usage` | Database-connection usage timing |

Example metric response:

```json
{
  "name": "disk.free",
  "measurements": [
    {
      "statistic": "VALUE",
      "value": 401940832256
    }
  ]
}
```

## Patient API

Base path: `/api/patients`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/patients?page=0&size=10&sort=lastName,asc&search=smith` | Search and paginate active patients |
| `GET` | `/api/patients/{pid}` | Retrieve one active patient |
| `POST` | `/api/patients` | Create patient |
| `PUT` | `/api/patients/{pid}` | Update patient |
| `DELETE` | `/api/patients/{pid}` | Soft-delete patient |

### Patient search query parameters

| Parameter | Description | Example |
|---|---|---|
| `page` | Zero-based page index | `0` |
| `size` | Number of rows per page | `20` |
| `search` | PID exact search or first/last-name prefix search | `smith` |
| `sort` | Sort property and direction; repeat the parameter for compound sorting. Supported properties are `pid`, `firstName`, `lastName`, and `dateOfBirth`. Defaults to `pid,asc` when omitted | `sort=lastName,asc&sort=firstName,asc` |

The patient grid uses compound sorting for the name column:

```http
GET /api/patients?page=0&size=10&sort=lastName,asc&sort=firstName,asc
```

Single-column sorting examples:

```http
GET /api/patients?page=0&size=10&sort=pid,asc
GET /api/patients?page=0&size=10&sort=dateOfBirth,desc
```

Unsupported sort properties return HTTP `400 Bad Request`.

## State lookup API

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/states` | Retrieve Australian state lookup values |

## Patient request

```json
{
  "firstName": "Jane",
  "lastName": "Smith",
  "dateOfBirth": "1985-04-12",
  "gender": "FEMALE",
  "phoneNumber": "0412345678",
  "address": {
    "addressLine": "12 Example Street",
    "suburb": "Sydney",
    "state": "NSW",
    "postcode": "2000"
  }
}
```

### Date-of-birth validation

`dateOfBirth` must use ISO format `yyyy-MM-dd`, for example `1985-04-12`. Invalid date formats return HTTP `400` with this message:

```text
dateOfBirth must use date format yyyy-MM-dd
```

### Phone number validation

`phoneNumber` must be an Australian number without spaces or punctuation:

- National format: `0412345678` or `0212345678`
- International format: `+61412345678`

Validation rule: `^(?:\+61|0)[23478]\d{8}$`

## Patient response

```json
{
  "pid": "P000001",
  "firstName": "Jane",
  "lastName": "Smith",
  "dateOfBirth": "1985-04-12",
  "gender": "FEMALE",
  "phoneNumber": "0412345678",
  "noteCount": 3,
  "version": 0,
  "address": {
    "addressLine": "12 Example Street",
    "suburb": "Sydney",
    "state": "NSW",
    "postcode": "2000"
  },
  "createdAt": "2026-12-08T10:15:30Z",
  "updatedAt": "2026-12-08T10:15:30Z"
}
```

## Paginated patient response

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true,
  "sort": ["lastName,asc"]
}
```

`sort` is an array using the same `property,direction` representation accepted by the query parameter. Compound name sorting is represented as multiple entries, for example `["lastName,asc", "firstName,asc"]`.

## Search behavior

- Blank search returns active patients with pagination
- Search matching the PID format performs a case-insensitive exact PID match
- Otherwise, search performs a case-insensitive prefix match against first name and last name; SQL wildcard characters are treated as literal search text
- `DELETED` patients are excluded
- Pagination and sorting are performed by the database for list and name-prefix searches. Exact-PID searches return at most one database row; equivalent page bounds are applied in memory so out-of-range pages return empty content while preserving the correct total count

## Duplicate patient validation

Create and update operations reject a patient as a duplicate when the trimmed first name, last name, and date of birth match another `ACTIVE` patient case-insensitively. The API returns HTTP `409 Conflict` with this message:

```text
Active patient already exists with the same first name, last name, and date of birth
```

Patients marked `DELETED` do not block creating a new patient with the same demographic details.

## Update concurrency

`PUT /api/patients/{pid}` must include the current patient `version` in the request body. If the version does not match the database value, the API returns HTTP `409 Conflict`.

Example update concurrency field:

```json
{
  "version": 0
}
```


## Patient notes API

Base path: `/api/patients/{pid}/notes`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/patients/{pid}/notes?page=0&size=10&sort=createdAt,desc` | List active notes for an active patient |
| `POST` | `/api/patients/{pid}/notes` | Create a note for an active patient |
| `PUT` | `/api/patients/{pid}/notes/{noteId}` | Update an active note belonging to the patient |

Supported note sort properties are `createdAt` and `updatedAt`. Unsupported properties return HTTP `400 Bad Request`. Normal list responses exclude notes marked `DELETED`.

### Create patient note request

```json
{
  "noteText": "Patient prefers morning contact."
}
```

### Update patient note request

```json
{
  "noteText": "Updated contact preference.",
  "version": 0
}
```

`noteText` is required, must not be whitespace-only, and is limited to 1000 characters. Update requires the current optimistic-locking `version`; a stale version returns HTTP `409 Conflict`. If the note does not exist or belongs to another patient, the API returns HTTP `404 Not Found`.

### Patient note response

```json
{
  "id": "2b8ad381-08ba-4b13-a2b7-1d861ef8dd8f",
  "noteText": "Patient prefers morning contact.",
  "recordStatus": "ACTIVE",
  "version": 0,
  "createdAt": "2026-12-14T10:15:30Z",
  "updatedAt": "2026-12-14T10:15:30Z"
}
```

Note lists use the same paginated response envelope as patient search.

## Error response

```json
{
  "timestamp": "2026-12-08T10:15:30Z",
  "status": 404,
  "error": "Not Found",
  "message": "Patient not found: P000001",
  "path": "/api/patients/P000001"
}
```
