package com.example.kickoff.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class GameForm {
    private Integer id;
    private String title;
    private Integer pitchId;
    private Integer organizerId;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime gameDate;

    private Integer maxPlayers;
    private BigDecimal feePerPlayer;

    public GameForm() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getPitchId() { return pitchId; }
    public void setPitchId(Integer pitchId) { this.pitchId = pitchId; }

    public Integer getOrganizerId() { return organizerId; }
    public void setOrganizerId(Integer organizerId) { this.organizerId = organizerId; }

    public LocalDateTime getGameDate() { return gameDate; }
    public void setGameDate(LocalDateTime gameDate) { this.gameDate = gameDate; }

    public Integer getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(Integer maxPlayers) { this.maxPlayers = maxPlayers; }

    public BigDecimal getFeePerPlayer() { return feePerPlayer; }
    public void setFeePerPlayer(BigDecimal feePerPlayer) { this.feePerPlayer = feePerPlayer; }
}
