package com.example.kickoff.model;

import java.time.LocalDateTime;

public class GameRegistration {
    private Integer id;
    private Integer gameId;
    private Integer playerId;
    private String regStatus;
    private boolean paid;
    private LocalDateTime joinedAt;
    private int goalsScored;
    private Double matchRating;

    // Joined player fields for templates
    private String playerName;
    private String playerPosition;
    private Integer squadNumber;
    private String ratingTier;

    public GameRegistration() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getGameId() {
        return gameId;
    }

    public void setGameId(Integer gameId) {
        this.gameId = gameId;
    }

    public Integer getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Integer playerId) {
        this.playerId = playerId;
    }

    public String getRegStatus() {
        return regStatus;
    }

    public void setRegStatus(String regStatus) {
        this.regStatus = regStatus;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public int getGoalsScored() {
        return goalsScored;
    }

    public void setGoalsScored(int goalsScored) {
        this.goalsScored = goalsScored;
    }

    public Double getMatchRating() {
        return matchRating;
    }

    public void setMatchRating(Double matchRating) {
        this.matchRating = matchRating;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getPlayerPosition() {
        return playerPosition;
    }

    public void setPlayerPosition(String playerPosition) {
        this.playerPosition = playerPosition;
    }

    public Integer getSquadNumber() {
        return squadNumber;
    }

    public void setSquadNumber(Integer squadNumber) {
        this.squadNumber = squadNumber;
    }

    public String getRatingTier() {
        return ratingTier;
    }

    public void setRatingTier(String ratingTier) {
        this.ratingTier = ratingTier;
    }

    // Equality is based strictly on persisted primary key id so unsaved registrations (id == null or <= 0) never collide.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GameRegistration other = (GameRegistration) o;
        return id != null && id > 0 && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "GameRegistration{id=" + id + ", gameId=" + gameId + ", playerId=" + playerId
                + ", regStatus='" + regStatus + "', paid=" + paid + ", goalsScored=" + goalsScored
                + ", matchRating=" + matchRating + "}";
    }
}
