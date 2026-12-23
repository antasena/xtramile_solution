# Technical Requirements

## Application

Patient Record System web application with authenticated CRUD operations.

## Technology stack

- Java 17+
- Spring Boot 3.x
- Spring Data JPA
- Spring REST API
- Maven
- H2 local database by default
- PostgreSQL through the optional `postgres` Spring profile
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
- Sequence-value retrieval is database-specific SQL and is configured per Spring profile: H2 uses `VALUES NEXT VALUE FOR patient_pid_seq`, while the PostgreSQL profile uses `SELECT nextval('patient_pid_seq')`
- PID prefix and digit width are configurable through application configuration; the same configuration drives generation and search-format detection
- `record_status` supports `ACTIVE` and `DELETED`
- Delete is implemented as a soft delete
- Deleted patients are excluded from normal patient queries
- Australian states and territories are stored in a lookup table
- Patient-name search uses case-insensitive prefix matching; SQL wildcard characters entered by users are treated as literal search text
- Patient-name indexes are explicitly created because name search is expected to be heavily used
- Patient names are stored twice for different purposes: display columns preserve the entered capitalization, while normalized lowercase lookup-key columns support indexed case-insensitive comparisons
- Patient-name search and duplicate validation query the normalized lookup-key columns rather than applying `LOWER()` to indexed display columns
- Duplicate validation uses the normalized lowercase name-key columns and a composite B-tree index, so validation performs an indexed exact lookup rather than scanning patients; update operations skip the lookup when first name, last name, and date of birth are unchanged
- Patient and patient-address updates use database-backed optimistic locking through JPA `@Version` columns
- The database version value is incremented automatically whenever the corresponding row is updated
- Concurrent update conflicts must be detected and reported as update conflicts; the REST API should return HTTP `409 Conflict` when the API layer is implemented
- System users can log in using a username and password
- Protected API endpoints use JWT bearer tokens; login, public actuator health/info endpoints, and the default-profile local H2 console are the only unauthenticated backend endpoints
- Users have a role stored in the database; the current roles are `USER` for ordinary application access and `INTERNAL` for restricted actuator observability
- JWTs contain a role claim that Spring Security converts into a role-based authority
- JWT signing keys are generated at application startup for the local demo, so issued tokens are invalidated by application restart
- User passwords are stored only as BCrypt password hashes, never as plaintext
- Demo user data is populated in the configured demo database
- Demo database initialization uses portable `INSERT ... SELECT ... WHERE NOT EXISTS` statements rather than H2-specific `MERGE` syntax, so the same seed script is compatible with H2 and PostgreSQL and can run repeatedly without duplicating rows
- Seed initialization is insert-only for existing keys; it does not overwrite rows that users may have changed in a persistent database
- The PostgreSQL profile reads connection details from environment variables, disables the H2 console, and leaves data in place across application restarts
- Liquibase owns the complete database schema, including existing tables, constraints, indexes, the PID sequence, and `patient_note`; Hibernate runs with `ddl-auto: validate` so schema drift fails startup instead of being silently altered
- Patient notes use their own `record_status` lifecycle and optimistic-locking version; normal note queries return active notes only
- Patient-list repository queries use an EntityGraph for the one-to-one address/state relationships because those joins do not multiply parent rows; patient-list responses separately include active-note counts obtained through one bulk aggregate query for the page rather than lazy-loading each patient's note collection. This avoids N+1 query patterns without using collection fetch joins that would interfere with database pagination
- Service-boundary logging is implemented with Spring AOP. Logs contain service method names, execution time, success/failure, and exception types, but intentionally do not include method arguments, note text, or patient demographic payloads
- Spring Boot Actuator is enabled for operational observability. `/actuator/health` and `/actuator/info` are public, while all other actuator endpoints require the `INTERNAL` role. Health details/components use `when-authorized`, so anonymous and ordinary users receive only aggregate status while internal users can inspect database and disk-space components. Detailed metrics expose disk capacity/free space and Hikari database-pool usage

