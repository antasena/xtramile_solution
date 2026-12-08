package com.antasena.solution.service;

import com.antasena.solution.domain.MatchDecision;
import com.antasena.solution.domain.Patient;
import com.antasena.solution.util.Util;

import java.time.LocalDate;
import java.util.Objects;

public class PatientMatchingService {
    private static final int EXACT_DOB_WEIGHT = 30;
    private static final int TWO_DOB_COMPONENTS_WEIGHT = 15;
    private static final int ONE_DOB_COMPONENT_WEIGHT = 10;
    private static final int NAME_COMPONENT_WEIGHT = 20;
    private static final int PHONE_WEIGHT = 15;
    private static final int EMAIL_WEIGHT = 15;

    private static final int AUTO_MATCH_WEIGHT = 85;
    private static final int AUTO_MATCH_COUNT = 3;
    private static final int REVIEW_WEIGHT = 50;
    private static final int REVIEW_COUNT = 2;

    public record PatientMatchInput(Patient patient, String phone, String email) {
    }

    public MatchDecision comparePatient(PatientMatchInput input1, PatientMatchInput input2) {
        validateInput(input1, "input1");
        validateInput(input2, "input2");

        Patient patient1 = input1.patient();
        Patient patient2 = input2.patient();

        int totalWeight = 0;
        int exactMatchCount = 0;

        int dateOfBirthWeight = dateOfBirthWeight(patient1.dateOfBirth(), patient2.dateOfBirth());
        totalWeight += dateOfBirthWeight;
        if (dateOfBirthWeight == EXACT_DOB_WEIGHT) {
            exactMatchCount++;
        }

        String normalizedLastName1 = Util.normalizeName(patient1.lastName());
        String normalizedLastName2 = Util.normalizeName(patient2.lastName());
        boolean firstNameMatches = valuesMatch(
            Util.normalizeName(patient1.firstName()),
            Util.normalizeName(patient2.firstName())
        );
        boolean lastNameMatches = valuesMatch(normalizedLastName1, normalizedLastName2);
        boolean bothSingleNames = normalizedLastName1 == null && normalizedLastName2 == null;

        if (firstNameMatches && (lastNameMatches || bothSingleNames)) {
            totalWeight += 2 * NAME_COMPONENT_WEIGHT;
            exactMatchCount++;
        } else {
            if (firstNameMatches) {
                totalWeight += NAME_COMPONENT_WEIGHT;
            }
            if (lastNameMatches) {
                totalWeight += NAME_COMPONENT_WEIGHT;
            }
        }

        if (valuesMatch(Util.normalizePhone(input1.phone()), Util.normalizePhone(input2.phone()))) {
            totalWeight += PHONE_WEIGHT;
            exactMatchCount++;
        }

        if (valuesMatch(Util.normalizeEmail(input1.email()), Util.normalizeEmail(input2.email()))) {
            totalWeight += EMAIL_WEIGHT;
            exactMatchCount++;
        }

        return decide(totalWeight, exactMatchCount);
    }

    private static void validateInput(PatientMatchInput input, String parameterName) {
        Objects.requireNonNull(input, parameterName + " is required");
        Objects.requireNonNull(input.patient(), parameterName + ".patient is required");
    }

    private static int dateOfBirthWeight(LocalDate dateOfBirth1, LocalDate dateOfBirth2) {
        if (dateOfBirth1 == null || dateOfBirth2 == null) {
            return 0;
        }
        if (dateOfBirth1.equals(dateOfBirth2)) {
            return EXACT_DOB_WEIGHT;
        }

        int matchingComponents = 0;
        if (dateOfBirth1.getYear() == dateOfBirth2.getYear()) {
            matchingComponents++;
        }
        if (dateOfBirth1.getMonth() == dateOfBirth2.getMonth()) {
            matchingComponents++;
        }
        if (dateOfBirth1.getDayOfMonth() == dateOfBirth2.getDayOfMonth()) {
            matchingComponents++;
        }

        if (matchingComponents == 2) {
            return TWO_DOB_COMPONENTS_WEIGHT;
        }
        if (matchingComponents == 1) {
            return ONE_DOB_COMPONENT_WEIGHT;
        }
        return 0;
    }

    private static MatchDecision decide(int totalWeight, int exactMatchCount) {
        if (totalWeight >= AUTO_MATCH_WEIGHT && exactMatchCount >= AUTO_MATCH_COUNT) {
            return MatchDecision.AUTO_MATCH;
        }
        if (totalWeight >= REVIEW_WEIGHT || exactMatchCount >= REVIEW_COUNT) {
            return MatchDecision.REVIEW;
        }
        return MatchDecision.NO_MATCH;
    }

    private static boolean valuesMatch(String value1, String value2) {
        return value1 != null && value1.equals(value2);
    }
}
