package com.antasena.patient.repository;

import com.antasena.patient.domain.State;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StateRepository extends JpaRepository<State, String> {
}
