package com.antasena.patient.service;

import com.antasena.patient.dto.StateResponse;
import com.antasena.patient.mapper.PatientMapper;
import com.antasena.patient.repository.StateRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StateService {

    private final StateRepository stateRepository;
    private final PatientMapper mapper;

    public StateService(StateRepository stateRepository, PatientMapper mapper) {
        this.stateRepository = stateRepository;
        this.mapper = mapper;
    }

    public List<StateResponse> findAll() {
        return stateRepository.findAll(Sort.by("code")).stream()
                .map(mapper::toStateResponse)
                .toList();
    }
}
