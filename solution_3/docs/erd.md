# Entity Relationship Diagram

```mermaid
erDiagram
    PATIENT ||--|| PATIENT_ADDRESS : "has one"
    PATIENT ||--o{ PATIENT_NOTE : "has many"
    STATE_LOOKUP ||--o{ PATIENT_ADDRESS : "classifies"

    PATIENT {
        UUID id PK
        VARCHAR pid "unique business key"
        VARCHAR first_name
        VARCHAR first_name_key "lowercase lookup key"
        VARCHAR last_name
        VARCHAR last_name_key "lowercase lookup key"
        DATE date_of_birth
        VARCHAR gender
        VARCHAR phone_number "Australian national or +61 format"
        VARCHAR record_status "ACTIVE or DELETED"
        BIGINT version "optimistic locking"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    PATIENT_ADDRESS {
        UUID id PK
        UUID patient_id "FK, unique"
        VARCHAR address_line
        VARCHAR suburb
        VARCHAR state_code FK
        VARCHAR postcode
        BIGINT version "optimistic locking"
    }

    PATIENT_NOTE {
        UUID id PK
        UUID patient_id FK
        VARCHAR note_text "maximum 1000 characters"
        VARCHAR record_status "ACTIVE or DELETED"
        BIGINT version "optimistic locking"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    STATE_LOOKUP {
        VARCHAR code PK
        VARCHAR name
    }

    APP_USER {
        UUID id PK
        VARCHAR username "unique login name"
        VARCHAR password_hash "BCrypt password hash"
        BOOLEAN enabled
        VARCHAR role "USER or INTERNAL"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
```

## Keys and indexes

| Entity | Field | Purpose |
|---|---|---|
| `PATIENT` | `id` | UUID surrogate primary key |
| `PATIENT` | `pid` | Unique business identifier exposed through the API |
| `PATIENT` | `(record_status, last_name_key)` | `idx_patient_active_last_name_key`; supports active-patient last-name prefix search |
| `PATIENT` | `(record_status, first_name_key)` | `idx_patient_active_first_name_key`; supports active-patient first-name prefix search |
| `PATIENT` | `(record_status, last_name, first_name)` | `idx_patient_active_name_sort`; supports common list sorting |
| `PATIENT` | `(record_status, last_name_key, first_name_key, date_of_birth)` | `idx_patient_identity_lookup`; supports indexed duplicate-patient validation |
| `PATIENT_ADDRESS` | `id` | UUID surrogate primary key |
| `PATIENT_ADDRESS` | `patient_id` | Unique foreign key enforcing one address per patient |
| `PATIENT_ADDRESS` | `state_code` | Foreign key to the state lookup table |
| `STATE_LOOKUP` | `code` | Primary key using values such as `NSW`, `VIC`, and `QLD` |
| `APP_USER` | `id` | UUID surrogate primary key |
| `APP_USER` | `username` | Unique login identifier |

## Database sequences

| Sequence | Purpose |
|---|---|
| `patient_pid_seq` | Allocates numeric values for public patient identifiers such as `P000001`; sequence allocation is atomic and concurrency-safe |

Sequence values are unique but not guaranteed to be gapless because rolled-back transactions can consume values. Sequence retrieval is database-specific and configured per Spring profile: H2 uses `VALUES NEXT VALUE FOR patient_pid_seq`, while the PostgreSQL profile uses `SELECT nextval('patient_pid_seq')`. Liquibase owns creation of the sequence and the rest of the schema; Hibernate runs in validation mode.

## Normalized patient-name lookup keys

`first_name_key` and `last_name_key` are lookup keys, not encryption or security keys. Each key is a trimmed lowercase copy of its display column:

| Display value | Lookup key |
|---|---|
| `Jane` | `jane` |
| `Smith` | `smith` |

The original `first_name` and `last_name` columns preserve user-entered capitalization for display and sorting. The key columns support indexed, case-insensitive comparisons using direct predicates such as `last_name_key = 'smith'` and `last_name_key LIKE 'smi%'`.

