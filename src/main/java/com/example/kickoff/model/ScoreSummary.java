package com.example.kickoff.model;

// Composition value object owned strictly by a Game instance
public class ScoreSummary {
    private Integer teamAScore;
    private Integer teamBScore;

    public ScoreSummary() {}

    public ScoreSummary(Integer teamAScore, Integer teamBScore) {
        this.teamAScore = teamAScore;
        this.teamBScore = teamBScore;
    }

    public boolean isRecorded() {
        return teamAScore != null && teamBScore != null;
    }

    public String getFormattedScore() {
        return isRecorded() ? teamAScore + " - " + teamBScore : "—";
    }

    public Integer getTeamAScore() {
        return teamAScore;
    }

    public void setTeamAScore(Integer teamAScore) {
        this.teamAScore = teamAScore;
    }

    public Integer getTeamBScore() {
        return teamBScore;
    }

    public void setTeamBScore(Integer teamBScore) {
        this.teamBScore = teamBScore;
    }

    @Override
    public String toString() {
        return "ScoreSummary{" + getFormattedScore() + "}";
    }
}
