package com.example.kickoff.exception;

public class GameAlreadyClosedException extends BusinessRuleException {
    public GameAlreadyClosedException(String message) {
        super(message);
    }
}
