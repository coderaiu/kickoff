package com.example.kickoff.repository;

import com.example.kickoff.model.GameRegistration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcRegistrationRepository implements RegistrationRepository {

    private static final String BASE_SELECT = """
            SELECT r.id, r.game_id, r.player_id, r.reg_status, r.paid, r.joined_at,
                   r.goals_scored, r.match_rating,
                   p.name AS player_name, p.player_position, p.squad_number, p.rating_tier
            FROM game_registrations r
            JOIN players p ON r.player_id = p.id
            """;

    private static final RowMapper<GameRegistration> REG_ROW_MAPPER = (rs, rowNum) -> {
        GameRegistration reg = new GameRegistration();
        reg.setId(rs.getInt("id"));
        reg.setGameId(rs.getInt("game_id"));
        reg.setPlayerId(rs.getInt("player_id"));
        reg.setRegStatus(rs.getString("reg_status"));
        reg.setPaid(rs.getBoolean("paid"));
        Timestamp ts = rs.getTimestamp("joined_at");
        if (ts != null) {
            reg.setJoinedAt(ts.toLocalDateTime());
        }
        reg.setGoalsScored(rs.getInt("goals_scored"));
        Object ratingObj = rs.getObject("match_rating");
        reg.setMatchRating(ratingObj == null ? null : ((Number) ratingObj).doubleValue());
        reg.setPlayerName(rs.getString("player_name"));
        reg.setPlayerPosition(rs.getString("player_position"));
        reg.setSquadNumber(rs.getInt("squad_number"));
        reg.setRatingTier(rs.getString("rating_tier"));
        return reg;
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcRegistrationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<GameRegistration> findByGameIdAndStatusOrdered(int gameId, String status) {
        String sql = BASE_SELECT + " WHERE r.game_id = ? AND r.reg_status = ? ORDER BY r.joined_at ASC, r.id ASC";
        return jdbcTemplate.query(sql, REG_ROW_MAPPER, gameId, status);
    }

    @Override
    public Optional<GameRegistration> findById(int regId) {
        String sql = BASE_SELECT + " WHERE r.id = ?";
        List<GameRegistration> list = jdbcTemplate.query(sql, REG_ROW_MAPPER, regId);
        return list.stream().findFirst();
    }

    @Override
    public Optional<GameRegistration> findByGameIdAndPlayerId(int gameId, int playerId) {
        String sql = BASE_SELECT + " WHERE r.game_id = ? AND r.player_id = ?";
        List<GameRegistration> list = jdbcTemplate.query(sql, REG_ROW_MAPPER, gameId, playerId);
        return list.stream().findFirst();
    }

    @Override
    public int countByGameIdAndStatus(int gameId, String status) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM game_registrations WHERE game_id = ? AND reg_status = ?",
                Integer.class, gameId, status);
        return count == null ? 0 : count;
    }

    @Override
    public int countByPlayerId(int playerId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM game_registrations WHERE player_id = ?",
                Integer.class, playerId);
        return count == null ? 0 : count;
    }

    @Override
    public void save(int gameId, int playerId, String regStatus) {
        jdbcTemplate.update(
                "INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) " +
                        "VALUES (?, ?, ?, FALSE, CURRENT_TIMESTAMP, 0, NULL)",
                gameId, playerId, regStatus);
    }

    @Override
    public void reactivate(int regId, String regStatus) {
        jdbcTemplate.update(
                "UPDATE game_registrations SET reg_status = ?, paid = FALSE, joined_at = CURRENT_TIMESTAMP, " +
                        "goals_scored = 0, match_rating = NULL WHERE id = ?",
                regStatus, regId);
    }

    @Override
    public void updateStatus(int regId, String regStatus) {
        if ("CANCELLED".equals(regStatus)) {
            jdbcTemplate.update(
                    "UPDATE game_registrations SET reg_status = ?, paid = FALSE WHERE id = ?",
                    regStatus, regId);
        } else {
            jdbcTemplate.update(
                    "UPDATE game_registrations SET reg_status = ? WHERE id = ?",
                    regStatus, regId);
        }
    }

    @Override
    public void updatePaid(int regId, boolean paid) {
        jdbcTemplate.update("UPDATE game_registrations SET paid = ? WHERE id = ?", paid, regId);
    }

    @Override
    public void updateStats(int regId, int goalsScored, double matchRating) {
        jdbcTemplate.update(
                "UPDATE game_registrations SET goals_scored = ?, match_rating = ? WHERE id = ?",
                goalsScored, matchRating, regId);
    }
}
