package com.antasena.patient.service;

import com.antasena.patient.repository.PatientRepository;
import org.springframework.stereotype.Component;

@Component
public class PidGenerator {

    private final PatientRepository patientRepository;

    public PidGenerator(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public synchronized String nextPid() {
        String maxPid = patientRepository.findMaxPid();
        int next = maxPid == null ? 1 : Integer.parseInt(maxPid.substring(1)) + 1;
        return "P%06d".formatted(next);
    }
}
