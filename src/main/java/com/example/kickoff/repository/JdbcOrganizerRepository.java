package com.example.kickoff.repository;

import com.example.kickoff.model.Organizer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcOrganizerRepository implements OrganizerRepository {

    private static final RowMapper<Organizer> ORGANIZER_ROW_MAPPER = (rs, rowNum) -> {
        Organizer org = new Organizer();
        org.setId(rs.getInt("id"));
        org.setName(rs.getString("name"));
        org.setPhone(rs.getString("phone"));
        org.setRoleTitle(rs.getString("role_title"));
        BigDecimal fee = rs.getBigDecimal("fee_per_game");
        org.setFeePerGame((fee == null ? BigDecimal.ZERO : fee).setScale(2, RoundingMode.HALF_UP));
        return org;
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcOrganizerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Organizer> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, phone, role_title, fee_per_game FROM organizers ORDER BY id",
                ORGANIZER_ROW_MAPPER);
    }

    @Override
    public Optional<Organizer> findById(int id) {
        List<Organizer> list = jdbcTemplate.query(
                "SELECT id, name, phone, role_title, fee_per_game FROM organizers WHERE id = ?",
                ORGANIZER_ROW_MAPPER, id);
        return list.stream().findFirst();
    }
}