### Normalized patient-name lookup keys

`first_name_key` and `last_name_key` are normalized lookup keys, not encryption or security keys. They contain trimmed lowercase copies of `first_name` and `last_name`; for example, display value `Jane` has lookup key `jane`.

The display columns preserve the capitalization entered by the user. The key columns exist so case-insensitive duplicate validation and prefix search can use direct predicates such as `last_name_key = 'smith'` or `last_name_key LIKE 'smi%'`. Those predicates are compatible with ordinary B-tree indexes. By contrast, predicates such as `LOWER(last_name) = 'smith'` apply a function to the indexed column and generally prevent a standard index from being used efficiently.

The entity synchronizes the key columns when names are assigned and during JPA persist/update callbacks. This denormalization costs a small amount of additional storage and makes application synchronization necessary. Expression indexes, database-generated columns, and case-insensitive collations are alternatives, but explicit key columns were chosen because they are portable, easy to inspect, and work consistently in the local H2 database.


## Patient notes

- Each active patient can have multiple notes
- Notes are text-only and limited to 1000 characters
- Note list responses are pageable and support only `createdAt` and `updatedAt` sorting
- Note creation and update trim surrounding whitespace; blank or whitespace-only text is invalid
- Note update requires the current optimistic-locking version and returns HTTP `409 Conflict` for a stale version
- A note update must reference a note belonging to the patient in the nested URL; mismatches return HTTP `404`
- Deleted notes are retained with `record_status = DELETED` but excluded from normal list and count queries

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
- The default patient-grid and API sort is PID ascending
- Sortable grid columns are PID, patient name, and date of birth; name sorting uses last name followed by first name when the name column is selected
- Patient API sorting is restricted to the supported properties `pid`, `firstName`, `lastName`, and `dateOfBirth`; unsupported properties return HTTP `400`
- Users can select page sizes of 5, 10, 20, or 50 rows and can jump directly to a valid page number
- Patient names are displayed as first name followed by last name
- Dates are displayed in the Australian numeric format `dd/MM/yyyy`
- Angular locale data is registered for `en-AU`
- Australian phone numbers are displayed in their stored national or `+61` format without additional spacing
- Addresses are displayed in compressed Australian format, for example `1 Example Street, Sydney NSW 2000`
- Long names and addresses wrap within the grid; row actions remain pinned during horizontal scrolling
- The patient form performs client-side validation, while backend validation remains authoritative
- Whitespace-only text input is rejected client-side, and maximum-length validation feedback is displayed for constrained text fields
- If an existing patient cannot be loaded for editing, the form is replaced with a load-failure state and retry action rather than submitting a blank form
- Stale overlapping patient-grid responses are ignored so older searches cannot overwrite newer results

## Testing requirements

- Unit tests for the service layer
- Tests for the REST API layer
- H2-backed repository integration tests
- Repeated database-seed initialization must remain idempotent
- Liquibase schema creation and Hibernate validation tests
- Patient-note service and REST API tests, including stale-version conflicts
- Privacy-focused AOP logging tests
- Actuator integration tests for public health/info behavior, internal-only endpoints, health details, disk metrics, and database-connection metrics
- Frontend component tests for authentication, grid behavior, patient form behavior, and delete confirmation

## Patient PID configuration

The public PID format is configured in `application.yml`:

```yaml
patient:
  pid:
    prefix: P
    digits: 6
    next-value-query: VALUES NEXT VALUE FOR patient_pid_seq
```

With these defaults, generated identifiers have the form `P000001`. Configuration changes affect both PID generation and PID search-pattern detection, preventing inconsistent behavior.

The PostgreSQL profile overrides only the database-specific sequence query:

```yaml
patient:
  pid:
    next-value-query: "SELECT nextval('patient_pid_seq')"
```
