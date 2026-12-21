package com.example.kickoff.service;

import org.springframework.stereotype.Component;

@Component
public class StandardRatingTierStrategy implements RatingTierStrategy {

    @Override
    public String determineTier(double averageRating, int completedMatchCount) {
        if (completedMatchCount <= 0) {
            return "BRONZE";
        }
        if (averageRating >= 8.0) {
            return "GOLD";
        }
        if (averageRating >= 7.0) {
            return "SILVER";
        }
        return "BRONZE";
    }
}
