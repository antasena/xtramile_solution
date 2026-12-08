package com.antasena.patient.domain;

import java.util.regex.Pattern;

public final class PidFormat {

    public static final Pattern PATTERN = Pattern.compile("P\\d{6}", Pattern.CASE_INSENSITIVE);

    private PidFormat() {
    }
}
