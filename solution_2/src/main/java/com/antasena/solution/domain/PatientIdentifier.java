package com.antasena.solution.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PatientIdentifier(
        Long patientIdentifierId,
        Patient patient,
        IdentifierType identifierType,
        String identifierValue,
        String identifierValueNormalized,
        SourceSystem sourceSystem,
        LocalDate validFrom,
        LocalDate validTo,
        boolean isPrimary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
        ) {

    public PatientIdentifier(Patient patient, IdentifierType identifierType, String identifierValue, String identifierValueNormalized, SourceSystem sourceSystem) {
        this(null, patient, identifierType, identifierValue, identifierValueNormalized, sourceSystem, null, null, false, LocalDateTime.now(), null);
    }
}
