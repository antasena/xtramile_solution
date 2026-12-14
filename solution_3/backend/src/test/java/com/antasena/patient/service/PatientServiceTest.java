package com.antasena.patient.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.antasena.patient.config.PatientPidProperties;
import com.antasena.patient.domain.Gender;
import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.PatientAddress;
import com.antasena.patient.domain.RecordStatus;
import com.antasena.patient.domain.State;
import com.antasena.patient.dto.PatientAddressRequest;
import com.antasena.patient.dto.PatientRequest;
import com.antasena.patient.dto.PatientResponse;
import com.antasena.patient.exception.InvalidStateException;
import com.antasena.patient.exception.PatientConflictException;
import com.antasena.patient.exception.PatientNotFoundException;
import com.antasena.patient.mapper.PatientMapper;
import com.antasena.patient.repository.PatientNoteRepository;
import com.antasena.patient.repository.PatientRepository;
import com.antasena.patient.repository.StateRepository;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientNoteRepository noteRepository;

    @Mock
    private StateRepository stateRepository;

    @Mock
    private PidGenerator pidGenerator;

    private PatientService service;

    @BeforeEach
    void setUp() {
        service = new PatientService(patientRepository, noteRepository, stateRepository, pidGenerator, new PatientMapper(), new PatientPidProperties());
        lenient().when(noteRepository.countByPatientIdsAndRecordStatus(any(), eq(RecordStatus.ACTIVE))).thenReturn(List.of());
    }

    @Test
    void createsPatientWithGeneratedPidAndNormalizedValues() {
        when(pidGenerator.nextPid()).thenReturn("P000001");
        when(stateRepository.findById("NSW")).thenReturn(Optional.of(new State("NSW", "New South Wales")));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientResponse response = service.create(request(" Jane ", " Smith ", "nsw"));

        assertThat(response.pid()).isEqualTo("P000001");
        assertThat(response.firstName()).isEqualTo("Jane");
        assertThat(response.lastName()).isEqualTo("Smith");
        assertThat(response.address().state()).isEqualTo("NSW");
    }

    @Test
    void rejectsInvalidStateWhenCreatingPatient() {
        when(pidGenerator.nextPid()).thenReturn("P000001");
        when(stateRepository.findById("XX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request("Jane", "Smith", "xx")))
                .isInstanceOf(InvalidStateException.class);
    }

    @Test
    void rejectsDuplicatePatientWhenCreating() {
        LocalDate dateOfBirth = LocalDate.of(1985, 4, 12);
        when(patientRepository.existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatus(
                eq("jane"), eq("smith"), eq(dateOfBirth), eq(RecordStatus.ACTIVE)
        )).thenReturn(true);

        assertThatThrownBy(() -> service.create(request(" Jane ", " Smith ", "NSW")))
                .isInstanceOf(PatientConflictException.class)
                .hasMessage("Active patient already exists with the same first name, last name, and date of birth");
        verify(pidGenerator, never()).nextPid();
        verify(patientRepository, never()).save(any());
    }

    @Test
    void blankSearchReturnsActivePatientPage() {
        Patient patient = patient("P000001");
        Pageable pageable = PageRequest.of(0, 10);
        when(patientRepository.findByRecordStatus(RecordStatus.ACTIVE, pageable))
                .thenReturn(new PageImpl<>(List.of(patient), pageable, 1));

        var result = service.search(" ", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).pid()).isEqualTo("P000001");
    }


    @Test
    void patientPageUsesOneBulkQueryForNoteCounts() throws Exception {
        Patient first = patient("P000001");
        Patient second = patient("P000002");
        UUID firstId = UUID.randomUUID();
        setId(first, firstId);
        setId(second, UUID.randomUUID());
        Pageable pageable = PageRequest.of(0, 10);
        when(patientRepository.findByRecordStatus(RecordStatus.ACTIVE, pageable))
                .thenReturn(new PageImpl<>(List.of(first, second), pageable, 2));

        var result = service.search("", pageable);

        assertThat(result.getContent()).hasSize(2);
        verify(noteRepository, times(1)).countByPatientIdsAndRecordStatus(
                List.of(firstId, second.getId()),
                RecordStatus.ACTIVE
        );
    }

    @Test
    void pidSearchUsesExactActivePidLookup() {
        Patient patient = patient("P000001");
        Pageable pageable = PageRequest.of(0, 10);
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("p000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));

        var result = service.search("p000001", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).pid()).isEqualTo("P000001");
        verify(patientRepository, never()).searchByNamePrefix(any(), any(), any());
    }

    @Test
    void pidSearchReturnsEmptyContentBeyondFirstPage() {
        Patient patient = patient("P000001");
        Pageable pageable = PageRequest.of(1, 10);
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));

        var result = service.search("P000001", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void nameSearchUsesTrimmedPrefixLookup() {
        Patient patient = patient("P000001");
        Pageable pageable = PageRequest.of(0, 10);
        when(patientRepository.searchByNamePrefix("Smith", RecordStatus.ACTIVE, pageable))
                .thenReturn(new PageImpl<>(List.of(patient), pageable, 1));

        var result = service.search(" Smith ", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(patientRepository).searchByNamePrefix("Smith", RecordStatus.ACTIVE, pageable);
    }

    @Test
    void updatesPatientWhenVersionMatches() {
        Patient patient = patient("P000001");
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(stateRepository.findById("VIC")).thenReturn(Optional.of(new State("VIC", "Victoria")));
        when(patientRepository.saveAndFlush(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientResponse response = service.update("P000001", 0L, request("Janet", "Jones", "vic"));

        assertThat(response.firstName()).isEqualTo("Janet");
        assertThat(response.lastName()).isEqualTo("Jones");
        assertThat(response.address().state()).isEqualTo("VIC");
    }

    @Test
    void skipsDuplicateLookupWhenPatientIdentityIsUnchanged() {
        Patient patient = patient("P000001");
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(stateRepository.findById("VIC")).thenReturn(Optional.of(new State("VIC", "Victoria")));
        when(patientRepository.saveAndFlush(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.update("P000001", 0L, request(" Jane ", " Smith ", "vic"));

        verify(patientRepository, never()).existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatusAndIdNot(
                any(), any(), any(), any(), any()
        );
        verify(patientRepository).saveAndFlush(patient);
    }

    @Test
    void rejectsUpdateWhenVersionDoesNotMatch() throws Exception {
        Patient patient = patient("P000001");
        setVersion(patient, 1);
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));

        assertThatThrownBy(() -> service.update("P000001", 0L, request("Janet", "Jones", "NSW")))
                .isInstanceOf(PatientConflictException.class);
        verify(patientRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsUpdateWhenItWouldDuplicateAnotherPatient() throws Exception {
        Patient patient = patient("P000001");
        UUID id = UUID.randomUUID();
        setId(patient, id);
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(patientRepository.existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatusAndIdNot(
                eq("janet"), eq("jones"), eq(LocalDate.of(1985, 4, 12)), eq(RecordStatus.ACTIVE), eq(id)
        )).thenReturn(true);

        assertThatThrownBy(() -> service.update("P000001", 0L, request("Janet", "Jones", "NSW")))
                .isInstanceOf(PatientConflictException.class)
                .hasMessage("Active patient already exists with the same first name, last name, and date of birth");
        verify(patientRepository, never()).saveAndFlush(any());
    }

    @Test
    void softDeletesActivePatient() {
        Patient patient = patient("P000001");
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE))
                .thenReturn(Optional.of(patient));
        when(patientRepository.saveAndFlush(patient)).thenReturn(patient);

        service.delete("P000001");

        assertThat(patient.getRecordStatus()).isEqualTo(RecordStatus.DELETED);
        verify(patientRepository).saveAndFlush(patient);
    }

    @Test
    void throwsNotFoundForDeletedOrMissingPatient() {
        when(patientRepository.findByPidIgnoreCaseAndRecordStatus(eq("P000404"), eq(RecordStatus.ACTIVE)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByPid("P000404"))
                .isInstanceOf(PatientNotFoundException.class);
    }

    private PatientRequest request(String firstName, String lastName, String state) {
        return new PatientRequest(
                firstName,
                lastName,
                LocalDate.of(1985, 4, 12),
                "female",
                " 0412345678 ",
                new PatientAddressRequest(" 12 Example Street ", " Sydney ", state, "2000")
        );
    }

    private Patient patient(String pid) {
        State state = new State("NSW", "New South Wales");
        Patient patient = new Patient(
                pid,
                "Jane",
                "Smith",
                LocalDate.of(1985, 4, 12),
                Gender.FEMALE,
                "0412345678"
        );
        patient.setAddress(new PatientAddress("12 Example Street", "Sydney", state, "2000"));
        return patient;
    }

    private void setVersion(Patient patient, long version) throws Exception {
        Field field = Patient.class.getDeclaredField("version");
        field.setAccessible(true);
        field.setLong(patient, version);
    }


    private void setId(Patient patient, UUID id) throws Exception {
        Field field = Patient.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(patient, id);
    }
}
