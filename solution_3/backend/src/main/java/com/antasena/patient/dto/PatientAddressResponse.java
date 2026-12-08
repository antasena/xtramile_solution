package com.antasena.patient.dto;

public record PatientAddressResponse(
        String addressLine,
        String suburb,
        String state,
        String postcode
) {
}
