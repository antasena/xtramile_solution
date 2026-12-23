package com.antasena.patient.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.antasena.patient.domain.Gender;
import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.PatientNote;
import com.antasena.patient.domain.RecordStatus;
import com.antasena.patient.dto.PatientNoteRequest;
import com.antasena.patient.dto.PatientNoteResponse;
import com.antasena.patient.exception.PatientConflictException;
import com.antasena.patient.exception.PatientNoteNotFoundException;
import com.antasena.patient.repository.PatientNoteRepository;
import com.antasena.patient.repository.PatientRepository;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class PatientNoteServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientNoteRepository noteRepository;

    private PatientNoteService service;

    @BeforeEach
    void setUp() {
        service = new PatientNoteService(patientRepository, noteRepository);
    }

    @Test
    void createsNoteWithTrimmedText() {
        Patient patient = patient();
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(noteRepository.saveAndFlush(any(PatientNote.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientNoteResponse response = service.create("P000001", new PatientNoteRequest("  Patient prefers mornings.  "));

        assertThat(response.noteText()).isEqualTo("Patient prefers mornings.");
        assertThat(response.recordStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void rejectsWhitespaceOnlyNoteText() {
        Patient patient = patient();
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));

        assertThatThrownBy(() -> service.create("P000001", new PatientNoteRequest("   ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("noteText must not be blank");
        verify(noteRepository, never()).saveAndFlush(any());
    }

    @Test
    void returnsOnlyActiveNotesPage() {
        Patient patient = patient();
        PatientNote note = new PatientNote(patient, "Active note");
        Pageable pageable = PageRequest.of(0, 10);
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(noteRepository.findByPatientIdAndRecordStatus(patient.getId(), RecordStatus.ACTIVE, pageable))
                .thenReturn(new PageImpl<>(List.of(note), pageable, 1));

        Page<PatientNoteResponse> result = service.list("P000001", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).noteText()).isEqualTo("Active note");
    }

    @Test
    void updatesNoteWhenVersionMatches() throws Exception {
        Patient patient = patient();
        PatientNote note = new PatientNote(patient, "Before");
        setVersion(note, 0);
        UUID noteId = UUID.randomUUID();
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(noteRepository.findByIdAndPatientIdAndRecordStatus(noteId, patient.getId(), RecordStatus.ACTIVE))
                .thenReturn(Optional.of(note));
        when(noteRepository.saveAndFlush(note)).thenReturn(note);

        PatientNoteResponse response = service.update("P000001", noteId, "  After  ", 0L);

        assertThat(response.noteText()).isEqualTo("After");
        verify(noteRepository).saveAndFlush(note);
    }

    @Test
    void rejectsStaleNoteVersion() throws Exception {
        Patient patient = patient();
        PatientNote note = new PatientNote(patient, "Before");
        setVersion(note, 1);
        UUID noteId = UUID.randomUUID();
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(noteRepository.findByIdAndPatientIdAndRecordStatus(noteId, patient.getId(), RecordStatus.ACTIVE))
                .thenReturn(Optional.of(note));

        assertThatThrownBy(() -> service.update("P000001", noteId, "After", 0L))
                .isInstanceOf(PatientConflictException.class);
        verify(noteRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsNoteThatDoesNotBelongToPatient() {
        Patient patient = patient();
        UUID noteId = UUID.randomUUID();
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(noteRepository.findByIdAndPatientIdAndRecordStatus(noteId, patient.getId(), RecordStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update("P000001", noteId, "After", 0L))
                .isInstanceOf(PatientNoteNotFoundException.class);
    }

    private Patient patient() {
        return new Patient(
                "P000001",
                "Jane",
                "Smith",
                LocalDate.of(1985, 4, 12),
                Gender.FEMALE,
                "0412345678"
        );
    }

    private void setVersion(PatientNote note, long version) throws Exception {
        Field field = PatientNote.class.getDeclaredField("version");
        field.setAccessible(true);
        field.setLong(note, version);
    }
}
