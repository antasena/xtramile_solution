package com.antasena.patient.dto;

import java.time.Instant;
import java.util.UUID;

public record PatientNoteResponse(
        UUID id,
        String noteText,
        String recordStatus,
        long version,
        Instant createdAt,
        Instant updatedAt
) {
}
