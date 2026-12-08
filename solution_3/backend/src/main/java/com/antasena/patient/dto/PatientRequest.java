package com.antasena.patient.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PatientRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotBlank @Pattern(regexp = "MALE|FEMALE|OTHER", flags = Pattern.Flag.CASE_INSENSITIVE) String gender,
        @NotBlank @Size(max = 32) @Pattern(regexp = "^(?:\\+61|0)[23478]\\d{8}$", message = "must be a valid Australian phone number") String phoneNumber,
        @NotNull @Valid PatientAddressRequest address
) {
}
