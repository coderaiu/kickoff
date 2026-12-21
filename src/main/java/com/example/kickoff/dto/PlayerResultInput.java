package com.example.kickoff.dto;

public class PlayerResultInput {
    private Integer registrationId;
    private Integer playerId;
    private String playerName;
    private Integer goalsScored;
    private Double matchRating;

    public PlayerResultInput() {}

    public Integer getRegistrationId() { return registrationId; }
    public void setRegistrationId(Integer registrationId) { this.registrationId = registrationId; }

    public Integer getPlayerId() { return playerId; }
    public void setPlayerId(Integer playerId) { this.playerId = playerId; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public Integer getGoalsScored() { return goalsScored; }
    public void setGoalsScored(Integer goalsScored) { this.goalsScored = goalsScored; }

    public Double getMatchRating() { return matchRating; }
    public void setMatchRating(Double matchRating) { this.matchRating = matchRating; }
}
