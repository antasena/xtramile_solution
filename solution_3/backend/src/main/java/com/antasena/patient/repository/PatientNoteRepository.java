package com.antasena.patient.repository;

import com.antasena.patient.domain.PatientNote;
import com.antasena.patient.domain.RecordStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientNoteRepository extends JpaRepository<PatientNote, UUID> {

    Page<PatientNote> findByPatientIdAndRecordStatus(UUID patientId, RecordStatus recordStatus, Pageable pageable);

    Optional<PatientNote> findByIdAndPatientIdAndRecordStatus(UUID id, UUID patientId, RecordStatus recordStatus);

    long countByPatientIdAndRecordStatus(UUID patientId, RecordStatus recordStatus);

    @Query("""
            SELECT n.patient.id AS patientId, COUNT(n.id) AS noteCount
            FROM PatientNote n
            WHERE n.patient.id IN :patientIds
              AND n.recordStatus = :recordStatus
            GROUP BY n.patient.id
            """)
    List<PatientNoteCount> countByPatientIdsAndRecordStatus(
            @Param("patientIds") Collection<UUID> patientIds,
            @Param("recordStatus") RecordStatus recordStatus
    );

    interface PatientNoteCount {
        UUID getPatientId();

        long getNoteCount();
    }
}
