package com.antasena.patient.mapper;

import com.antasena.patient.domain.Patient;
import com.antasena.patient.domain.PatientAddress;
import com.antasena.patient.domain.State;
import com.antasena.patient.dto.PatientAddressResponse;
import com.antasena.patient.dto.PatientResponse;
import com.antasena.patient.dto.StateResponse;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public PatientResponse toResponse(Patient patient, long noteCount) {
        return new PatientResponse(
                patient.getPid(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getDateOfBirth(),
                patient.getGender().name(),
                patient.getPhoneNumber(),
                toAddressResponse(patient.getAddress()),
                noteCount,
                patient.getVersion(),
                patient.getCreatedAt(),
                patient.getUpdatedAt()
        );
    }

    public PatientAddressResponse toAddressResponse(PatientAddress address) {
        return new PatientAddressResponse(
                address.getAddressLine(),
                address.getSuburb(),
                address.getState().getCode(),
                address.getPostcode()
        );
    }

    public StateResponse toStateResponse(State state) {
        return new StateResponse(state.getCode(), state.getName());
    }
}
