package com.antasena.patient.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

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
        assertThat(properties.getNextValueQuery()).isEqualTo("VALUES NEXT VALUE FOR patient_pid_seq");
    }

    @Test
    void postgresProfileOverridesSequenceQueryAndDisablesH2Console() throws IOException {
        List<PropertySource<?>> propertySources = new YamlPropertySourceLoader().load(
                "application-postgres",
                new ClassPathResource("application-postgres.yml")
        );

        PropertySource<?> propertySource = propertySources.get(0);
        assertThat(propertySource.getProperty("patient.pid.next-value-query"))
                .isEqualTo("SELECT nextval('patient_pid_seq')");
        assertThat(propertySource.getProperty("spring.h2.console.enabled"))
                .isEqualTo(false);
    }
}
