package com.antasena.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.antasena.auth.repository.AppUserRepository;
import com.antasena.patient.domain.Gender;
import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.PatientAddress;
import com.antasena.patient.domain.RecordStatus;
import com.antasena.patient.domain.State;
import com.antasena.patient.repository.PatientNoteRepository;
import com.antasena.patient.repository.PatientRepository;
import com.antasena.patient.repository.StateRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
class RepositoryIntegrationTest {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PatientNoteRepository patientNoteRepository;

    @Autowired
    private StateRepository stateRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void findsActivePatientByPidCaseInsensitively() {
        Patient active = persistPatient("P000101", "Jane", "Smith", RecordStatus.ACTIVE);
        persistPatient("P000102", "John", "Smith", RecordStatus.DELETED);

        assertThat(patientRepository.findByPidIgnoreCaseAndRecordStatus("p000101", RecordStatus.ACTIVE))
                .contains(active);
        assertThat(patientRepository.findByPidIgnoreCaseAndRecordStatus("p000102", RecordStatus.ACTIVE))
                .isEmpty();
    }

    @Test
    void searchesFirstAndLastNamePrefixesCaseInsensitively() {
        persistPatient("P000111", "QrepJane", "QrepSmith", RecordStatus.ACTIVE);
        persistPatient("P000112", "John", "QrepSmithson", RecordStatus.ACTIVE);
        persistPatient("P000113", "QrepAlice", "Jones", RecordStatus.ACTIVE);
        persistPatient("P000114", "Samantha", "QrepSmithers", RecordStatus.DELETED);

        Page<Patient> smithMatches = patientRepository.searchByNamePrefix(
                "qRePsMi",
                RecordStatus.ACTIVE,
                PageRequest.of(0, 10, Sort.by("lastName").ascending())
        );

        assertThat(smithMatches.getTotalElements()).isEqualTo(2);
        assertThat(smithMatches.getContent())
                .extracting(Patient::getLastName)
                .containsExactly("QrepSmith", "QrepSmithson");

        Page<Patient> aliceMatches = patientRepository.searchByNamePrefix(
                "qRePaL",
                RecordStatus.ACTIVE,
                PageRequest.of(0, 10)
        );

        assertThat(aliceMatches.getTotalElements()).isEqualTo(1);
        assertThat(aliceMatches.getContent().get(0).getFirstName()).isEqualTo("QrepAlice");

        assertThat(patientRepository.searchByNamePrefix(
                "%",
                RecordStatus.ACTIVE,
                PageRequest.of(0, 10)
        ).getTotalElements()).isZero();
        assertThat(patientRepository.searchByNamePrefix(
                "_",
                RecordStatus.ACTIVE,
                PageRequest.of(0, 10)
        ).getTotalElements()).isZero();
    }

    @Test
    void paginatesOnlyActivePatients() {
        long initiallyActive = patientRepository.count();
        persistPatient("P000121", "Jane", "Aaaalpha", RecordStatus.ACTIVE);
        persistPatient("P000122", "John", "Beta", RecordStatus.ACTIVE);
        persistPatient("P000123", "Alice", "Gamma", RecordStatus.DELETED);

        Page<Patient> firstPage = patientRepository.findByRecordStatus(
                RecordStatus.ACTIVE,
                PageRequest.of(0, 1, Sort.by("lastName").ascending())
        );

        assertThat(firstPage.getTotalElements()).isEqualTo(initiallyActive + 2);
        assertThat(firstPage.getTotalPages()).isEqualTo((int) (initiallyActive + 2));
        assertThat(firstPage.getContent()).hasSize(1);
        assertThat(firstPage.getContent().get(0).getLastName()).isEqualTo("Aaaalpha");
    }

    @Test
    void detectsDuplicatePatientIdentityCaseInsensitively() {
        Patient existing = persistPatient("P000141", "Jane", "Smith", RecordStatus.ACTIVE);
        patientRepository.flush();

        assertThat(patientRepository.existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatus(
                "jane", "smith", LocalDate.of(1985, 4, 12), RecordStatus.ACTIVE
        )).isTrue();
        assertThat(patientRepository.existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatus(
                "jane", "smith", LocalDate.of(1985, 4, 13), RecordStatus.ACTIVE
        )).isFalse();
        assertThat(patientRepository.existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatusAndIdNot(
                "jane", "smith", LocalDate.of(1985, 4, 12), RecordStatus.ACTIVE, existing.getId()
        )).isFalse();
    }

    @Test
    void enforcesUniquePidConstraint() {
        persistPatient("P000131", "Jane", "Smith", RecordStatus.ACTIVE);
        patientRepository.flush();

        Patient duplicate = buildPatient("P000131", "John", "Smith");
        duplicate.setAddress(buildAddress());

        assertThatThrownBy(() -> patientRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }


    @Test
    void countsActiveNotesForPatientIdsInOneAggregateQuery() {
        Patient first = patientRepository.findByPidIgnoreCaseAndRecordStatus("P000001", RecordStatus.ACTIVE).orElseThrow();
        Patient second = patientRepository.findByPidIgnoreCaseAndRecordStatus("P000002", RecordStatus.ACTIVE).orElseThrow();
        Patient third = patientRepository.findByPidIgnoreCaseAndRecordStatus("P000003", RecordStatus.ACTIVE).orElseThrow();

        Map<UUID, Long> counts = patientNoteRepository.countByPatientIdsAndRecordStatus(
                        List.of(first.getId(), second.getId(), third.getId()),
                        RecordStatus.ACTIVE
                )
                .stream()
                .collect(Collectors.toMap(
                        PatientNoteRepository.PatientNoteCount::getPatientId,
                        PatientNoteRepository.PatientNoteCount::getNoteCount
                ));

        assertThat(counts).containsEntry(first.getId(), 3L);
        assertThat(counts).containsEntry(second.getId(), 1L);
        assertThat(counts).doesNotContainKey(third.getId());
    }

    @Test
    void providesSeededStateAndDemoUserRepositories() {
        assertThat(stateRepository.count()).isEqualTo(8);
        assertThat(stateRepository.findById("NSW"))
                .map(State::getName)
                .contains("New South Wales");
        assertThat(appUserRepository.findByUsername("demo"))
                .isPresent()
                .get()
                .extracting(user -> user.isEnabled())
                .isEqualTo(true);
    }

    private Patient persistPatient(String pid, String firstName, String lastName, RecordStatus status) {
        Patient patient = buildPatient(pid, firstName, lastName);
        patient.setRecordStatus(status);
        patient.setAddress(buildAddress());
        return patientRepository.save(patient);
    }

    private Patient buildPatient(String pid, String firstName, String lastName) {
        return new Patient(
                pid,
                firstName,
                lastName,
                LocalDate.of(1985, 4, 12),
                Gender.FEMALE,
                "0412345678"
        );
    }

    private PatientAddress buildAddress() {
        return new PatientAddress(
                "12 Example Street",
                "Sydney",
                stateRepository.getReferenceById("NSW"),
                "2000"
        );
    }
}
