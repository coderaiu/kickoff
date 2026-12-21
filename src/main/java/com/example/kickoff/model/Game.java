package com.example.kickoff.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Game implements Payable, Manageable {
    private Integer id;
    private String title;
    private Integer pitchId;
    private Integer organizerId;
    private LocalDateTime gameDate;
    private Integer maxPlayers;
    private BigDecimal feePerPlayer;
    private String status;

    // Composition: Game owns its ScoreSummary lifecycle
    private final ScoreSummary scoreSummary = new ScoreSummary();

    // Association: Game references an existing Pitch and Organizer
    private Pitch pitch;
    private Organizer organizer;

    // Aggregation: Game holds references to Players participating in the roster
    private List<Player> roster = new ArrayList<>();

    // Convenience fields populated via SQL joins for templates
    private String pitchName;
    private String organizerName;
    private int joinedCount;
    private int waitlistCount;

    public Game() {
        this.feePerPlayer = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFee() {
        return feePerPlayer == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : feePerPlayer;
    }

    @Override
    public String getDisplaySummary() {
        return title + " [" + status + "] " + joinedCount + "/" + maxPlayers + " — " + calculateFee() + " KGS";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPitchId() {
        return pitchId;
    }

    public void setPitchId(Integer pitchId) {
        this.pitchId = pitchId;
    }

    public Integer getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Integer organizerId) {
        this.organizerId = organizerId;
    }

    public LocalDateTime getGameDate() {
        return gameDate;
    }

    public void setGameDate(LocalDateTime gameDate) {
        this.gameDate = gameDate;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(Integer maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public BigDecimal getFeePerPlayer() {
        return feePerPlayer;
    }

    public void setFeePerPlayer(BigDecimal feePerPlayer) {
        this.feePerPlayer = (feePerPlayer == null ? BigDecimal.ZERO : feePerPlayer).setScale(2, RoundingMode.HALF_UP);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getTeamAScore() {
        return scoreSummary.getTeamAScore();
    }

    public void setTeamAScore(Integer teamAScore) {
        this.scoreSummary.setTeamAScore(teamAScore);
    }

    public Integer getTeamBScore() {
        return scoreSummary.getTeamBScore();
    }

    public void setTeamBScore(Integer teamBScore) {
        this.scoreSummary.setTeamBScore(teamBScore);
    }

    public ScoreSummary getScoreSummary() {
        return scoreSummary;
    }

    public Pitch getPitch() {
        return pitch;
    }

    public void setPitch(Pitch pitch) {
        this.pitch = pitch;
    }

    public Organizer getOrganizer() {
        return organizer;
    }

    public void setOrganizer(Organizer organizer) {
        this.organizer = organizer;
    }

    public List<Player> getRoster() {
        return roster;
    }

    public void setRoster(List<Player> roster) {
        this.roster = roster == null ? new ArrayList<>() : roster;
    }

    public String getPitchName() {
        return pitchName;
    }

    public void setPitchName(String pitchName) {
        this.pitchName = pitchName;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public void setOrganizerName(String organizerName) {
        this.organizerName = organizerName;
    }

    public int getJoinedCount() {
        return joinedCount;
    }

    public void setJoinedCount(int joinedCount) {
        this.joinedCount = joinedCount;
    }

    public int getWaitlistCount() {
        return waitlistCount;
    }

    public void setWaitlistCount(int waitlistCount) {
        this.waitlistCount = waitlistCount;
    }

    // Equality is based strictly on persisted primary key id so unsaved games (id == null or <= 0) never collide.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Game other = (Game) o;
        return id != null && id > 0 && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Game{id=" + id + ", title='" + title + "', status='" + status
                + "', maxPlayers=" + maxPlayers + ", feePerPlayer=" + feePerPlayer
                + ", score=" + scoreSummary.getFormattedScore() + "}";
    }
}
