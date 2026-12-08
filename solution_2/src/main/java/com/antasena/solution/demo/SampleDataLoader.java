package com.antasena.solution.demo;

import com.antasena.solution.domain.Gender;
import com.antasena.solution.domain.IdentifierType;
import com.antasena.solution.domain.Patient;
import com.antasena.solution.domain.PatientIdentifier;
import com.antasena.solution.domain.SourceSystem;
import com.antasena.solution.service.MasterDataService;
import com.antasena.solution.service.PatientService;

import java.time.LocalDate;
import java.util.Objects;

public class SampleDataLoader {
    private final MasterDataService masterDataService;
    private final PatientService patientService;

    public SampleDataLoader(MasterDataService masterDataService, PatientService patientService) {
        this.masterDataService = Objects.requireNonNull(masterDataService, "masterDataService is required");
        this.patientService = Objects.requireNonNull(patientService, "patientService is required");
    }

    public SampleData load() {
        SourceSystem hospitalA = masterDataService.createSourceSystem(
            new SourceSystem("HOSPITAL_A", "Hospital A", "Primary hospital system")
        );
        SourceSystem hospitalB = masterDataService.createSourceSystem(
            new SourceSystem("HOSPITAL_B", "Hospital B", "Secondary hospital system")
        );

        IdentifierType phoneType = masterDataService.createIdentifierType(
            new IdentifierType("PHONE", "Phone Number", "Mobile or contact phone number")
        );
        IdentifierType emailType = masterDataService.createIdentifierType(
            new IdentifierType("EMAIL", "Email Address", "Patient contact email address")
        );

        Patient autoMatchPatient1 = patientService.createPatient(
            new Patient("Antasena", "Wahyu", LocalDate.of(1990, 5, 10), Gender.MALE)
        );
        Patient autoMatchPatient2 = patientService.createPatient(
            new Patient("antasena", "WAHYU", LocalDate.of(1990, 5, 10), Gender.MALE)
        );
        Patient reviewPatient1 = patientService.createPatient(
            new Patient("Bima", "Pratama", LocalDate.of(1988, 11, 15), Gender.MALE)
        );
        Patient reviewPatient2 = patientService.createPatient(
            new Patient("Sari", "Pratama", LocalDate.of(1988, 11, 15), Gender.FEMALE)
        );
        Patient noMatchPatient1 = patientService.createPatient(
            new Patient("Dimas", "Saputra", LocalDate.of(1992, 7, 1), Gender.MALE)
        );
        Patient noMatchPatient2 = patientService.createPatient(
            new Patient("Maya", "Lestari", LocalDate.of(1989, 1, 25), Gender.FEMALE)
        );
        Patient singleNamePatient1 = patientService.createPatient(
            new Patient("Sukarno", null, LocalDate.of(1985, 6, 1), Gender.MALE)
        );
        Patient singleNamePatient2 = patientService.createPatient(
            new Patient("sukarno", null, LocalDate.of(1985, 6, 1), Gender.MALE)
        );

        createContactIdentifiers(
            autoMatchPatient1,
            hospitalA,
            phoneType,
            "+62 812-0000-1111",
            emailType,
            "AntasenaWahyu@gmail.com"
        );
        createContactIdentifiers(
            autoMatchPatient2,
            hospitalB,
            phoneType,
            "+62 (812) 0000 1111",
            emailType,
            "ANTASENAWAHYU@GMAIL.COM"
        );
        createContactIdentifiers(
            reviewPatient1,
            hospitalA,
            phoneType,
            "+62 813-1000-2001",
            emailType,
            "bima.pratama@example.com"
        );
        createContactIdentifiers(
            reviewPatient2,
            hospitalB,
            phoneType,
            "+62 813-1000-2002",
            emailType,
            "sari.pratama@example.com"
        );
        createContactIdentifiers(
            noMatchPatient1,
            hospitalA,
            phoneType,
            "+62 821-5000-6001",
            emailType,
            "dimas.saputra@example.com"
        );
        createContactIdentifiers(
            noMatchPatient2,
            hospitalB,
            phoneType,
            "+62 822-7000-8001",
            emailType,
            "maya.lestari@example.com"
        );
        createContactIdentifiers(
            singleNamePatient1,
            hospitalA,
            phoneType,
            "+62 856-1111-2222",
            emailType,
            "sukarno.a@example.com"
        );
        createContactIdentifiers(
            singleNamePatient2,
            hospitalB,
            phoneType,
            "+62 (856) 1111 2222",
            emailType,
            "sukarno.b@example.com"
        );

        return new SampleData(
            hospitalA,
            hospitalB,
            phoneType,
            emailType,
            autoMatchPatient1,
            autoMatchPatient2,
            reviewPatient1,
            reviewPatient2,
            noMatchPatient1,
            noMatchPatient2,
            singleNamePatient1,
            singleNamePatient2
        );
    }

    private void createContactIdentifiers(
        Patient patient,
        SourceSystem sourceSystem,
        IdentifierType phoneType,
        String phone,
        IdentifierType emailType,
        String email
    ) {
        patientService.createPatientIdentifier(new PatientIdentifier(
            patient,
            phoneType,
            phone,
            sourceSystem
        ));
        patientService.createPatientIdentifier(new PatientIdentifier(
            patient,
            emailType,
            email,
            sourceSystem
        ));
    }
}
