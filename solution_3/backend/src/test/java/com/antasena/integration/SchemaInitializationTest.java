package com.antasena.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.antasena.patient.domain.PatientAddress;
import com.antasena.patient.domain.Gender;
import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.State;
import jakarta.persistence.EntityManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.sql.DataSource;

@SpringBootTest
class SchemaInitializationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    @Test
    void seedsAustralianStates() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM state_lookup", Integer.class);

        assertThat(count).isEqualTo(8);
    }

    @Test
    void seedsFiftyActiveSamplePatients() {
        Integer activeCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM patient WHERE record_status = 'ACTIVE'",
                Integer.class
        );
        Integer maxPidNumber = jdbcTemplate.queryForObject(
                "SELECT MAX(CAST(SUBSTRING(pid, 2) AS INT)) FROM patient WHERE record_status = 'ACTIVE'",
                Integer.class
        );

        assertThat(activeCount).isEqualTo(50);
        assertThat(maxPidNumber).isEqualTo(50);
    }

    @Test
    void seedsDemoUserWithPasswordHash() {
        String passwordHash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM app_user WHERE username = 'demo'",
                String.class
        );

        assertThat(passwordHash).startsWith("$2a$10$");
        assertThat(passwordHash).isNotEqualTo("Demo123!");
        assertThat(new BCryptPasswordEncoder().matches("Demo123!", passwordHash)).isTrue();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT role FROM app_user WHERE username = 'demo'",
                String.class
        )).isEqualTo("USER");
    }

    @Test
    void seedsInternalUserWithInternalRole() {
        String passwordHash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM app_user WHERE username = 'internal'",
                String.class
        );
        String role = jdbcTemplate.queryForObject(
                "SELECT role FROM app_user WHERE username = 'internal'",
                String.class
        );

        assertThat(new BCryptPasswordEncoder().matches("Internal123!", passwordHash)).isTrue();
        assertThat(role).isEqualTo("INTERNAL");
    }

    @Test
    void seedInitializationCanRunRepeatedlyWithoutDuplicatingRows() throws SQLException {
        Integer stateCountBefore = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM state_lookup", Integer.class);
        Integer patientCountBefore = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM patient", Integer.class);
        Integer addressCountBefore = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM patient_address", Integer.class);
        Integer userCountBefore = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM app_user", Integer.class);
        Integer noteCountBefore = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM patient_note", Integer.class);

        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("data.sql"));
        }

        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM state_lookup", Integer.class))
                .isEqualTo(stateCountBefore);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM patient", Integer.class))
                .isEqualTo(patientCountBefore);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM patient_address", Integer.class))
                .isEqualTo(addressCountBefore);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM app_user", Integer.class))
                .isEqualTo(userCountBefore);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM patient_note", Integer.class))
                .isEqualTo(noteCountBefore);
    }

    @Test
    @Transactional
    void persistsPatientWithAddressAndGeneratedValues() {
        State state = entityManager.find(State.class, "NSW");
        Patient patient = new Patient(
                "P000901",
                "Jane",
                "Smith",
                LocalDate.of(1985, 4, 12),
                Gender.FEMALE,
                "0412345678"
        );
        PatientAddress address = new PatientAddress("12 Example Street", "Sydney", state, "2000");
        patient.setAddress(address);

        entityManager.persist(patient);
        entityManager.flush();

        assertThat(patient.getId()).isNotNull();
        assertThat(patient.getCreatedAt()).isNotNull();
        assertThat(patient.getUpdatedAt()).isNotNull();
        assertThat(address.getId()).isNotNull();
        assertThat(address.getPatient()).isSameAs(patient);
        assertThat(address.getState().getCode()).isEqualTo("NSW");
        assertThat(patient.getVersion()).isZero();
        assertThat(address.getVersion()).isZero();

        patient.setFirstName("Janet");
        entityManager.flush();

        assertThat(patient.getVersion()).isEqualTo(1);

        address.setSuburb("Parramatta");
        entityManager.flush();

        assertThat(address.getVersion()).isEqualTo(1);
    }


    @Test
    void seedsPatientNotesWithActiveOnlyDemoData() {
        Integer activeCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM patient_note
                WHERE record_status = 'ACTIVE'
                  AND id IN (
                      UUID '00000000-0000-4000-a000-000000000001',
                      UUID '00000000-0000-4000-a000-000000000002',
                      UUID '00000000-0000-4000-a000-000000000003',
                      UUID '00000000-0000-4000-a000-000000000005'
                  )
                """,
                Integer.class
        );
        Integer deletedCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM patient_note
                WHERE record_status = 'DELETED'
                  AND id = UUID '00000000-0000-4000-a000-000000000004'
                """,
                Integer.class
        );

        assertThat(activeCount).isEqualTo(4);
        assertThat(deletedCount).isEqualTo(1);
    }

    @Test
    void createsPatientNoteSchemaAndIndex() {
        Integer tableCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_NAME = 'PATIENT_NOTE'
                """,
                Integer.class
        );
        Integer indexCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM INFORMATION_SCHEMA.INDEXES
                WHERE TABLE_NAME = 'PATIENT_NOTE'
                  AND INDEX_NAME = 'IDX_PATIENT_NOTE_ACTIVE_PATIENT_CREATED'
                """,
                Integer.class
        );

        assertThat(tableCount).isEqualTo(1);
        assertThat(indexCount).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM patient_note", Integer.class))
                .isGreaterThanOrEqualTo(5);
    }

    @Test
    void duplicateLookupUsesIdentityIndex() {
        String plan = jdbcTemplate.queryForObject(
                """
                EXPLAIN PLAN FOR
                SELECT COUNT(*)
                FROM patient
                WHERE record_status = 'ACTIVE'
                  AND last_name_key = 'smith'
                  AND first_name_key = 'jane'
                  AND date_of_birth = DATE '1985-04-12'
                """,
                String.class
        );

        assertThat(plan).containsIgnoringCase("idx_patient_identity_lookup");
    }

    @Test
    void patientNamePrefixLookupsUseKeyIndexes() {
        String firstNamePlan = jdbcTemplate.queryForObject(
                """
                EXPLAIN PLAN FOR
                SELECT *
                FROM patient
                WHERE record_status = 'ACTIVE'
                  AND first_name_key LIKE 'smi%'
                """,
                String.class
        );
        String lastNamePlan = jdbcTemplate.queryForObject(
                """
                EXPLAIN PLAN FOR
                SELECT *
                FROM patient
                WHERE record_status = 'ACTIVE'
                  AND last_name_key LIKE 'smi%'
                """,
                String.class
        );

        assertThat(firstNamePlan).containsIgnoringCase("idx_patient_active_first_name_key");
        assertThat(firstNamePlan).containsIgnoringCase("FIRST_NAME_KEY >= 'smi'");
        assertThat(lastNamePlan).containsIgnoringCase("idx_patient_active_last_name_key");
        assertThat(lastNamePlan).containsIgnoringCase("LAST_NAME_KEY >= 'smi'");
    }

    @Test
    void createsPatientPidSequence() {
        Long first = jdbcTemplate.queryForObject("VALUES NEXT VALUE FOR patient_pid_seq", Long.class);
        Long second = jdbcTemplate.queryForObject("VALUES NEXT VALUE FOR patient_pid_seq", Long.class);

        assertThat(second).isEqualTo(first + 1);
    }

    @Test
    void createsPatientNameSearchIndexes() {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM INFORMATION_SCHEMA.INDEXES
                WHERE TABLE_NAME = 'PATIENT'
                  AND INDEX_NAME IN (
                      'IDX_PATIENT_ACTIVE_LAST_NAME_KEY',
                      'IDX_PATIENT_ACTIVE_FIRST_NAME_KEY',
                      'IDX_PATIENT_ACTIVE_NAME_SORT',
                      'IDX_PATIENT_IDENTITY_LOOKUP'
                  )
                """,
                Integer.class
        );

        assertThat(count).isEqualTo(4);
    }
}
