# Technical Requirements

## Application

Patient Record System web application with authenticated CRUD operations.

## Technology stack

- Java 17+
- Spring Boot 3.x
- Spring Data JPA
- Spring REST API
- Maven
- H2 local database
- Angular
- Server-side pagination, sorting, and search

## Patient fields

- PID — unique patient identity
- First name
- Last name
- Date of birth
- Gender
- Phone number
- Australian address
  - Address
  - Suburb
  - State
  - Postcode

## Required features

- Grid displaying patient data
- Create patient
- Update patient
- Delete patient
- Search by PID or patient name
- Server-side pagination
- Server-side sorting
- User login using populated demonstration credentials

## Additional design decisions

- Database patient identifiers use UUID values
- Public patient identifiers (`PID`) are generated using a database sequence for atomic, concurrency-safe allocation
- PID prefix and digit width are configurable through application configuration; the same configuration drives generation and search-format detection
- `record_status` supports `ACTIVE` and `DELETED`
- Delete is implemented as a soft delete
- Deleted patients are excluded from normal patient queries
- Australian states and territories are stored in a lookup table
- Patient-name search uses case-insensitive prefix matching
- Patient-name indexes are explicitly created because name search is expected to be heavily used
- Duplicate validation uses normalized lowercase name-key columns and a composite B-tree index, so validation performs an indexed exact lookup rather than scanning patients through `LOWER(column)` expressions; update operations skip the lookup when first name, last name, and date of birth are unchanged
- Patient and patient-address updates use database-backed optimistic locking through JPA `@Version` columns
- The database version value is incremented automatically whenever the corresponding row is updated
- Concurrent update conflicts must be detected and reported as update conflicts; the REST API should return HTTP `409 Conflict` when the API layer is implemented
- System users can log in using a username and password
- Protected API endpoints use JWT bearer tokens; login and the local H2 console are the only unauthenticated backend endpoints
- JWT signing keys are generated at application startup for the local demo, so issued tokens are invalidated by application restart
- User passwords are stored only as BCrypt password hashes, never as plaintext
- Demo user data is populated in the local H2 database

## Validation

- Required patient demographic fields must be present
- Date of birth must use ISO format `yyyy-MM-dd` and must be in the past; invalid formats return a validation message identifying the required format
- Gender must be one of the supported values
- Phone number must be a valid Australian number in either national format, such as `0412345678` or `0212345678`, or international format, such as `+61412345678`; spaces and punctuation are not accepted
- State must reference the state lookup table
- Postcode must contain exactly four digits
- Duplicate active patients are rejected when trimmed first name, last name, and date of birth match another active patient case-insensitively; the API returns HTTP `409 Conflict`

## Frontend behavior

- Patient grid data is server-side paginated and sorted
- Sortable grid columns are PID, patient name, and date of birth; name sorting uses last name followed by first name
- Users can select page sizes of 5, 10, 20, or 50 rows and can jump directly to a valid page number
- Patient names are displayed as first name followed by last name
- Dates are displayed in the Australian numeric format `dd/MM/yyyy`
- Angular locale data is registered for `en-AU`
- Australian phone numbers are displayed in their stored national or `+61` format without additional spacing
- Addresses are displayed in compressed Australian format, for example `1 Example Street, Sydney NSW 2000`
- Long names and addresses wrap within the grid; row actions remain pinned during horizontal scrolling
- The patient form performs client-side validation, while backend validation remains authoritative

## Testing requirements

- Unit tests for the service layer
- Tests for the REST API layer
- H2-backed repository integration tests
- Frontend component tests for authentication, grid behavior, patient form behavior, and delete confirmation

## Patient PID configuration

The public PID format is configured in `application.yml`:

```yaml
patient:
  pid:
    prefix: P
    digits: 6
```

With these defaults, generated identifiers have the form `P000001`. Configuration changes affect both PID generation and PID search-pattern detection, preventing inconsistent behavior.
