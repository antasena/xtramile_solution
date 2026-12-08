package com.antasena.solution.service;

import com.antasena.solution.domain.IdentifierType;
import com.antasena.solution.domain.SourceSystem;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MasterDataService {
    private final Map<String, SourceSystem> sourceSystems = new ConcurrentHashMap<String, SourceSystem>();
    private final Map<String, IdentifierType> identifierTypes = new ConcurrentHashMap<String, IdentifierType>();

    public SourceSystem createSourceSystem(SourceSystem sourceSystem) {
        validateSourceSystem(sourceSystem);

        SourceSystem existingSourceSystem = sourceSystems.putIfAbsent(
            sourceSystem.sourceSystemCode(),
            sourceSystem
        );
        if (existingSourceSystem != null) {
            throw new IllegalArgumentException("source system already exists: " + sourceSystem.sourceSystemCode());
        }
        return sourceSystem;
    }

    public IdentifierType createIdentifierType(IdentifierType identifierType) {
        validateIdentifierType(identifierType);

        IdentifierType existingIdentifierType = identifierTypes.putIfAbsent(
            identifierType.identifierTypeCode(),
            identifierType
        );
        if (existingIdentifierType != null) {
            throw new IllegalArgumentException("identifier type already exists: " + identifierType.identifierTypeCode());
        }
        return identifierType;
    }

    public Optional<SourceSystem> getSourceSystem(String sourceSystemCode) {
        return Optional.ofNullable(sourceSystems.get(
            Objects.requireNonNull(sourceSystemCode, "sourceSystemCode is required")
        ));
    }

    public Optional<IdentifierType> getIdentifierType(String identifierTypeCode) {
        return Optional.ofNullable(identifierTypes.get(
            Objects.requireNonNull(identifierTypeCode, "identifierTypeCode is required")
        ));
    }

    private void validateSourceSystem(SourceSystem sourceSystem) {
        Objects.requireNonNull(sourceSystem, "sourceSystem is required");
        validateRequiredCode(sourceSystem.sourceSystemCode(), "sourceSystemCode");
        Objects.requireNonNull(sourceSystem.name(), "name is required");
    }

    private void validateIdentifierType(IdentifierType identifierType) {
        Objects.requireNonNull(identifierType, "identifierType is required");
        validateRequiredCode(identifierType.identifierTypeCode(), "identifierTypeCode");
        Objects.requireNonNull(identifierType.name(), "name is required");
    }

    private void validateRequiredCode(String code, String fieldName) {
        Objects.requireNonNull(code, fieldName + " is required");
        if (code.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }
}
