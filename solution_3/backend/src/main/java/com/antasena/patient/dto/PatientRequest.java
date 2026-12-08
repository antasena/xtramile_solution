package com.antasena.patient.dto;

import java.time.LocalDate;

public record PatientRequest(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String gender,
        String phoneNumber,
        PatientAddressRequest address
) {
}
