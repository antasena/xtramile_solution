package com.antasena.solution.domain;

import java.time.LocalDateTime;

public record PatientLink(
        Long patientLinkId,
        Patient patient1,
        Patient patient2,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt,
        String reviewedBy
        ) {

    public PatientLink(Patient patient1, Patient patient2) {
        this(null, patient1, patient2, LocalDateTime.now(), null, null);
    }

    public PatientLink {
        if (patient1 == null || patient2 == null) {
            throw new IllegalArgumentException("patient1 and patient2 cannot be null");
        }
        if (patient1.patientId() != null && patient2.patientId() != null && patient1.patientId().equals(patient2.patientId())) {
            throw new IllegalArgumentException("patient1 and patient2 cannot be the same");
        }
    }
}
