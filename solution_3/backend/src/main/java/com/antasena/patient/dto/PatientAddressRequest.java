package com.antasena.patient.dto;

public record PatientAddressRequest(
        String addressLine,
        String suburb,
        String state,
        String postcode
) {
}
