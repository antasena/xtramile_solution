# Master Patient Index Case

This repository contains a simplified in-memory implementation of a Master Patient Index (MPI) system. It demonstrates patient registration across multiple source systems, identifier normalization, weighted patient matching, and positive links between matching patient records.

## Project Structure

```text
solution_2/
├── docs/
│   └── ERD.png
├── src/main/java/com/antasena/solution/
│   ├── domain/      # Patient, identifier, link, and master-data records
│   ├── service/     # In-memory patient, master-data, and matching services
│   ├── util/        # Normalization utilities
│   └── demo/        # Sample data loader and runnable demo application
├── pom.xml
└── README.md
```
The project intentionally uses in-memory storage. Persistent database access, update/delete lifecycle operations, merge workflows, and a manual review queue are outside the current scope.


## Requirements

- JDK 17 or newer
- Maven 3.8 or newer if using the Maven build command

Maven is optional because the project has no external runtime dependencies and can also be compiled directly with `javac`.

## How to Run

### Using Maven

```powershell
mvn compile
java -cp target/classes com.antasena.solution.demo.DemoApplication
```

### Using `javac` directly on Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sourceFiles = Get-ChildItem -Path src\main\java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -d out $sourceFiles
java -cp out com.antasena.solution.demo.DemoApplication
```

### Using `javac` directly on Linux, macOS, or Git Bash

```bash
mkdir -p out
javac --release 17 -d out $(find src/main/java -name "*.java")
java -cp out com.antasena.solution.demo.DemoApplication
```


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
| updated_at | TIMESTAMP | Yes | Last modification timestamp |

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
| updated_at | TIMESTAMP | Yes | Last modification timestamp |

It has the following constraints:
- UNIQUE(identifier_type_code, identifier_value_normalized, source_system_code)

It has the following indexes:
- idx_patient_identifier_patient (patient_id)

The unique constraint also serves as the identifier lookup index.

In the Java implementation, callers supply only the raw identifier value. `PatientService` derives `identifier_value_normalized` before applying the uniqueness rule, so callers cannot accidentally store inconsistent raw and normalized values. Phone values are normalized to digits only, email values are trimmed and lowercased, and other identifier types are currently normalized by trimming surrounding whitespace.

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
| created_at | TIMESTAMP | No | Link creation timestamp |
| reviewed_at | TIMESTAMP | Yes | Timestamp of manual review, if reviewed |
| reviewed_by | VARCHAR(100) | Yes | External reviewer username or ID; user management is outside this model |

It has the following indexes:
- idx_patient_link_patient_1 (patient_id_1)
- idx_patient_link_patient_2 (patient_id_2)

It has the following constraints:
- UNIQUE(patient_id_1, patient_id_2)
- CHECK (patient_id_1 != patient_id_2)


## Matching Rule Logic

The matching logic is based on two measurements:

1. **Total weight**: the sum of weighted evidence from patient attributes after normalization.
2. **Exact-match count**: the number of logical attributes that match exactly after normalization.

The logical attributes are date of birth, name, phone, and email. Each logical
attribute can increase the exact-match count by at most one, so the count is
between 0 and 4. First name and last name are components of the single logical
name attribute.

Missing, null, or blank values never contribute weight and never increase the exact-match count.
However, when both patients have no last name, they are consiedered single-name patients. Therefore the complete logical names can still match exactly if their normalized first names match.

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

For patients with separate first and last names, first-name and last-name weights are additive. A patient whose last name is missing or blank is treated as a single-name patient.

| Comparison result | Weight | Increases exact-match count? |
|---|---:|---|
| Both first name and last name match | 40 | Yes |
| Both patients have single names and their normalized single names match | 40 | Yes |
| Only first name matches | 20 | No |
| Only last name matches | 20 | No |
| Neither component matches | 0 | No |

The exact-match count for name increases only when the complete logical name
matches. For a two-part name, this requires both first name and last name to be
present and match. For a single-name patient, this requires both last names to
be missing or blank and both normalized first names to match. If exactly one
patient has a last name, the logical name is not an exact match even when the
first names match. Partial name matches contribute weight but do not increase
the count.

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

### Code Implementation

Above logic is implemented at [PatientMatchingService.java](src/main/java/com/antasena/solution/service/PatientMatchingService.java#L26-L74s)

### Examples

| Matching evidence | Total weight | Exact-match count | Decision |
|---|---:|---:|---|
| Exact DOB + exact full name + exact phone | 85 | 3 | AUTO_MATCH |
| Exact DOB + exact full name + exact email | 85 | 3 | AUTO_MATCH |
| Exact DOB + exact single name + exact phone | 85 | 3 | AUTO_MATCH |
| Exact DOB + exact full name + exact phone + exact email | 100 | 4 | AUTO_MATCH |
| One DOB component + exact full name + exact phone + exact email | 80 | 3 | REVIEW |
| Exact DOB + exact full name | 70 | 2 | REVIEW |
| Exact full name + exact phone + exact email | 70 | 3 | REVIEW |
| Exact phone + exact email | 30 | 2 | REVIEW |
| Exact full name only | 40 | 1 | NO_MATCH |
| Exact single name only | 40 | 1 | NO_MATCH |
| Exact DOB only | 30 | 1 | NO_MATCH |
