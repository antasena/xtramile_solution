package com.antasena.patient.service;

import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.PatientNote;
import com.antasena.patient.domain.RecordStatus;
import com.antasena.patient.dto.PatientNoteRequest;
import com.antasena.patient.dto.PatientNoteResponse;
import com.antasena.patient.exception.PatientConflictException;
import com.antasena.patient.exception.PatientNoteNotFoundException;
import com.antasena.patient.exception.PatientNotFoundException;
import com.antasena.patient.repository.PatientNoteRepository;
import com.antasena.patient.repository.PatientRepository;
import java.util.UUID;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class PatientNoteService {

    private final PatientRepository patientRepository;
    private final PatientNoteRepository noteRepository;

    public PatientNoteService(PatientRepository patientRepository, PatientNoteRepository noteRepository) {
        this.patientRepository = patientRepository;
        this.noteRepository = noteRepository;
    }

    public Page<PatientNoteResponse> list(String pid, Pageable pageable) {
        Patient patient = findActivePatient(pid);
        return noteRepository.findByPatientIdAndRecordStatus(patient.getId(), RecordStatus.ACTIVE, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public PatientNoteResponse create(String pid, PatientNoteRequest request) {
        Patient patient = findActivePatient(pid);
        PatientNote note = new PatientNote(patient, normalizeNoteText(request.noteText()));
        return toResponse(noteRepository.saveAndFlush(note));
    }

    @Transactional
    public PatientNoteResponse update(String pid, UUID noteId, String noteText, Long expectedVersion) {
        Patient patient = findActivePatient(pid);
        PatientNote note = noteRepository.findByIdAndPatientIdAndRecordStatus(
                        noteId,
                        patient.getId(),
                        RecordStatus.ACTIVE
                )
                .orElseThrow(() -> new PatientNoteNotFoundException(noteId));

        if (expectedVersion == null || note.getVersion() != expectedVersion) {
            throw new PatientConflictException("Patient note has been modified by another transaction: " + noteId);
        }

        note.setNoteText(normalizeNoteText(noteText));
        try {
            return toResponse(noteRepository.saveAndFlush(note));
        } catch (OptimisticLockingFailureException ex) {
            throw new PatientConflictException("Patient note has been modified by another transaction: " + noteId);
        }
    }

    private Patient findActivePatient(String pid) {
        return patientRepository.findByPidIgnoreCaseAndRecordStatus(pid, RecordStatus.ACTIVE)
                .orElseThrow(() -> new PatientNotFoundException(pid));
    }

    private String normalizeNoteText(String noteText) {
        String normalized = StringUtils.trimWhitespace(noteText);
        if (!StringUtils.hasText(normalized)) {
            throw new IllegalArgumentException("noteText must not be blank");
        }
        return normalized;
    }

    private PatientNoteResponse toResponse(PatientNote note) {
        return new PatientNoteResponse(
                note.getId(),
                note.getNoteText(),
                note.getRecordStatus().name(),
                note.getVersion(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
