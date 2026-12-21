package com.example.kickoff.dto;

import java.util.ArrayList;
import java.util.List;

public class FinalizeMatchForm {
    private Integer teamAScore;
    private Integer teamBScore;
    private List<PlayerResultInput> results = new ArrayList<>();

    public FinalizeMatchForm() {}

    public Integer getTeamAScore() { return teamAScore; }
    public void setTeamAScore(Integer teamAScore) { this.teamAScore = teamAScore; }

    public Integer getTeamBScore() { return teamBScore; }
    public void setTeamBScore(Integer teamBScore) { this.teamBScore = teamBScore; }

    public List<PlayerResultInput> getResults() { return results; }
    public void setResults(List<PlayerResultInput> results) { this.results = results == null ? new ArrayList<>() : results; }
}
