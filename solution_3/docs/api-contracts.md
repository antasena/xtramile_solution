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

The local H2 database is seeded with this demonstration account:

| Username | Password | Notes |
|---|---|---|
| `demo` | `Demo123!` | Local demo only; database stores a BCrypt hash |

## Endpoint authentication

Patient and state endpoints require the bearer token returned by login:

```http
Authorization: Bearer <accessToken>
```

Only `POST /api/auth/login` and the local H2 console are unauthenticated.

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
