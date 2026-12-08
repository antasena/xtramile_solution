package com.antasena.patient.exception;

public class InvalidStateException extends RuntimeException {

    public InvalidStateException(String stateCode) {
        super("Invalid state: " + stateCode);
    }
}
