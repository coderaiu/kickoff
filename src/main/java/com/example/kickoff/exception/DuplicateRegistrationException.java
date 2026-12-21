package com.example.kickoff.exception;

public class DuplicateRegistrationException extends BusinessRuleException {
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
