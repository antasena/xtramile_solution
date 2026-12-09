package com.antasena.patient.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.antasena.patient.config.PatientPidProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class PidGeneratorTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Test
    void usesConfiguredDatabaseSequenceQuery() {
        PatientPidProperties properties = new PatientPidProperties();
        properties.setNextValueQuery("SELECT nextval('patient_pid_seq')");
        when(jdbcTemplate.queryForObject("SELECT nextval('patient_pid_seq')", Long.class)).thenReturn(51L);

        PidGenerator generator = new PidGenerator(jdbcTemplate, properties);

        assertThat(generator.nextPid()).isEqualTo("P000051");
        verify(jdbcTemplate).queryForObject("SELECT nextval('patient_pid_seq')", Long.class);
    }
}
