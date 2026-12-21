package com.example.kickoff.exception;

public class PitchNotFoundException extends ResourceNotFoundException {
    public PitchNotFoundException(int pitchId) {
        super("Pitch not found with ID: " + pitchId);
    }
}
