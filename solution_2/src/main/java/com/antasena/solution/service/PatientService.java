package com.antasena.solution.service;

import com.antasena.solution.domain.Patient;
import com.antasena.solution.domain.PatientIdentifier;
import com.antasena.solution.domain.PatientLink;
import com.antasena.solution.domain.RecordStatus;
import com.antasena.solution.util.Util;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

public class PatientService {
    private final Map<Long, Patient> patients = new ConcurrentHashMap<Long, Patient>();
    private final Map<Long, PatientIdentifier> patientIdentifiers = new ConcurrentHashMap<Long, PatientIdentifier>();
    private final Map<Long, PatientLink> patientLinks = new ConcurrentHashMap<Long, PatientLink>();
    private final Map<Long, List<PatientIdentifier>> identifiersByPatient = new ConcurrentHashMap<Long, List<PatientIdentifier>>();
    private final Map<Long, List<PatientLink>> linksByPatient = new ConcurrentHashMap<Long, List<PatientLink>>();
    private final Set<List<String>> identifierKeys = ConcurrentHashMap.<List<String>>newKeySet();
    private final Set<List<Long>> linkPairs = ConcurrentHashMap.<List<Long>>newKeySet();

    private final AtomicLong patientIdSequence = new AtomicLong();
    private final AtomicLong patientIdentifierIdSequence = new AtomicLong();
    private final AtomicLong patientLinkIdSequence = new AtomicLong();

    public Patient createPatient(Patient patient) {
        validatePatient(patient);

        Long patientId = patientIdSequence.incrementAndGet();
        Patient savedPatient = new Patient(
            patientId,
            patient.firstName(),
            patient.lastName(),
            patient.dateOfBirth(),
            patient.gender(),
            patient.recordStatus() == null ? RecordStatus.ACTIVE : patient.recordStatus(),
            patient.createdAt() == null ? LocalDateTime.now() : patient.createdAt(),
            patient.updatedAt()
        );
        patients.put(patientId, savedPatient);
        return savedPatient;
    }

    public PatientIdentifier createPatientIdentifier(PatientIdentifier patientIdentifier) {
        validatePatientIdentifier(patientIdentifier);

        Patient patient = requireExistingPatient(patientIdentifier.patient());
        String identifierValueNormalized = normalizeIdentifierValue(patientIdentifier);
        Long patientIdentifierId = patientIdentifierIdSequence.incrementAndGet();
        PatientIdentifier savedIdentifier = new PatientIdentifier(
            patientIdentifierId,
            patient,
            patientIdentifier.identifierType(),
            patientIdentifier.identifierValue(),
            identifierValueNormalized,
            patientIdentifier.sourceSystem(),
            patientIdentifier.validFrom(),
            patientIdentifier.validTo(),
            patientIdentifier.isPrimary(),
            patientIdentifier.createdAt() == null ? LocalDateTime.now() : patientIdentifier.createdAt(),
            patientIdentifier.updatedAt()
        );

        List<String> identifierKey = List.of(
            savedIdentifier.identifierType().identifierTypeCode(),
            savedIdentifier.identifierValueNormalized(),
            savedIdentifier.sourceSystem().sourceSystemCode()
        );
        if (!identifierKeys.add(identifierKey)) {
            throw new IllegalArgumentException("patient identifier already exists");
        }

        patientIdentifiers.put(patientIdentifierId, savedIdentifier);
        identifiersByPatient
            .computeIfAbsent(patient.patientId(), ignored -> new CopyOnWriteArrayList<>())
            .add(savedIdentifier);
        return savedIdentifier;
    }

    public PatientLink createPatientLink(PatientLink patientLink) {
        validatePatientLink(patientLink);

        Patient firstPatient = requireExistingPatient(patientLink.patient1());
        Patient secondPatient = requireExistingPatient(patientLink.patient2());
        validatePatientsCanBeLinked(firstPatient, secondPatient);
        if (firstPatient.patientId() > secondPatient.patientId()) {
            Patient temporary = firstPatient;
            firstPatient = secondPatient;
            secondPatient = temporary;
        }

        Long patientLinkId = patientLinkIdSequence.incrementAndGet();
        PatientLink savedLink = new PatientLink(
            patientLinkId,
            firstPatient,
            secondPatient,
            patientLink.createdAt() == null ? LocalDateTime.now() : patientLink.createdAt(),
            patientLink.reviewedAt(),
            patientLink.reviewedBy()
        );

        List<Long> patientPair = List.of(firstPatient.patientId(), secondPatient.patientId());
        if (!linkPairs.add(patientPair)) {
            throw new IllegalArgumentException("patient link already exists");
        }

        patientLinks.put(patientLinkId, savedLink);
        linksByPatient
            .computeIfAbsent(firstPatient.patientId(), ignored -> new CopyOnWriteArrayList<>())
            .add(savedLink);
        linksByPatient
            .computeIfAbsent(secondPatient.patientId(), ignored -> new CopyOnWriteArrayList<>())
            .add(savedLink);
        return savedLink;
    }

