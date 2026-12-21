package com.example.kickoff.repository;

import com.example.kickoff.model.GameRegistration;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository {
    List<GameRegistration> findByGameIdAndStatusOrdered(int gameId, String status);
    Optional<GameRegistration> findById(int regId);
    Optional<GameRegistration> findByGameIdAndPlayerId(int gameId, int playerId);
    int countByGameIdAndStatus(int gameId, String status);
    int countByPlayerId(int playerId);
    void save(int gameId, int playerId, String regStatus);
    void reactivate(int regId, String regStatus);
    void updateStatus(int regId, String regStatus);
    void updatePaid(int regId, boolean paid);
    void updateStats(int regId, int goalsScored, double matchRating);
}
