package com.example.kickoff.repository;

import com.example.kickoff.model.Pitch;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPitchRepository implements PitchRepository {

    private static final RowMapper<Pitch> PITCH_ROW_MAPPER = (rs, rowNum) -> {
        Pitch pitch = new Pitch();
        pitch.setId(rs.getInt("id"));
        pitch.setName(rs.getString("name"));
        pitch.setSurfaceType(rs.getString("surface_type"));
        pitch.setCapacity(rs.getInt("capacity"));
        pitch.setHourlyPrice(scale(rs.getBigDecimal("hourly_price")));
        return pitch;
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcPitchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Pitch> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, surface_type, capacity, hourly_price FROM pitches ORDER BY id",
                PITCH_ROW_MAPPER);
    }

    @Override
    public Optional<Pitch> findById(int id) {
        List<Pitch> list = jdbcTemplate.query(
                "SELECT id, name, surface_type, capacity, hourly_price FROM pitches WHERE id = ?",
                PITCH_ROW_MAPPER, id);
        return list.stream().findFirst();
    }

    @Override
    public Pitch save(Pitch pitch) {
        String sql = "INSERT INTO pitches (name, surface_type, capacity, hourly_price) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, pitch.getName());
            ps.setString(2, pitch.getSurfaceType());
            ps.setInt(3, pitch.getCapacity());
            ps.setBigDecimal(4, scale(pitch.getHourlyPrice()));
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            pitch.setId(keyHolder.getKey().intValue());
        }
        return pitch;
    }

    @Override
    public void update(Pitch pitch) {
        jdbcTemplate.update(
                "UPDATE pitches SET name = ?, surface_type = ?, capacity = ?, hourly_price = ? WHERE id = ?",
                pitch.getName(), pitch.getSurfaceType(), pitch.getCapacity(),
                scale(pitch.getHourlyPrice()), pitch.getId());
    }

    @Override
    public void deleteById(int id) {
        jdbcTemplate.update("DELETE FROM pitches WHERE id = ?", id);
    }

    @Override
    public int countGamesByPitchId(int pitchId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM games WHERE pitch_id = ?",
                Integer.class, pitchId);
        return count == null ? 0 : count;
    }

    private static BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
