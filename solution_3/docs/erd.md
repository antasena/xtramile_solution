# Entity Relationship Diagram

```mermaid
erDiagram
    PATIENT ||--|| PATIENT_ADDRESS : "has one"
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

    STATE_LOOKUP {
        VARCHAR code PK
        VARCHAR name
    }

    APP_USER {
        UUID id PK
        VARCHAR username "unique login name"
        VARCHAR password_hash "BCrypt password hash"
        BOOLEAN enabled
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
```

## Keys and indexes

| Entity | Field | Purpose |
|---|---|---|
| `PATIENT` | `id` | UUID surrogate primary key |
| `PATIENT` | `pid` | Unique business identifier exposed through the API |
| `PATIENT` | `(record_status, last_name)` | `idx_patient_active_last_name`; supports active-patient last-name search |
| `PATIENT` | `(record_status, first_name)` | `idx_patient_active_first_name`; supports active-patient first-name search |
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

Sequence values are unique but not guaranteed to be gapless because rolled-back transactions can consume values.

## Patient name-search indexes

```sql
CREATE INDEX idx_patient_active_last_name
    ON patient (record_status, last_name);

CREATE INDEX idx_patient_active_first_name
    ON patient (record_status, first_name);

CREATE INDEX idx_patient_active_name_sort
    ON patient (record_status, last_name, first_name);

CREATE INDEX idx_patient_identity_lookup
    ON patient (record_status, last_name_key, first_name_key, date_of_birth);
```

The first three indexes support active-patient filtering, name-prefix searches, and name sorting. The identity lookup index supports duplicate validation using exact predicates against lowercase key columns, avoiding non-indexable `LOWER(column)` expressions. Standard B-tree indexes are effective for prefix predicates such as `LIKE 'smith%'` but generally not for contains predicates such as `LIKE '%smith%'`. PostgreSQL trigram indexes should be evaluated if production requires high-volume contains search.

The table is named `APP_USER` rather than `USER` because `USER` is a reserved or special keyword in several relational databases, including H2.

## Demo user seed data

| Username | Password for local demo | Stored value |
|---|---|---|
| `demo` | `Demo123!` | BCrypt password hash |

The plaintext password is never stored. It is shown only as local demonstration credential documentation.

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
