package com.antasena.patient.dto;

import java.time.Instant;
import java.time.LocalDate;

public record PatientResponse(
        String pid,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String gender,
        String phoneNumber,
        PatientAddressResponse address,
        long noteCount,
        long version,
        Instant createdAt,
        Instant updatedAt
) {
}
