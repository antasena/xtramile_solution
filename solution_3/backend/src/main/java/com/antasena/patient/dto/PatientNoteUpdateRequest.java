package com.antasena.patient.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PatientNoteUpdateRequest(
        @NotBlank @Size(max = 1000) String noteText,
        @NotNull @Min(0) Long version
) {
}
