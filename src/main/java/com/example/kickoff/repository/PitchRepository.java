package com.example.kickoff.repository;

import com.example.kickoff.model.Pitch;

import java.util.List;
import java.util.Optional;

public interface PitchRepository {
    List<Pitch> findAll();
    Optional<Pitch> findById(int id);
    Pitch save(Pitch pitch);
    void update(Pitch pitch);
    void deleteById(int id);
    int countGamesByPitchId(int pitchId);
}
