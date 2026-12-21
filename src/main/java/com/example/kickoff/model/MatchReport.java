package com.example.kickoff.model;

public class MatchReport {
    private final int gameId;
    private final int teamAScore;
    private final int teamBScore;
    private final int totalGoalsRecorded;
    private final int playersRated;

    public MatchReport(int gameId, int teamAScore, int teamBScore, int totalGoalsRecorded, int playersRated) {
        this.gameId = gameId;
        this.teamAScore = teamAScore;
        this.teamBScore = teamBScore;
        this.totalGoalsRecorded = totalGoalsRecorded;
        this.playersRated = playersRated;
    }

    public int getGameId() {
        return gameId;
    }

    public int getTeamAScore() {
        return teamAScore;
    }

    public int getTeamBScore() {
        return teamBScore;
    }

    public int getTotalGoalsRecorded() {
        return totalGoalsRecorded;
    }

    public int getPlayersRated() {
        return playersRated;
    }

    @Override
    public String toString() {
        return "MatchReport{gameId=" + gameId + ", score=" + teamAScore + "-" + teamBScore
                + ", totalGoals=" + totalGoalsRecorded + ", playersRated=" + playersRated + "}";
    }
}