Without key columns, queries would need predicates such as `LOWER(last_name) = 'smith'` or `LOWER(last_name) LIKE 'smi%'`. Applying `LOWER()` to the indexed column generally prevents a normal B-tree index on `last_name` from being used efficiently. Explicit key columns avoid that problem and remain portable across H2 and common relational databases.

The application synchronizes the key columns when patient names are assigned and during JPA persist/update callbacks. This is deliberate denormalization: it costs additional storage and depends on application synchronization, but avoids database-specific expression indexes, generated columns, and collation behavior.

## Patient name-search indexes

```sql
CREATE INDEX idx_patient_active_last_name_key
    ON patient (record_status, last_name_key);

CREATE INDEX idx_patient_active_first_name_key
    ON patient (record_status, first_name_key);

CREATE INDEX idx_patient_active_name_sort
    ON patient (record_status, last_name, first_name);

CREATE INDEX idx_patient_identity_lookup
    ON patient (record_status, last_name_key, first_name_key, date_of_birth);
```

The key-column indexes support active-patient filtering and case-insensitive first/last-name prefix search. The name-sort index intentionally uses the original display columns because sorting should use the stored patient names. The identity lookup index supports duplicate validation using exact predicates against lowercase key columns.

The search query checks first-name and last-name prefixes with an `OR` predicate. Using normalized key columns makes those predicates index-compatible, although databases may vary in how effectively they combine two separate indexed `OR` branches in one query. If production data volumes make this significant, database-specific query plans, a union-based query, expression indexes, or trigram indexes should be evaluated. Standard B-tree indexes are effective for prefix predicates such as `LIKE 'smith%'` but generally not for contains predicates such as `LIKE '%smith%'`.

The table is named `APP_USER` rather than `USER` because `USER` is a reserved or special keyword in several relational databases, including H2.


## Patient notes and N+1 handling

Patient notes are deliberately modeled as a one-to-many lazy relationship. Patient list queries use an EntityGraph for the one-to-one address/state relationships because those joins do not multiply parent rows. Notes are different: the patient grid does not iterate `patient.getNotes().size()` because doing so can execute one additional query per patient row. It also avoids a collection `JOIN FETCH` because collection row multiplication interferes with correct SQL pagination.

Instead, patient-list responses obtain active-note counts with one aggregate query for the patient IDs on the current page:

```sql
SELECT n.patient_id, COUNT(n.id)
FROM patient_note n
WHERE n.patient_id IN (:patientIds)
  AND n.record_status = 'ACTIVE'
GROUP BY n.patient_id
```

Patients without notes simply have no aggregate row and are mapped to a count of zero. Seed data includes active notes and one deleted note so active-only filtering is visible.

## Demo user seed data

| Username | Password for local demo | Role | Stored value |
|---|---|---|---|
| `demo` | `Demo123!` | `USER` | BCrypt password hash |
| `internal` | `Internal123!` | `INTERNAL` | BCrypt password hash |

The plaintext password is never stored. It is shown only as local demonstration credential documentation.

## Patient seed data

The demo database initialization seeds 50 active sample patients with public identifiers `P000001` through `P000050`. The seed rows exercise pagination, sorting, long-text wrapping, Australian states/postcodes, and case-insensitive normalized-name search. The sequence starts at 51 so newly created patients begin at `P000051`.

Seed statements use portable `INSERT ... SELECT ... WHERE NOT EXISTS` syntax rather than H2-specific `MERGE` syntax. This makes the same script compatible with H2 and PostgreSQL and prevents duplicate rows when initialization runs again. Existing rows are not overwritten, which is safer for a persistent PostgreSQL database where demo rows may have been edited.

## State lookup seed data

| Code | Name |
|---|---|
| `NSW` | New South Wales |
| `VIC` | Victoria |
| `QLD` | Queensland |
| `SA` | South Australia |
| `WA` | Western Australia |
| `TAS` | Tasmania |
| `NT` | Northern Territory |
| `ACT` | Australian Capital Territory |
