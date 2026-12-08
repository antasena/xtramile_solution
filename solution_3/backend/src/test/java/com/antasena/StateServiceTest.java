package com.antasena;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.antasena.patient.domain.State;
import com.antasena.patient.dto.StateResponse;
import com.antasena.patient.mapper.PatientMapper;
import com.antasena.patient.repository.StateRepository;
import com.antasena.patient.service.StateService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class StateServiceTest {

    @Mock
    private StateRepository stateRepository;

    @Test
    void returnsSortedStateLookupValues() {
        when(stateRepository.findAll(any(Sort.class)))
                .thenReturn(List.of(new State("NSW", "New South Wales"), new State("VIC", "Victoria")));

        List<StateResponse> states = new StateService(stateRepository, new PatientMapper()).findAll();

        assertThat(states)
                .extracting(StateResponse::code)
                .containsExactly("NSW", "VIC");
    }
}
