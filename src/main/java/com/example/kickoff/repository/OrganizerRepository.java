package com.example.kickoff.repository;

import com.example.kickoff.model.Organizer;

import java.util.List;
import java.util.Optional;

public interface OrganizerRepository {
    List<Organizer> findAll();
    Optional<Organizer> findById(int id);
}