    public Optional<Patient> getPatient(Long patientId) {
        return Optional.ofNullable(patients.get(patientId));
    }

    public Optional<PatientIdentifier> getPatientIdentifier(Long patientIdentifierId) {
        return Optional.ofNullable(patientIdentifiers.get(patientIdentifierId));
    }

    public Optional<PatientLink> getPatientLink(Long patientLinkId) {
        return Optional.ofNullable(patientLinks.get(patientLinkId));
    }

    public List<PatientIdentifier> getPatientIdentifiers(Patient patient) {
        return getPatientIdentifiers(patientIdOf(patient));
    }

    public List<PatientIdentifier> getPatientIdentifiers(Long patientId) {
        return List.copyOf(identifiersByPatient.getOrDefault(
            Objects.requireNonNull(patientId, "patientId is required"),
            List.of()
        ));
    }

    public List<PatientLink> getPatientLinks(Patient patient) {
        return getPatientLinks(patientIdOf(patient));
    }

    public List<PatientLink> getPatientLinks(Long patientId) {
        return List.copyOf(linksByPatient.getOrDefault(
            Objects.requireNonNull(patientId, "patientId is required"),
            List.of()
        ));
    }

    private void validatePatient(Patient patient) {
        Objects.requireNonNull(patient, "patient is required");
        if (patient.patientId() != null) {
            throw new IllegalArgumentException("new patient must not have a patientId");
        }
        Objects.requireNonNull(patient.firstName(), "firstName is required");
    }

    private void validatePatientIdentifier(PatientIdentifier patientIdentifier) {
        Objects.requireNonNull(patientIdentifier, "patientIdentifier is required");
        if (patientIdentifier.patientIdentifierId() != null) {
            throw new IllegalArgumentException("new patient identifier must not have a patientIdentifierId");
        }
        Objects.requireNonNull(patientIdentifier.patient(), "patient is required");
        Objects.requireNonNull(patientIdentifier.identifierType(), "identifierType is required");
        Objects.requireNonNull(patientIdentifier.identifierType().identifierTypeCode(), "identifierType.identifierTypeCode is required");
        Objects.requireNonNull(patientIdentifier.identifierValue(), "identifierValue is required");
        Objects.requireNonNull(patientIdentifier.sourceSystem(), "sourceSystem is required");
        Objects.requireNonNull(patientIdentifier.sourceSystem().sourceSystemCode(), "sourceSystem.sourceSystemCode is required");
    }

    private String normalizeIdentifierValue(PatientIdentifier patientIdentifier) {
        String identifierTypeCode = patientIdentifier.identifierType().identifierTypeCode();
        String identifierValue = patientIdentifier.identifierValue();
        String normalizedValue;
        if ("PHONE".equalsIgnoreCase(identifierTypeCode)) {
            normalizedValue = Util.normalizePhone(identifierValue);
        } else if ("EMAIL".equalsIgnoreCase(identifierTypeCode)) {
            normalizedValue = Util.normalizeEmail(identifierValue);
        } else {
            normalizedValue = identifierValue.strip();
            if (normalizedValue.isEmpty()) {
                normalizedValue = null;
            }
        }
        if (normalizedValue == null) {
            throw new IllegalArgumentException("identifierValue must not be blank");
        }
        return normalizedValue;
    }

    private void validatePatientLink(PatientLink patientLink) {
        Objects.requireNonNull(patientLink, "patientLink is required");
        if (patientLink.patientLinkId() != null) {
            throw new IllegalArgumentException("new patient link must not have a patientLinkId");
        }
        Objects.requireNonNull(patientLink.patient1(), "patient1 is required");
        Objects.requireNonNull(patientLink.patient2(), "patient2 is required");
    }

    private void validatePatientsCanBeLinked(Patient firstPatient, Patient secondPatient) {
        if (firstPatient.patientId().equals(secondPatient.patientId())) {
            throw new IllegalArgumentException("a patient cannot be linked to itself");
        }
    }

    private Patient requireExistingPatient(Patient patient) {
        Long patientId = patientIdOf(patient);
        Patient existingPatient = patients.get(patientId);
        if (existingPatient == null) {
            throw new IllegalArgumentException("patient does not exist: " + patientId);
        }
        return existingPatient;
    }

    private Long patientIdOf(Patient patient) {
        Objects.requireNonNull(patient, "patient is required");
        return Objects.requireNonNull(patient.patientId(), "patient.patientId is required");
    }
}
