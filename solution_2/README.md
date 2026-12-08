## ERD Master Patient Index

![Master Patient Index](./docs/ERD.png)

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
| identifier_type_code | VARCHAR(30) | No | Foreign Key to IDENTIFIER_TYPE(identifier_type_code) |
| identifier_value | VARCHAR(512) | No | Raw supplied value, for example `AntasenaWahyu@gmail.com` or `+62-819-0000-1234` |
| identifier_value_normalized | VARCHAR(512) | No | Normalized lookup value, for example `antasenawahyu@gmail.com` or `6281900001234` |
| source_system_code | VARCHAR(30) | No | Foreign Key to SOURCE_SYSTEM(source_system_code) |
| valid_from | DATE | Yes | Date from which the identifier is valid |
| valid_to | DATE | Yes | Null while the identifier remains valid |
| is_primary | BOOLEAN | No | Whether this is the patient's primary identifier of its type |
| created_at | TIMESTAMP | No | Record creation timestamp |
| updated_at | TIMESTAMP | No | Last modification timestamp |

It has the following constraints:
- UNIQUE(identifier_type_code, identifier_value_normalized, source_system_code)

It has the following indexes:
- idx_patient_identifier_patient (patient_id)

The unique constraint also serves as the identifier lookup index.

### 3. IDENTIFIER_TYPE

Defines the type of identifier, such as MRN, national ID, BPJS, insurance ID,
phone, or email.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| identifier_type_code | VARCHAR(30) | No | Primary Key |
| name | VARCHAR(100) | No | Human-readable name |
| description | VARCHAR(500) | Yes | Human-readable description |

### 4. SOURCE_SYSTEM

Defines the organization or system that issued or supplied an identifier,
such as a hospital, government institution, or insurance provider.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| source_system_code | VARCHAR(30) | No | Primary Key |
| name | VARCHAR(100) | No | Human-readable name |
| description | VARCHAR(500) | Yes | Human-readable description |

### 5. PATIENT_LINK

Links patients to other patients. It represents a positive match between two patients.

| Column | Data type | Nullable | Notes |
|---|---:|---:|---|
| patient_link_id | BIGINT | No | Primary Key; generated surrogate key |
| patient_id_1 | BIGINT | No | Foreign Key to PATIENT(patient_id); canonically lower patient ID |
| patient_id_2 | BIGINT | No | Foreign Key to PATIENT(patient_id); canonically higher patient ID |
| match_score | DECIMAL(4,3) | Yes | Matching confidence from 0.000 to 1.000; null for manual links without a calculated score |
| created_at | TIMESTAMP | No | Link creation timestamp |
| reviewed_at | TIMESTAMP | Yes | Timestamp of manual review, if reviewed |
| reviewed_by | VARCHAR(100) | Yes | External reviewer username or ID; user management is outside this model |

It has the following indexes:
- idx_patient_link_patient_1 (patient_id_1)
- idx_patient_link_patient_2 (patient_id_2)

It has the following constraints:
- CHECK(match_score BETWEEN 0 AND 1)
- UNIQUE(patient_id_1, patient_id_2)

## Matching Rule Logic

The matching logic is based on two measurements:

1. **Total weight**: the sum of weighted evidence from patient attributes after normalization.
2. **Exact-match count**: the number of logical attributes that match exactly after normalization.

The logical attributes are date of birth, name, phone, and email. Each logical
attribute can increase the exact-match count by at most one, so the count is
between 0 and 4. First name and last name are components of the single logical
name attribute.

Missing, null, or blank values never contribute weight and never increase the
exact-match count. Two missing values are not considered a match.

### Normalization Rules

Attributes are compared after normalization:

- Name: trim, lowercase, and collapse repeated whitespace
- Phone: remove all non-digit characters
- Email: trim and lowercase

### Field Weights

#### 1. Date of birth — maximum weight 30

Date-of-birth components are year, month, and day.

| Comparison result | Weight | Increases exact-match count? |
|---|---:|---|
| Complete date matches | 30 | Yes |
| Exactly two components match | 15 | No |
| Exactly one component matches | 10 | No |
| No components match, or either date is missing | 0 | No |

Partial date-of-birth scores are positive evidence only. Mismatched components
do not subtract weight in this simplified model.

#### 2. Name — maximum weight 40

First-name and last-name weights are additive.

| Comparison result | Weight | Increases exact-match count? |
|---|---:|---|
| Both first name and last name match | 40 | Yes |
| Only first name matches | 20 | No |
| Only last name matches | 20 | No |
| Neither component matches | 0 | No |

For this simplified model, the exact-match count for name increases only when
both first name and last name are present and match. A partial name match still
contributes weight but does not increase the count.

#### 3. Phone — maximum weight 15

| Comparison result | Weight | Increases exact-match count? |
|---|---:|---|
| Normalized phone values match | 15 | Yes |
| Values differ, or either value is missing | 0 | No |

#### 4. Email — maximum weight 15

| Comparison result | Weight | Increases exact-match count? |
|---|---:|---|
| Normalized email values match | 15 | Yes |
| Values differ, or either value is missing | 0 | No |

The maximum total weight is 100.

### Decision Rule

```
IF total_weight >= 85 AND exact_match_count >= 3 THEN RETURN "AUTO_MATCH"
ELSE IF total_weight >= 50 OR exact_match_count >= 2 THEN RETURN "REVIEW"
ELSE RETURN "NO_MATCH"
```

`AUTO_MATCH` means the records are accepted as the same patient. `REVIEW`
means the records are uncertain and require manual review. `NO_MATCH` means
the records are treated as different patients in this simplified model.

### Stored Match Score

The persisted `PATIENT_LINK.match_score` is the normalized form of the total
weight:

```
match_score = total_weight / 100
```

For example, a total weight of 85 is stored as `0.850`.

### Examples

| Matching evidence | Total weight | Exact-match count | Decision |
|---|---:|---:|---|
| Exact DOB + exact full name + exact phone | 85 | 3 | AUTO_MATCH |
| Exact DOB + exact full name + exact email | 85 | 3 | AUTO_MATCH |
| Exact DOB + exact full name + exact phone + exact email | 100 | 4 | AUTO_MATCH |
| One DOB component + exact full name + exact phone + exact email | 80 | 3 | REVIEW |
| Exact DOB + exact full name | 70 | 2 | REVIEW |
| Exact full name + exact phone + exact email | 70 | 3 | REVIEW |
| Exact phone + exact email | 30 | 2 | REVIEW |
| Exact full name only | 40 | 1 | NO_MATCH |
| Exact DOB only | 30 | 1 | NO_MATCH |
