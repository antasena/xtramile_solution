package com.antasena.patient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatientAddressRequest(
        @NotBlank @Size(max = 255) String addressLine,
        @NotBlank @Size(max = 100) String suburb,
        @NotBlank @Size(max = 3) String state,
        @NotBlank @Pattern(regexp = "[0-9]{4}") String postcode
) {
}
