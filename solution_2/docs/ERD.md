## ERD Patient Demographic

![Patient Demographic](./ERD.png)

### 1. PATIENT

PATIENT represents one patient record in the system. Multiple PATIENT rows
may represent the same real-world person and are connected using PATIENT_LINK.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| patient_id | BIGINT | No | Primary Key; generated surrogate key |
| first_name | VARCHAR(100) | No | Patient given name |
| last_name | VARCHAR(100) | Yes | Nullable to support patients with a single name |
| date_of_birth | DATE | Yes | May be unknown; used as one matching attribute |
| gender | VARCHAR(20) | Yes | Gender or administrative sex value |
| record_status | VARCHAR(20) | No | ACTIVE, DELETED, or MERGED |
| created_at | TIMESTAMP | No | Record creation timestamp |
| updated_at | TIMESTAMP | No | Last modification timestamp |

It has the following indexes:
- idx_patient_name (last_name, first_name)
- idx_patient_dob (date_of_birth)

### 2. PATIENT_IDENTIFIER

Links patients to their identifiers.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| patient_identifier_id | BIGINT | No | Primary Key; generated surrogate key |
| patient_id | BIGINT | No | Foreign Key to PATIENT(patient_id) |
| identifier_type_id | BIGINT | No | Foreign Key to IDENTIFIER_TYPE(identifier_type_id) |
| identifier_value | VARCHAR(255) | No | Raw supplied value, for example `AntasenaWahyu@gmail.com` or `+62-819-0000-1234` |
| identifier_value_normalized | VARCHAR(255) | No | Normalized lookup value, for example `antasenawahyu@gmail.com` or `6281900001234` |
| source_system_id | BIGINT | No | Foreign Key to SOURCE_SYSTEM(source_system_id) |
| valid_from | DATE | Yes | Date from which the identifier is valid |
| valid_to | DATE | Yes | Null while the identifier remains valid |
| is_primary | BOOLEAN | No | Whether this is the patient's primary identifier of its type |
| created_at | TIMESTAMP | No | Record creation timestamp |
| updated_at | TIMESTAMP | No | Last modification timestamp |

It has the following constraints:
- UNIQUE(identifier_type_id, identifier_value_normalized, source_system_id)

It has the following indexes:
- idx_patient_identifier_patient (patient_id)

The unique constraint also serves as the identifier lookup index.

### 3. IDENTIFIER_TYPE

Defines the type of identifier, such as MRN, national ID, BPJS, insurance ID,
phone, or email.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| identifier_type_id | BIGINT | No | Primary Key; generated surrogate key |
| name | VARCHAR(100) | No | Unique identifier type name or code |
| description | VARCHAR(500) | Yes | Human-readable description |
| regex_validator | VARCHAR(500) | Yes | Optional validation pattern for the raw identifier value |

It has the following constraints:
- UNIQUE(name)

### 4. SOURCE_SYSTEM

Defines the organization or system that issued or supplied an identifier,
such as a hospital, government institution, or insurance provider.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| source_system_id | BIGINT | No | Primary Key; generated surrogate key |
| name | VARCHAR(150) | No | Unique source system name |
| description | VARCHAR(500) | Yes | Human-readable description |

It has the following constraints:
- UNIQUE(name)

### 5. PATIENT_LINK

Links patients to other patients.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| patient_link_id | BIGINT | No | Primary Key; generated surrogate key |
| patient_id_1 | BIGINT | No | Foreign Key to PATIENT(patient_id); canonically lower patient ID |
| patient_id_2 | BIGINT | No | Foreign Key to PATIENT(patient_id); canonically higher patient ID |
| match_score | DECIMAL(4,3) | Yes | Matching confidence from 0.000 to 1.000; null for manual links without a calculated score |
| link_status | VARCHAR(30) | No | AUTO_MATCH, REVIEW, CONFIRMED, or NO_MATCH |
| created_at | TIMESTAMP | No | Link creation timestamp |
| reviewed_at | TIMESTAMP | Yes | Timestamp of manual review, if reviewed |
| reviewed_by | VARCHAR(100) | Yes | External reviewer username or ID; user management is outside this model |

It has the following indexes:
- idx_patient_link_patient_1 (patient_id_1)
- idx_patient_link_patient_2 (patient_id_2)
- idx_patient_link_status (link_status)

It has the following constraints:
- CHECK(match_score BETWEEN 0 AND 1)
- UNIQUE(patient_id_1, patient_id_2)
- CHECK(patient_id_1 < patient_id_2)
