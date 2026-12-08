package com.antasena.solution.demo;

import com.antasena.solution.domain.IdentifierType;
import com.antasena.solution.domain.Patient;
import com.antasena.solution.domain.SourceSystem;

public record SampleData(
        SourceSystem hospitalA,
        SourceSystem hospitalB,
        IdentifierType phoneType,
        IdentifierType emailType,
        Patient autoMatchPatient1,
        Patient autoMatchPatient2,
        Patient reviewPatient1,
        Patient reviewPatient2,
        Patient noMatchPatient1,
        Patient noMatchPatient2,
        Patient singleNamePatient1,
        Patient singleNamePatient2
) {
}
