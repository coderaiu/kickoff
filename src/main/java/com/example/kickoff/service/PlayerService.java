package com.example.kickoff.service;

import com.example.kickoff.exception.BusinessRuleException;
import com.example.kickoff.exception.PlayerNotFoundException;
import com.example.kickoff.model.Player;
import com.example.kickoff.model.PlayerComparators;
import com.example.kickoff.repository.PlayerRepository;
import com.example.kickoff.repository.RegistrationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PlayerService {

    private static final Set<String> VALID_POSITIONS = Set.of("GK", "DEF", "MID", "FWD");
    private static final List<String> POSITION_ORDER = List.of("GK", "DEF", "MID", "FWD");

    private final PlayerRepository playerRepository;
    private final RegistrationRepository registrationRepository;

    public PlayerService(PlayerRepository playerRepository, RegistrationRepository registrationRepository) {
        this.playerRepository = playerRepository;
        this.registrationRepository = registrationRepository;
    }

    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    public Player getPlayerById(int id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new PlayerNotFoundException(id));
    }

    public Player createPlayer(Player player) {
        validatePlayer(player, null);
        player.setName(player.getName().trim());
        player.setPhone(player.getPhone().trim());
        player.setPosition(player.getPosition().trim().toUpperCase());
        if (player.getRatingTier() == null || player.getRatingTier().isBlank()) {
            player.setRatingTier("BRONZE");
        }
        return playerRepository.save(player);
    }

    public void updatePlayer(int id, Player updated) {
        getPlayerById(id);
        validatePlayer(updated, id);
        updated.setId(id);
        updated.setName(updated.getName().trim());
        updated.setPhone(updated.getPhone().trim());
        updated.setPosition(updated.getPosition().trim().toUpperCase());
        playerRepository.update(updated);
    }

    // Protects match history and active waitlists from cascading deletes.
    public void deletePlayer(int id) {
        Player existing = getPlayerById(id);
        int regCount = registrationRepository.countByPlayerId(id);
        if (regCount > 0) {
            throw new BusinessRuleException(
                    "Cannot delete player '" + existing.getName()
                            + "' because they have " + regCount
                            + " existing game registration(s) or match history records.");
        }
        playerRepository.deleteById(id);
    }

    public List<Player> getLeaderboard(String sortKey, String positionFilter) {
        List<Player> all = playerRepository.findAllWithStats();
        List<Player> filtered = new ArrayList<>();
        String normalizedPos = positionFilter == null ? "ALL" : positionFilter.trim().toUpperCase();
        for (Player p : all) {
            if ("ALL".equals(normalizedPos) || (p.getPosition() != null && p.getPosition().equalsIgnoreCase(normalizedPos))) {
                filtered.add(p);
            }
        }
        filtered.sort(PlayerComparators.resolve(sortKey));
        return filtered;
    }

    public Map<String, List<Player>> groupPlayersByPosition(List<Player> players) {
        Map<String, List<Player>> grouped = new LinkedHashMap<>();
        for (String pos : POSITION_ORDER) {
            grouped.put(pos, new ArrayList<>());
        }
        for (Player p : players) {
            String pos = p.getPosition() == null ? "UNKNOWN" : p.getPosition().toUpperCase();
            grouped.computeIfAbsent(pos, k -> new ArrayList<>()).add(p);
        }
        grouped.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        return grouped;
    }

    private void validatePlayer(Player player, Integer excludePlayerId) {
        if (player.getName() == null || player.getName().isBlank()) {
            throw new BusinessRuleException("Player name is required.");
        }
        if (player.getPhone() == null || player.getPhone().isBlank()) {
            throw new BusinessRuleException("Phone number is required.");
        }
        if (player.getPosition() == null || !VALID_POSITIONS.contains(player.getPosition().trim().toUpperCase())) {
            throw new BusinessRuleException("Position must be one of GK, DEF, MID, or FWD.");
        }
        if (player.getSquadNumber() == null || player.getSquadNumber() <= 0) {
            throw new BusinessRuleException("Squad number must be a positive integer.");
        }
        playerRepository.findBySquadNumber(player.getSquadNumber()).ifPresent(other -> {
            if (excludePlayerId == null || !other.getId().equals(excludePlayerId)) {
                throw new BusinessRuleException(
                        "Squad number #" + player.getSquadNumber()
                                + " is already taken by " + other.getName() + ".");
            }
        });
    }
}
