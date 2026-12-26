package com.example.kickoff.service;

import com.example.kickoff.exception.BusinessRuleException;
import com.example.kickoff.exception.PitchNotFoundException;
import com.example.kickoff.model.Pitch;
import com.example.kickoff.repository.PitchRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;

@Service
public class PitchService {

    private static final Set<String> VALID_SURFACES = Set.of("INDOOR", "OUTDOOR");

    private final PitchRepository pitchRepository;
    private final JdbcTemplate jdbcTemplate;

    public PitchService(PitchRepository pitchRepository, JdbcTemplate jdbcTemplate) {
        this.pitchRepository = pitchRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Pitch> getAllPitches() {
        return pitchRepository.findAll();
    }

    public Pitch getPitchById(int id) {
        return pitchRepository.findById(id)
                .orElseThrow(() -> new PitchNotFoundException(id));
    }

    public Pitch createPitch(Pitch pitch) {
        validatePitch(pitch);
        normalizePitch(pitch);
        return pitchRepository.save(pitch);
    }

    public void updatePitch(int id, Pitch updated) {
        getPitchById(id);
        validatePitch(updated);
        Integer maxScheduledPlayers = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(max_players), 0) FROM games "
                        + "WHERE pitch_id = ? AND status IN ('OPEN', 'FULL')",
                Integer.class,
                id);
        if (maxScheduledPlayers != null && updated.getCapacity() < maxScheduledPlayers) {
            throw new BusinessRuleException(
                    "Pitch capacity cannot be lower than the maximum player count of its open or full games ("
                            + maxScheduledPlayers + ").");
        }
        normalizePitch(updated);
        updated.setId(id);
        pitchRepository.update(updated);
    }

    public void deletePitch(int id) {
        Pitch existing = getPitchById(id);
        int gameCount = pitchRepository.countGamesByPitchId(id);
        if (gameCount > 0) {
            throw new BusinessRuleException(
                    "Cannot delete pitch '" + existing.getName()
                            + "' because " + gameCount + " game(s) are assigned to it.");
        }
        pitchRepository.deleteById(id);
    }

    private void validatePitch(Pitch pitch) {
        if (pitch.getName() == null || pitch.getName().isBlank()) {
            throw new BusinessRuleException("Pitch name is required.");
        }
        if (pitch.getSurfaceType() == null || !VALID_SURFACES.contains(pitch.getSurfaceType().trim().toUpperCase())) {
            throw new BusinessRuleException("Surface type must be INDOOR or OUTDOOR.");
        }
        if (pitch.getCapacity() == null || pitch.getCapacity() <= 0) {
            throw new BusinessRuleException("Pitch capacity must be greater than 0.");
        }
        if (pitch.getHourlyPrice() == null || pitch.getHourlyPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Hourly price cannot be negative.");
        }
    }

    private void normalizePitch(Pitch pitch) {
        pitch.setName(pitch.getName().trim());
        pitch.setSurfaceType(pitch.getSurfaceType().trim().toUpperCase());
        pitch.setHourlyPrice(pitch.getHourlyPrice().setScale(2, RoundingMode.HALF_UP));
    }
}
