package com.antasena.solution.demo;

import com.antasena.solution.domain.MatchDecision;
import com.antasena.solution.domain.Patient;
import com.antasena.solution.domain.PatientIdentifier;
import com.antasena.solution.domain.PatientLink;
import com.antasena.solution.service.MasterDataService;
import com.antasena.solution.service.PatientMatchingService;
import com.antasena.solution.service.PatientMatchingService.PatientMatchInput;
import com.antasena.solution.service.PatientService;

public class DemoApplication {
    private static final String PHONE_IDENTIFIER_TYPE = "PHONE";
    private static final String EMAIL_IDENTIFIER_TYPE = "EMAIL";

    public static void main(String[] args) {
        MasterDataService masterDataService = new MasterDataService();
        PatientService patientService = new PatientService();
        PatientMatchingService matchingService = new PatientMatchingService();

        SampleData sampleData = new SampleDataLoader(masterDataService, patientService).load();

        System.out.println("Master Patient Index Demo");
       
        runScenario(
            1,
            "Same person represented with different capitalization and identifier formatting",
            MatchDecision.AUTO_MATCH,
            sampleData.autoMatchPatient1(),
            sampleData.autoMatchPatient2(),
            patientService,
            matchingService
        );
        runScenario(
            2,
            "Different people who share the same date of birth and last name",
            MatchDecision.REVIEW,
            sampleData.reviewPatient1(),
            sampleData.reviewPatient2(),
            patientService,
            matchingService
        );
        runScenario(
            3,
            "Different people with no matching fields",
            MatchDecision.NO_MATCH,
            sampleData.noMatchPatient1(),
            sampleData.noMatchPatient2(),
            patientService,
            matchingService
        );
        runScenario(
            4,
            "Single-name person with the same date of birth and phone number",
            MatchDecision.AUTO_MATCH,
            sampleData.singleNamePatient1(),
            sampleData.singleNamePatient2(),
            patientService,
            matchingService
        );

        System.out.println();
    }

    private static void runScenario(
        int scenarioNumber,
        String description,
        MatchDecision expectedDecision,
        Patient patient1,
        Patient patient2,
        PatientService patientService,
        PatientMatchingService matchingService
    ) {
        PatientMatchInput input1 = matchInputOf(patientService, patient1);
        PatientMatchInput input2 = matchInputOf(patientService, patient2);

        System.out.println();
        System.out.println("Scenario " + scenarioNumber + ": " + description);
        printInput("Input 1", input1);
        printInput("Input 2", input2);

        MatchDecision actualDecision = matchingService.comparePatient(input1, input2);
        System.out.println("Expected decision : " + expectedDecision);
        System.out.println("Actual decision   : " + actualDecision);

        if (actualDecision != expectedDecision) {
            throw new AssertionError(
                "Scenario " + scenarioNumber + " expected " + expectedDecision + " but got " + actualDecision
            );
        }

        if (actualDecision == MatchDecision.AUTO_MATCH) {
            PatientLink patientLink = patientService.createPatientLink(
                new PatientLink(patient1, patient2)
            );
            System.out.println(
                "Created patient link: patient "
                    + patientLink.patient1().patientId()
                    + " <-> patient "
                    + patientLink.patient2().patientId()
            );
        }
    }

    private static PatientMatchInput matchInputOf(PatientService patientService, Patient patient) {
        String phone = null;
        String email = null;
        for (PatientIdentifier identifier : patientService.getPatientIdentifiers(patient)) {
            String identifierTypeCode = identifier.identifierType().identifierTypeCode();
            if (PHONE_IDENTIFIER_TYPE.equals(identifierTypeCode)) {
                phone = identifier.identifierValue();
            } else if (EMAIL_IDENTIFIER_TYPE.equals(identifierTypeCode)) {
                email = identifier.identifierValue();
            }
        }
        return new PatientMatchInput(patient, phone, email);
    }

    private static void printInput(String label, PatientMatchInput input) {
        Patient patient = input.patient();
        System.out.println(
            label
                + ": patientId=" + patient.patientId()
                + ", name=" + fullName(patient)
                + ", dateOfBirth=" + patient.dateOfBirth()
                + ", phone=" + input.phone()
                + ", email=" + input.email()
        );
    }

    private static String fullName(Patient patient) {
        String firstName = patient.firstName() == null ? "" : patient.firstName();
        String lastName = patient.lastName() == null ? "" : patient.lastName();
        return (firstName + " " + lastName).strip();
    }
}
