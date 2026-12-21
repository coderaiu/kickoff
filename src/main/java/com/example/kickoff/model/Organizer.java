package com.example.kickoff.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Organizer extends Person implements Payable, Manageable {
    private String roleTitle;
    private BigDecimal feePerGame;

    public Organizer() {
        super();
        this.feePerGame = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public Organizer(Integer id, String name, String phone, String roleTitle, BigDecimal feePerGame) {
        super(id, name, phone);
        this.roleTitle = roleTitle;
        setFeePerGame(feePerGame);
    }

    @Override
    public String getRoleLabel() {
        return roleTitle == null ? "Organizer" : roleTitle;
    }

    @Override
    public BigDecimal calculateFee() {
        return feePerGame == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : feePerGame;
    }

    @Override
    public String getDisplaySummary() {
        return getName() + " — " + getRoleLabel() + " (" + calculateFee() + " KGS/game)";
    }

    // UML Dependency: Organizer uses MatchReport to validate & summarize match completion
    public String finalizeMatch(MatchReport report) {
        if (report == null || report.getTeamAScore() < 0 || report.getTeamBScore() < 0) {
            throw new IllegalArgumentException("Invalid match report scores.");
        }
        return "Finalized by " + getName() + ": score "
                + report.getTeamAScore() + "-" + report.getTeamBScore()
                + " (" + report.getPlayersRated() + " players rated, "
                + report.getTotalGoalsRecorded() + " goals logged)";
    }

    public String getRoleTitle() {
        return roleTitle;
    }

    public void setRoleTitle(String roleTitle) {
        this.roleTitle = roleTitle;
    }

    public BigDecimal getFeePerGame() {
        return feePerGame;
    }

    public void setFeePerGame(BigDecimal feePerGame) {
        this.feePerGame = (feePerGame == null ? BigDecimal.ZERO : feePerGame).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return "Organizer{id=" + getId() + ", name='" + getName() + "', roleTitle='" + roleTitle
                + "', feePerGame=" + feePerGame + "}";
    }
}
