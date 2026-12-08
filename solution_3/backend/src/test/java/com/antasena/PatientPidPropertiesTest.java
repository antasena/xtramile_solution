package com.antasena;

import static org.assertj.core.api.Assertions.assertThat;

import com.antasena.patient.config.PatientPidProperties;
import org.junit.jupiter.api.Test;

class PatientPidPropertiesTest {

    @Test
    void usesConfiguredPrefixAndDigitsForFormattingAndMatching() {
        PatientPidProperties properties = new PatientPidProperties();
        properties.setPrefix("PX");
        properties.setDigits(4);

        assertThat(properties.format(42)).isEqualTo("PX0042");
        assertThat(properties.pattern().matcher("px0042").matches()).isTrue();
        assertThat(properties.pattern().matcher("P000042").matches()).isFalse();
    }

    @Test
    void usesDefaultPatientPidFormat() {
        PatientPidProperties properties = new PatientPidProperties();

        assertThat(properties.format(1)).isEqualTo("P000001");
        assertThat(properties.pattern().matcher("p000001").matches()).isTrue();
    }
}
