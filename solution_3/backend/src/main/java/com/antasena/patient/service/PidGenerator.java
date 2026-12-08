package com.antasena.patient.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PidGenerator {

    private static final String NEXT_PID_QUERY = "VALUES NEXT VALUE FOR patient_pid_seq";

    private final JdbcTemplate jdbcTemplate;

    public PidGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String nextPid() {
        Long next = jdbcTemplate.queryForObject(NEXT_PID_QUERY, Long.class);
        return "P%06d".formatted(next);
    }
}
