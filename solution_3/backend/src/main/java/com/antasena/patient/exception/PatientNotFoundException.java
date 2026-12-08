package com.antasena.patient.exception;

public class PatientNotFoundException extends RuntimeException {

    public PatientNotFoundException(String pid) {
        super("Patient not found: " + pid);
    }
}
