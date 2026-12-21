package com.example.kickoff.exception;

public class PlayerNotFoundException extends ResourceNotFoundException {
    public PlayerNotFoundException(int playerId) {
        super("Player not found with ID: " + playerId);
    }
}
