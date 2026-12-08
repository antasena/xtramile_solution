package com.antasena.patient.controller;

import com.antasena.patient.dto.StateResponse;
import com.antasena.patient.service.StateService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/states")
public class StateController {

    private final StateService stateService;

    public StateController(StateService stateService) {
        this.stateService = stateService;
    }

    @GetMapping
    public List<StateResponse> findAll() {
        return stateService.findAll();
    }
}
