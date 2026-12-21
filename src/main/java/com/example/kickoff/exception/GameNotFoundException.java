package com.example.kickoff.exception;

public class GameNotFoundException extends ResourceNotFoundException {
    public GameNotFoundException(int gameId) {
        super("Game not found with ID: " + gameId);
    }
}
