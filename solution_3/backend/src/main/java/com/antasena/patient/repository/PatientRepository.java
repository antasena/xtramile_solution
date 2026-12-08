package com.antasena.patient.repository;

import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.RecordStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByPidIgnoreCaseAndRecordStatus(String pid, RecordStatus recordStatus);

    Page<Patient> findByRecordStatus(RecordStatus recordStatus, Pageable pageable);

    boolean existsByPidIgnoreCase(String pid);

    @Query("SELECT MAX(p.pid) FROM Patient p")
    String findMaxPid();

    @Query("""
            SELECT p
            FROM Patient p
            WHERE p.recordStatus = :recordStatus
              AND (
                   LOWER(p.firstName) LIKE LOWER(CONCAT(:prefix, '%'))
                OR LOWER(p.lastName) LIKE LOWER(CONCAT(:prefix, '%'))
              )
            """)
    Page<Patient> searchByNamePrefix(
            @Param("prefix") String prefix,
            @Param("recordStatus") RecordStatus recordStatus,
            Pageable pageable
    );
}
