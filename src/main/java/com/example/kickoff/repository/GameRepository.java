package com.example.kickoff.repository;

import com.example.kickoff.model.Game;

import java.util.List;
import java.util.Optional;

public interface GameRepository {
    List<Game> findAll();
    List<Game> findFiltered(Integer pitchId, String status);
    Optional<Game> findById(int id);
    void lockById(int id);
    Game save(Game game);
    void update(Game game);
    void updateStatus(int gameId, String status);
    void updateScoresAndStatus(int gameId, int teamAScore, int teamBScore, String status);
    void deleteById(int id);
}
