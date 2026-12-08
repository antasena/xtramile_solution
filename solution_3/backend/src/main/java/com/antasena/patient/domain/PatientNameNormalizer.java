package com.antasena.patient.domain;

import java.util.Locale;

public final class PatientNameNormalizer {

    private PatientNameNormalizer() {
    }

    public static String normalize(String value) {
        return value == null ? null : value.strip().toLowerCase(Locale.ROOT);
    }
}
