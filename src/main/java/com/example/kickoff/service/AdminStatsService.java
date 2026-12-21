package com.example.kickoff.service;

import com.example.kickoff.model.DashboardStats;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class AdminStatsService {

    private final JdbcTemplate jdbcTemplate;

    public AdminStatsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public DashboardStats getDashboardStats() {
        // CANCELLED games are explicitly excluded from MIN/MAX fee stats and expected/collected revenue sums.
        String gameSql = """
                SELECT COUNT(*) AS total_games,
                       COALESCE(SUM(CASE WHEN status = 'OPEN' THEN 1 ELSE 0 END), 0) AS open_games,
                       COALESCE(SUM(CASE WHEN status = 'FULL' THEN 1 ELSE 0 END), 0) AS full_games,
                       COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completed_games,
                       COALESCE(SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelled_games,
                       COALESCE(MIN(CASE WHEN status <> 'CANCELLED' THEN fee_per_player END), 0.00) AS min_fee,
                       COALESCE(MAX(CASE WHEN status <> 'CANCELLED' THEN fee_per_player END), 0.00) AS max_fee
                FROM games
                """;

        // Revenue aggregates exclude status = 'CANCELLED' so cancelled games never inflate expected or collected totals.
        String revSql = """
                SELECT COALESCE(SUM(CASE WHEN g.status = 'COMPLETED' AND r.reg_status = 'JOINED' THEN r.goals_scored ELSE 0 END), 0) AS total_goals,
                       COALESCE(AVG(CASE WHEN g.status = 'COMPLETED' AND r.reg_status = 'JOINED' THEN r.match_rating END), 0.0) AS avg_rating,
                       COALESCE(SUM(CASE WHEN g.status <> 'CANCELLED' AND r.reg_status = 'JOINED' THEN g.fee_per_player ELSE 0 END), 0.00) AS expected_rev,
                       COALESCE(SUM(CASE WHEN g.status <> 'CANCELLED' AND r.reg_status = 'JOINED' AND r.paid = TRUE THEN g.fee_per_player ELSE 0 END), 0.00) AS collected_rev
                FROM games g
                LEFT JOIN game_registrations r ON g.id = r.game_id
                """;

        DashboardStats stats = new DashboardStats();
        jdbcTemplate.query(gameSql, rs -> {
            stats.setTotalGames(rs.getInt("total_games"));
            stats.setOpenGames(rs.getInt("open_games"));
            stats.setFullGames(rs.getInt("full_games"));
            stats.setCompletedGames(rs.getInt("completed_games"));
            stats.setCancelledGames(rs.getInt("cancelled_games"));
            stats.setMinFee(scale(rs.getBigDecimal("min_fee")));
            stats.setMaxFee(scale(rs.getBigDecimal("max_fee")));
        });

        jdbcTemplate.query(revSql, rs -> {
            stats.setTotalGoals(rs.getInt("total_goals"));
            stats.setAverageRating(Math.round(rs.getDouble("avg_rating") * 100.0) / 100.0);
            stats.setExpectedRevenue(scale(rs.getBigDecimal("expected_rev")));
            stats.setCollectedRevenue(scale(rs.getBigDecimal("collected_rev")));
        });
        return stats;
    }

    private static BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
