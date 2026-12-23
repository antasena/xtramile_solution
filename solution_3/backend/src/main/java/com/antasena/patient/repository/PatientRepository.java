package com.antasena.patient.repository;

import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.PatientNameNormalizer;
import com.antasena.patient.domain.RecordStatus;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    @EntityGraph(attributePaths = {"address", "address.state"})
    Optional<Patient> findByPidIgnoreCaseAndRecordStatus(String pid, RecordStatus recordStatus);

    @EntityGraph(attributePaths = {"address", "address.state"})
    Page<Patient> findByRecordStatus(RecordStatus recordStatus, Pageable pageable);

    boolean existsByPidIgnoreCase(String pid);

    boolean existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatus(
            String firstNameKey,
            String lastNameKey,
            LocalDate dateOfBirth,
            RecordStatus recordStatus
    );

    boolean existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatusAndIdNot(
            String firstNameKey,
            String lastNameKey,
            LocalDate dateOfBirth,
            RecordStatus recordStatus,
            UUID id
    );

    default Page<Patient> searchByNamePrefix(String prefix, RecordStatus recordStatus, Pageable pageable) {
        return searchByNamePattern(toPrefixPattern(prefix), recordStatus, pageable);
    }

    @EntityGraph(attributePaths = {"address", "address.state"})
    @Query("""
            SELECT p
            FROM Patient p
            WHERE p.recordStatus = :recordStatus
              AND (
                   p.firstNameKey LIKE :pattern ESCAPE '!'
                OR p.lastNameKey LIKE :pattern ESCAPE '!'
              )
            """)
    Page<Patient> searchByNamePattern(
            @Param("pattern") String pattern,
            @Param("recordStatus") RecordStatus recordStatus,
            Pageable pageable
    );

    private static String toPrefixPattern(String prefix) {
        return PatientNameNormalizer.normalize(prefix)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_")
                + "%";
    }
}
