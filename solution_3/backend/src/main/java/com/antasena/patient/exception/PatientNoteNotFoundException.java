package com.antasena.patient.exception;

import java.util.UUID;

public class PatientNoteNotFoundException extends RuntimeException {

    public PatientNoteNotFoundException(UUID noteId) {
        super("Patient note not found: " + noteId);
    }
}
