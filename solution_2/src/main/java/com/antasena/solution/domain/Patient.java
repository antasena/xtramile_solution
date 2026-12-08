package com.antasena.solution.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Patient(
        Long patientId,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        RecordStatus recordStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
        ) {

    public Patient(String firstName, String lastName, LocalDate dateOfBirth, Gender gender) {
        this(null, firstName, lastName, dateOfBirth, gender, RecordStatus.ACTIVE, LocalDateTime.now(), null);
    }
}
