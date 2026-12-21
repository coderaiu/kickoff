package com.example.kickoff.repository;

import com.example.kickoff.model.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository {
    List<Player> findAll();
    List<Player> findAllWithStats();
    Optional<Player> findById(int id);
    Optional<Player> findBySquadNumber(int squadNumber);
    Player save(Player player);
    void update(Player player);
    void deleteById(int id);
    void updateRatingTier(int playerId, String ratingTier);
    List<Double> findCompletedRatingsByPlayerId(int playerId);
}
