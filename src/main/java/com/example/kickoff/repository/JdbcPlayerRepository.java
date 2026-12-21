package com.example.kickoff.repository;

import com.example.kickoff.model.Player;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPlayerRepository implements PlayerRepository {

    // Explicit RowMapper guarantees player_position is always mapped to Player.position (never silently null).
    private static final RowMapper<Player> PLAYER_ROW_MAPPER = (rs, rowNum) -> {
        Player p = new Player();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setPhone(rs.getString("phone"));
        p.setPosition(rs.getString("player_position"));
        p.setSquadNumber(rs.getInt("squad_number"));
        p.setRatingTier(rs.getString("rating_tier"));
        return p;
    };

    private static final RowMapper<Player> PLAYER_WITH_STATS_MAPPER = (rs, rowNum) -> {
        Player p = new Player();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setPhone(rs.getString("phone"));
        p.setPosition(rs.getString("player_position"));
        p.setSquadNumber(rs.getInt("squad_number"));
        p.setRatingTier(rs.getString("rating_tier"));
        p.setGamesPlayed(rs.getInt("games_played"));
        p.setTotalGoals(rs.getInt("total_goals"));
        p.setAverageRating(Math.round(rs.getDouble("avg_rating") * 100.0) / 100.0);
        return p;
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcPlayerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Player> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, phone, player_position, squad_number, rating_tier FROM players ORDER BY id",
                PLAYER_ROW_MAPPER);
    }

    @Override
    public List<Player> findAllWithStats() {
        String sql = """
                SELECT p.id, p.name, p.phone, p.player_position, p.squad_number, p.rating_tier,
                       COUNT(CASE WHEN g.status = 'COMPLETED' AND r.reg_status = 'JOINED' THEN 1 END) AS games_played,
                       COALESCE(SUM(CASE WHEN g.status = 'COMPLETED' AND r.reg_status = 'JOINED' THEN r.goals_scored ELSE 0 END), 0) AS total_goals,
                       COALESCE(AVG(CASE WHEN g.status = 'COMPLETED' AND r.reg_status = 'JOINED' THEN r.match_rating END), 0.0) AS avg_rating
                FROM players p
                LEFT JOIN game_registrations r ON p.id = r.player_id
                LEFT JOIN games g ON r.game_id = g.id
                GROUP BY p.id, p.name, p.phone, p.player_position, p.squad_number, p.rating_tier
                ORDER BY avg_rating DESC, total_goals DESC, p.name ASC
                """;
        return jdbcTemplate.query(sql, PLAYER_WITH_STATS_MAPPER);
    }

    @Override
    public Optional<Player> findById(int id) {
        List<Player> list = jdbcTemplate.query(
                "SELECT id, name, phone, player_position, squad_number, rating_tier FROM players WHERE id = ?",
                PLAYER_ROW_MAPPER, id);
        return list.stream().findFirst();
    }

    @Override
    public Optional<Player> findBySquadNumber(int squadNumber) {
        List<Player> list = jdbcTemplate.query(
                "SELECT id, name, phone, player_position, squad_number, rating_tier FROM players WHERE squad_number = ?",
                PLAYER_ROW_MAPPER, squadNumber);
        return list.stream().findFirst();
    }

    @Override
    public Player save(Player player) {
        String sql = "INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        String tier = player.getRatingTier() == null ? "BRONZE" : player.getRatingTier();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, player.getName());
            ps.setString(2, player.getPhone());
            ps.setString(3, player.getPosition());
            ps.setInt(4, player.getSquadNumber());
            ps.setString(5, tier);
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            player.setId(keyHolder.getKey().intValue());
        }
        return player;
    }

    @Override
    public void update(Player player) {
        jdbcTemplate.update(
                "UPDATE players SET name = ?, phone = ?, player_position = ?, squad_number = ? WHERE id = ?",
                player.getName(), player.getPhone(), player.getPosition(), player.getSquadNumber(), player.getId());
    }

    @Override
    public void deleteById(int id) {
        jdbcTemplate.update("DELETE FROM players WHERE id = ?", id);
    }

    @Override
    public void updateRatingTier(int playerId, String ratingTier) {
        jdbcTemplate.update("UPDATE players SET rating_tier = ? WHERE id = ?", ratingTier, playerId);
    }

    @Override
    public List<Double> findCompletedRatingsByPlayerId(int playerId) {
        String sql = """
                SELECT r.match_rating
                FROM game_registrations r
                JOIN games g ON g.id = r.game_id
                WHERE r.player_id = ?
                  AND r.reg_status = 'JOINED'
                  AND g.status = 'COMPLETED'
                  AND r.match_rating IS NOT NULL
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getDouble("match_rating"), playerId);
    }
}
