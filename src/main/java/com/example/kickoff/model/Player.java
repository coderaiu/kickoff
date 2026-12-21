package com.example.kickoff.model;

public class Player extends Person implements Comparable<Player> {
    private String position;
    private Integer squadNumber;
    private String ratingTier;

    // Derived leaderboard metrics computed by SQL aggregates in JdbcPlayerRepository
    private int gamesPlayed;
    private int totalGoals;
    private double averageRating;

    public Player() {
        super();
        this.ratingTier = "BRONZE";
    }

    public Player(Integer id, String name, String phone, String position, Integer squadNumber, String ratingTier) {
        super(id, name, phone);
        this.position = position;
        this.squadNumber = squadNumber;
        this.ratingTier = ratingTier == null ? "BRONZE" : ratingTier;
    }

    @Override
    public String getRoleLabel() {
        return "Player (" + (position == null ? "—" : position) + ")";
    }

    // Natural ordering sorts leaderboard by averageRating DESC, then totalGoals DESC, then name ASC.
    // Note: equals() inherited from Person checks persisted primary key id, NOT these mutable stat fields.
    @Override
    public int compareTo(Player other) {
        int byRating = Double.compare(other.averageRating, this.averageRating);
        if (byRating != 0) return byRating;
        int byGoals = Integer.compare(other.totalGoals, this.totalGoals);
        if (byGoals != 0) return byGoals;
        String thisName = this.getName() == null ? "" : this.getName();
        String otherName = other.getName() == null ? "" : other.getName();
        return thisName.compareToIgnoreCase(otherName);
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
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

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }

    public int getTotalGoals() {
        return totalGoals;
    }

    public void setTotalGoals(int totalGoals) {
        this.totalGoals = totalGoals;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    @Override
    public String toString() {
        return "Player{id=" + getId() + ", name='" + getName() + "', position='" + position
                + "', squadNumber=" + squadNumber + ", ratingTier='" + ratingTier + "'}";
    }
}
