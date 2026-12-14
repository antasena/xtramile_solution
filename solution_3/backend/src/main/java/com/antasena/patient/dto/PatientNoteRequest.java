package com.antasena.patient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PatientNoteRequest(
        @NotBlank @Size(max = 1000) String noteText
) {
}
