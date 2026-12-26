package com.example.kickoff.repository;

import com.example.kickoff.model.Game;
import com.example.kickoff.exception.GameNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcGameRepository implements GameRepository {

    private static final String BASE_SELECT = """
            SELECT g.id, g.title, g.pitch_id, g.organizer_id, g.game_date, g.max_players,
                   g.fee_per_player, g.status, g.team_a_score, g.team_b_score,
                   p.name AS pitch_name, o.name AS organizer_name,
                   COALESCE(SUM(CASE WHEN r.reg_status = 'JOINED' THEN 1 ELSE 0 END), 0) AS joined_count,
                   COALESCE(SUM(CASE WHEN r.reg_status = 'WAITLIST' THEN 1 ELSE 0 END), 0) AS waitlist_count
            FROM games g
            JOIN pitches p ON g.pitch_id = p.id
            JOIN organizers o ON g.organizer_id = o.id
            LEFT JOIN game_registrations r ON g.id = r.game_id
            """;

    private static final String BASE_GROUP_BY = """
            GROUP BY g.id, g.title, g.pitch_id, g.organizer_id, g.game_date, g.max_players,
                     g.fee_per_player, g.status, g.team_a_score, g.team_b_score,
                     p.name, o.name
            ORDER BY g.game_date DESC, g.id DESC
            """;

    private static final RowMapper<Game> GAME_ROW_MAPPER = (rs, rowNum) -> {
        Game game = new Game();
        game.setId(rs.getInt("id"));
        game.setTitle(rs.getString("title"));
        game.setPitchId(rs.getInt("pitch_id"));
        game.setOrganizerId(rs.getInt("organizer_id"));
        Timestamp ts = rs.getTimestamp("game_date");
        if (ts != null) {
            game.setGameDate(ts.toLocalDateTime());
        }
        game.setMaxPlayers(rs.getInt("max_players"));
        game.setFeePerPlayer(scale(rs.getBigDecimal("fee_per_player")));
        game.setStatus(rs.getString("status"));
        Object scoreA = rs.getObject("team_a_score");
        Object scoreB = rs.getObject("team_b_score");
        game.setTeamAScore(scoreA == null ? null : ((Number) scoreA).intValue());
        game.setTeamBScore(scoreB == null ? null : ((Number) scoreB).intValue());
        game.setPitchName(rs.getString("pitch_name"));
        game.setOrganizerName(rs.getString("organizer_name"));
        game.setJoinedCount(rs.getInt("joined_count"));
        game.setWaitlistCount(rs.getInt("waitlist_count"));
        return game;
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcGameRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Game> findAll() {
        return jdbcTemplate.query(BASE_SELECT + BASE_GROUP_BY, GAME_ROW_MAPPER);
    }

    @Override
    public List<Game> findFiltered(Integer pitchId, String status) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (pitchId != null && pitchId > 0) {
            sql.append(" AND g.pitch_id = ? ");
            params.add(pitchId);
        }
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            sql.append(" AND g.status = ? ");
            params.add(status.trim().toUpperCase());
        }
        sql.append(BASE_GROUP_BY);
        return jdbcTemplate.query(sql.toString(), GAME_ROW_MAPPER, params.toArray());
    }

    @Override
    public Optional<Game> findById(int id) {
        String sql = BASE_SELECT + " WHERE g.id = ? " + BASE_GROUP_BY;
        List<Game> list = jdbcTemplate.query(sql, GAME_ROW_MAPPER, id);
        return list.stream().findFirst();
    }

    @Override
    public void lockById(int id) {
        boolean found = jdbcTemplate.query(
                "SELECT id FROM games WHERE id = ? FOR UPDATE",
                (ResultSetExtractor<Boolean>) rs -> rs.next(),
                id);
        if (!found) {
            throw new GameNotFoundException(id);
        }
    }

    @Override
    public Game save(Game game) {
        String sql = """
                INSERT INTO games (title, pitch_id, organizer_id, game_date, max_players, fee_per_player, status, team_a_score, team_b_score)
                VALUES (?, ?, ?, ?, ?, ?, ?, NULL, NULL)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, game.getTitle());
            ps.setInt(2, game.getPitchId());
            ps.setInt(3, game.getOrganizerId());
            ps.setTimestamp(4, Timestamp.valueOf(game.getGameDate()));
            ps.setInt(5, game.getMaxPlayers());
            ps.setBigDecimal(6, scale(game.getFeePerPlayer()));
            ps.setString(7, game.getStatus());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            game.setId(keyHolder.getKey().intValue());
        }
        return game;
    }

    @Override
    public void update(Game game) {
        jdbcTemplate.update("""
                UPDATE games
                SET title = ?, pitch_id = ?, organizer_id = ?, game_date = ?, max_players = ?, fee_per_player = ?, status = ?
                WHERE id = ?
                """,
                game.getTitle(), game.getPitchId(), game.getOrganizerId(),
                Timestamp.valueOf(game.getGameDate()), game.getMaxPlayers(),
                scale(game.getFeePerPlayer()), game.getStatus(), game.getId());
    }

    @Override
    public void updateStatus(int gameId, String status) {
        jdbcTemplate.update("UPDATE games SET status = ? WHERE id = ?", status, gameId);
    }

    @Override
    public void updateScoresAndStatus(int gameId, int teamAScore, int teamBScore, String status) {
        jdbcTemplate.update(
                "UPDATE games SET team_a_score = ?, team_b_score = ?, status = ? WHERE id = ?",
                teamAScore, teamBScore, status, gameId);
    }

    @Override
    public void deleteById(int id) {
        jdbcTemplate.update("DELETE FROM games WHERE id = ?", id);
    }

    private static BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
