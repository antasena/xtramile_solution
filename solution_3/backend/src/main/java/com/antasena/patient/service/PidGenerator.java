package com.antasena.patient.service;

import com.antasena.patient.config.PatientPidProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PidGenerator {

    private final JdbcTemplate jdbcTemplate;
    private final PatientPidProperties pidProperties;

    public PidGenerator(JdbcTemplate jdbcTemplate, PatientPidProperties pidProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.pidProperties = pidProperties;
    }

    public String nextPid() {
        Long next = jdbcTemplate.queryForObject(pidProperties.getNextValueQuery(), Long.class);
        return pidProperties.format(next);
    }
}
