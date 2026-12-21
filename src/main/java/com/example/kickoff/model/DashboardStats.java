package com.example.kickoff.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DashboardStats {
    private int totalGames;
    private int openGames;
    private int fullGames;
    private int completedGames;
    private int cancelledGames;
    private int totalGoals;
    private double averageRating;
    private BigDecimal minFee = zero();
    private BigDecimal maxFee = zero();
    private BigDecimal expectedRevenue = zero();
    private BigDecimal collectedRevenue = zero();

    private static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }

    public int getOpenGames() { return openGames; }
    public void setOpenGames(int openGames) { this.openGames = openGames; }

    public int getFullGames() { return fullGames; }
    public void setFullGames(int fullGames) { this.fullGames = fullGames; }

    public int getCompletedGames() { return completedGames; }
    public void setCompletedGames(int completedGames) { this.completedGames = completedGames; }

    public int getCancelledGames() { return cancelledGames; }
    public void setCancelledGames(int cancelledGames) { this.cancelledGames = cancelledGames; }

    public int getTotalGoals() { return totalGoals; }
    public void setTotalGoals(int totalGoals) { this.totalGoals = totalGoals; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public BigDecimal getMinFee() { return minFee; }
    public void setMinFee(BigDecimal minFee) { this.minFee = minFee == null ? zero() : minFee.setScale(2, RoundingMode.HALF_UP); }

    public BigDecimal getMaxFee() { return maxFee; }
    public void setMaxFee(BigDecimal maxFee) { this.maxFee = maxFee == null ? zero() : maxFee.setScale(2, RoundingMode.HALF_UP); }

    public BigDecimal getExpectedRevenue() { return expectedRevenue; }
    public void setExpectedRevenue(BigDecimal expectedRevenue) { this.expectedRevenue = expectedRevenue == null ? zero() : expectedRevenue.setScale(2, RoundingMode.HALF_UP); }

    public BigDecimal getCollectedRevenue() { return collectedRevenue; }
    public void setCollectedRevenue(BigDecimal collectedRevenue) { this.collectedRevenue = collectedRevenue == null ? zero() : collectedRevenue.setScale(2, RoundingMode.HALF_UP); }
}
