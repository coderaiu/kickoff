package com.example.kickoff.service;

// Strategy Pattern: defines how a player's rating tier is calculated from completed matches
public interface RatingTierStrategy {
    String determineTier(double averageRating, int completedMatchCount);
}
