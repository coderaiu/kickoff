package com.example.kickoff.model;

import java.util.Comparator;

// Strategy Pattern: interchangeable Comparator<Player> strategies for leaderboard sorting
public final class PlayerComparators {

    public static final Comparator<Player> BY_GOALS_DESC = Comparator
            .comparingInt(Player::getTotalGoals).reversed()
            .thenComparing(Comparator.comparingDouble(Player::getAverageRating).reversed())
            .thenComparing(p -> safeLower(p.getName()));

    public static final Comparator<Player> BY_GAMES_DESC = Comparator
            .comparingInt(Player::getGamesPlayed).reversed()
            .thenComparing(Comparator.comparingDouble(Player::getAverageRating).reversed())
            .thenComparing(p -> safeLower(p.getName()));

    public static final Comparator<Player> BY_SQUAD_ASC = Comparator
            .comparingInt(p -> p.getSquadNumber() == null ? Integer.MAX_VALUE : p.getSquadNumber());

    public static final Comparator<Player> BY_NAME_ASC = Comparator
            .comparing(p -> safeLower(p.getName()));

    private PlayerComparators() {}

    public static Comparator<Player> resolve(String sortKey) {
        if (sortKey == null) return Comparator.naturalOrder();
        return switch (sortKey.toLowerCase()) {
            case "goals" -> BY_GOALS_DESC;
            case "games" -> BY_GAMES_DESC;
            case "squad" -> BY_SQUAD_ASC;
            case "name" -> BY_NAME_ASC;
            default -> Comparator.naturalOrder(); // rating DESC via Player.compareTo
        };
    }

    private static String safeLower(String value) {
        return value == null ? "" : value.toLowerCase();
    }
}
