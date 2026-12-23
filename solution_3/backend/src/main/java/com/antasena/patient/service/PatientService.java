package com.antasena.patient.service;

import com.antasena.patient.config.PatientPidProperties;
import com.antasena.patient.domain.Gender;
import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.PatientAddress;
import com.antasena.patient.domain.PatientNameNormalizer;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientNoteRepository noteRepository;
    private final StateRepository stateRepository;
    private final PidGenerator pidGenerator;
    private final PatientMapper mapper;
    private final PatientPidProperties pidProperties;

    public PatientService(
            PatientRepository patientRepository,
            PatientNoteRepository noteRepository,
            StateRepository stateRepository,
            PidGenerator pidGenerator,
            PatientMapper mapper,
            PatientPidProperties pidProperties
    ) {
        this.patientRepository = patientRepository;
        this.noteRepository = noteRepository;
        this.stateRepository = stateRepository;
        this.pidGenerator = pidGenerator;
        this.mapper = mapper;
        this.pidProperties = pidProperties;
    }

    public Page<PatientResponse> search(String search, Pageable pageable) {
        String normalized = StringUtils.trimWhitespace(search == null ? "" : search);
        if (normalized.isEmpty()) {
            return toResponsePage(patientRepository.findByRecordStatus(RecordStatus.ACTIVE, pageable));
        }
        if (pidProperties.pattern().matcher(normalized).matches()) {
            List<Patient> matches = patientRepository
                    .findByPidIgnoreCaseAndRecordStatus(normalized, RecordStatus.ACTIVE)
                    .map(List::of)
                    .orElseGet(List::of);
            List<Patient> pageContent = pageable.isPaged() && pageable.getOffset() >= matches.size()
                    ? List.of()
                    : matches;
            return toResponsePage(new PageImpl<>(pageContent, pageable, matches.size()));
        }
        return toResponsePage(patientRepository.searchByNamePrefix(normalized, RecordStatus.ACTIVE, pageable));
    }

    public PatientResponse findByPid(String pid) {
        return patientRepository.findByPidIgnoreCaseAndRecordStatus(pid, RecordStatus.ACTIVE)
                .map(patient -> mapper.toResponse(patient, activeNoteCount(patient.getId())))
                .orElseThrow(() -> new PatientNotFoundException(pid));
    }

    @Transactional
    public PatientResponse create(PatientRequest request) {
        String firstName = normalize(request.firstName());
        String lastName = normalize(request.lastName());
        validateNoDuplicate(
                PatientNameNormalizer.normalize(firstName),
                PatientNameNormalizer.normalize(lastName),
                request.dateOfBirth(),
                null
        );

        Patient patient = new Patient(
                pidGenerator.nextPid(),
                firstName,
                lastName,
                request.dateOfBirth(),
                parseGender(request.gender()),
                normalize(request.phoneNumber())
        );
        patient.setAddress(toAddress(request.address()));
        return mapper.toResponse(patientRepository.save(patient), 0);
    }

    @Transactional
    public PatientResponse update(String pid, Long expectedVersion, PatientRequest request) {
        if (expectedVersion == null) {
            throw new IllegalArgumentException("Patient version is required for update");
        }
        Patient patient = findActivePatient(pid);
        if (patient.getVersion() != expectedVersion) {
            throw new PatientConflictException("Patient has been modified by another transaction: " + pid);
        }

        String firstName = normalize(request.firstName());
        String lastName = normalize(request.lastName());
        String firstNameKey = PatientNameNormalizer.normalize(firstName);
        String lastNameKey = PatientNameNormalizer.normalize(lastName);
        if (identityChanged(patient, firstNameKey, lastNameKey, request.dateOfBirth())) {
            validateNoDuplicate(firstNameKey, lastNameKey, request.dateOfBirth(), patient.getId());
        }

        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(parseGender(request.gender()));
        patient.setPhoneNumber(normalize(request.phoneNumber()));
        applyAddress(patient.getAddress(), request.address());

        try {
            return mapper.toResponse(patientRepository.saveAndFlush(patient), activeNoteCount(patient.getId()));
        } catch (OptimisticLockingFailureException ex) {
            throw new PatientConflictException("Patient has been modified by another transaction: " + pid);
        }
    }

    @Transactional
    public void delete(String pid) {
        Patient patient = findActivePatient(pid);
        patient.setRecordStatus(RecordStatus.DELETED);
        try {
            patientRepository.saveAndFlush(patient);
        } catch (OptimisticLockingFailureException ex) {
            throw new PatientConflictException("Patient has been modified by another transaction: " + pid);
        }
    }

    private Page<PatientResponse> toResponsePage(Page<Patient> patients) {
        List<UUID> patientIds = patients.getContent().stream()
                .map(Patient::getId)
                .toList();
        if (patientIds.isEmpty()) {
            return patients.map(patient -> mapper.toResponse(patient, 0));
        }
        Map<UUID, Long> noteCounts = noteRepository.countByPatientIdsAndRecordStatus(patientIds, RecordStatus.ACTIVE)
                .stream()
                .collect(Collectors.toMap(
                        PatientNoteRepository.PatientNoteCount::getPatientId,
                        PatientNoteRepository.PatientNoteCount::getNoteCount
                ));
        return patients.map(patient -> mapper.toResponse(
                patient,
                noteCounts.getOrDefault(patient.getId(), 0L)
        ));
    }

    private long activeNoteCount(UUID patientId) {
        return noteRepository.countByPatientIdAndRecordStatus(patientId, RecordStatus.ACTIVE);
    }

    private Patient findActivePatient(String pid) {
        return patientRepository.findByPidIgnoreCaseAndRecordStatus(pid, RecordStatus.ACTIVE)
                .orElseThrow(() -> new PatientNotFoundException(pid));
    }

    private boolean identityChanged(
            Patient patient,
            String firstNameKey,
            String lastNameKey,
            LocalDate dateOfBirth
    ) {
        return !firstNameKey.equals(PatientNameNormalizer.normalize(patient.getFirstName()))
                || !lastNameKey.equals(PatientNameNormalizer.normalize(patient.getLastName()))
                || !dateOfBirth.equals(patient.getDateOfBirth());
    }

    private void validateNoDuplicate(String firstNameKey, String lastNameKey, LocalDate dateOfBirth, UUID excludeId) {
        boolean duplicate = excludeId == null
                ? patientRepository.existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatus(
                        firstNameKey, lastNameKey, dateOfBirth, RecordStatus.ACTIVE)
                : patientRepository.existsByFirstNameKeyAndLastNameKeyAndDateOfBirthAndRecordStatusAndIdNot(
                        firstNameKey, lastNameKey, dateOfBirth, RecordStatus.ACTIVE, excludeId);
        if (duplicate) {
            throw new PatientConflictException(
                    "Active patient already exists with the same first name, last name, and date of birth"
            );
        }
    }

    private PatientAddress toAddress(PatientAddressRequest request) {
        return new PatientAddress(
                normalize(request.addressLine()),
                normalize(request.suburb()),
                findState(request.state()),
                normalize(request.postcode())
        );
    }

    private void applyAddress(PatientAddress target, PatientAddressRequest request) {
        target.setAddressLine(normalize(request.addressLine()));
        target.setSuburb(normalize(request.suburb()));
        target.setState(findState(request.state()));
        target.setPostcode(normalize(request.postcode()));
    }

    private State findState(String stateCode) {
        String normalized = normalize(stateCode).toUpperCase(Locale.ROOT);
        return stateRepository.findById(normalized)
                .orElseThrow(() -> new InvalidStateException(stateCode));
    }

    private Gender parseGender(String gender) {
        try {
            return Gender.valueOf(normalize(gender).toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid gender: " + gender, ex);
        }
    }

    private String normalize(String value) {
        return StringUtils.trimWhitespace(value);
    }
}
