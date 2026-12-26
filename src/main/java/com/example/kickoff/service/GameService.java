package com.example.kickoff.service;

import com.example.kickoff.dto.FinalizeMatchForm;
import com.example.kickoff.dto.GameForm;
import com.example.kickoff.dto.PlayerResultInput;
import com.example.kickoff.exception.BusinessRuleException;
import com.example.kickoff.exception.DuplicateRegistrationException;
import com.example.kickoff.exception.GameAlreadyClosedException;
import com.example.kickoff.exception.GameNotFoundException;
import com.example.kickoff.exception.InvalidMatchRatingException;
import com.example.kickoff.exception.PitchNotFoundException;
import com.example.kickoff.exception.PlayerNotFoundException;
import com.example.kickoff.exception.ResourceNotFoundException;
import com.example.kickoff.model.Game;
import com.example.kickoff.model.GameRegistration;
import com.example.kickoff.model.MatchReport;
import com.example.kickoff.model.Organizer;
import com.example.kickoff.model.Pitch;
import com.example.kickoff.model.Player;
import com.example.kickoff.repository.GameRepository;
import com.example.kickoff.repository.OrganizerRepository;
import com.example.kickoff.repository.PitchRepository;
import com.example.kickoff.repository.PlayerRepository;
import com.example.kickoff.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

@Service
public class GameService {

    private static final List<String> STATUS_ORDER = List.of("OPEN", "FULL", "COMPLETED", "CANCELLED");

    private final GameRepository gameRepository;
    private final PitchRepository pitchRepository;
    private final OrganizerRepository organizerRepository;
    private final PlayerRepository playerRepository;
    private final RegistrationRepository registrationRepository;
    private final RatingTierStrategy ratingTierStrategy;

    public GameService(GameRepository gameRepository,
                       PitchRepository pitchRepository,
                       OrganizerRepository organizerRepository,
                       PlayerRepository playerRepository,
                       RegistrationRepository registrationRepository,
                       RatingTierStrategy ratingTierStrategy) {
        this.gameRepository = gameRepository;
        this.pitchRepository = pitchRepository;
        this.organizerRepository = organizerRepository;
        this.playerRepository = playerRepository;
        this.registrationRepository = registrationRepository;
        this.ratingTierStrategy = ratingTierStrategy;
    }

    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    public List<Game> getFilteredGames(Integer pitchId, String status) {
        return gameRepository.findFiltered(pitchId, status);
    }

    public Map<String, List<Game>> groupGamesByStatus(List<Game> games) {
        Map<String, List<Game>> grouped = new LinkedHashMap<>();
        for (String status : STATUS_ORDER) {
            grouped.put(status, new ArrayList<>());
        }
        for (Game game : games) {
            grouped.computeIfAbsent(game.getStatus(), k -> new ArrayList<>()).add(game);
        }
        grouped.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        return grouped;
    }

    public Game getGameById(int gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
        pitchRepository.findById(game.getPitchId()).ifPresent(game::setPitch);
        organizerRepository.findById(game.getOrganizerId()).ifPresent(game::setOrganizer);

        List<GameRegistration> joinedRegs = registrationRepository.findByGameIdAndStatusOrdered(gameId, "JOINED");
        List<Player> roster = new ArrayList<>(joinedRegs.size());
        for (GameRegistration reg : joinedRegs) {
            roster.add(new Player(
                    reg.getPlayerId(),
                    reg.getPlayerName(),
                    null,
                    reg.getPlayerPosition(),
                    reg.getSquadNumber(),
                    reg.getRatingTier()));
        }
        game.setRoster(roster);
        return game;
    }

    public List<GameRegistration> getRegistrationsByStatus(int gameId, String status) {
        return registrationRepository.findByGameIdAndStatusOrdered(gameId, status);
    }

    @Transactional
    public Game createGame(GameForm form) {
        Pitch pitch = pitchRepository.findById(requireId(form.getPitchId(), "Pitch"))
                .orElseThrow(() -> new PitchNotFoundException(form.getPitchId()));
        organizerRepository.findById(requireId(form.getOrganizerId(), "Organizer"))
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with ID: " + form.getOrganizerId()));
        validateGameForm(form, pitch, 0);

        Game game = new Game();
        game.setTitle(form.getTitle().trim());
        game.setPitchId(form.getPitchId());
        game.setOrganizerId(form.getOrganizerId());
        game.setGameDate(form.getGameDate());
        game.setMaxPlayers(form.getMaxPlayers());
        game.setFeePerPlayer(form.getFeePerPlayer().setScale(2, RoundingMode.HALF_UP));
        game.setStatus("OPEN");
        return gameRepository.save(game);
    }

    @Transactional
    public void updateGame(int gameId, GameForm form) {
        gameRepository.lockById(gameId);
        Game existing = getGameById(gameId);
        if ("COMPLETED".equals(existing.getStatus()) || "CANCELLED".equals(existing.getStatus())) {
            throw new GameAlreadyClosedException("Cannot edit a " + existing.getStatus() + " game.");
        }
        Pitch pitch = pitchRepository.findById(requireId(form.getPitchId(), "Pitch"))
                .orElseThrow(() -> new PitchNotFoundException(form.getPitchId()));
        organizerRepository.findById(requireId(form.getOrganizerId(), "Organizer"))
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with ID: " + form.getOrganizerId()));

        int joinedCount = registrationRepository.countByGameIdAndStatus(gameId, "JOINED");
        validateGameForm(form, pitch, joinedCount);

        existing.setTitle(form.getTitle().trim());
        existing.setPitchId(form.getPitchId());
        existing.setOrganizerId(form.getOrganizerId());
        existing.setGameDate(form.getGameDate());
        existing.setMaxPlayers(form.getMaxPlayers());
        existing.setFeePerPlayer(form.getFeePerPlayer().setScale(2, RoundingMode.HALF_UP));

        // Auto-promote waitlisted players in FIFO order if maxPlayers increased above current joinedCount
        Queue<GameRegistration> waitlistQueue = new LinkedList<>(
                registrationRepository.findByGameIdAndStatusOrdered(gameId, "WAITLIST"));
        while (joinedCount < existing.getMaxPlayers() && !waitlistQueue.isEmpty()) {
            GameRegistration next = waitlistQueue.poll();
            registrationRepository.updateStatus(next.getId(), "JOINED");
            joinedCount++;
        }

        existing.setStatus(joinedCount >= existing.getMaxPlayers() ? "FULL" : "OPEN");
        gameRepository.update(existing);
    }

    @Transactional
    public void cancelGame(int gameId) {
        gameRepository.lockById(gameId);
        Game game = getGameById(gameId);
        if ("COMPLETED".equals(game.getStatus())) {
            throw new GameAlreadyClosedException("Cannot cancel a COMPLETED game.");
        }
        gameRepository.updateStatus(gameId, "CANCELLED");
    }

    @Transactional
    public void deleteGame(int gameId) {
        gameRepository.lockById(gameId);
        Game game = getGameById(gameId);
        if ("COMPLETED".equals(game.getStatus())) {
            throw new BusinessRuleException(
                    "Cannot delete a COMPLETED game ('" + game.getTitle()
                            + "') because its results are part of match history and the leaderboard.");
        }
        gameRepository.deleteById(gameId);
    }

    @Transactional
    public String joinGame(int gameId, int playerId) {
        gameRepository.lockById(gameId);
        Game game = getGameById(gameId);
        if ("COMPLETED".equals(game.getStatus()) || "CANCELLED".equals(game.getStatus())) {
            throw new GameAlreadyClosedException("Cannot join a " + game.getStatus() + " game.");
        }
        playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));

        Optional<GameRegistration> existingOpt = registrationRepository.findByGameIdAndPlayerId(gameId, playerId);
        if (existingOpt.isPresent()) {
            String status = existingOpt.get().getRegStatus();
            if ("JOINED".equals(status) || "WAITLIST".equals(status)) {
                throw new DuplicateRegistrationException("Player is already registered with status: " + status + ".");
            }
        }

        int joinedCount = registrationRepository.countByGameIdAndStatus(gameId, "JOINED");
        String targetStatus = joinedCount < game.getMaxPlayers() ? "JOINED" : "WAITLIST";

        if (existingOpt.isPresent()) {
            // Re-activate previously CANCELLED row safely without violating UNIQUE(game_id, player_id)
            registrationRepository.reactivate(existingOpt.get().getId(), targetStatus);
        } else {
            registrationRepository.save(gameId, playerId, targetStatus);
        }

        if ("JOINED".equals(targetStatus) && joinedCount + 1 >= game.getMaxPlayers()) {
            gameRepository.updateStatus(gameId, "FULL");
        }
        return targetStatus;
    }

    @Transactional
    public Optional<String> leaveGame(int gameId, int playerId) {
        gameRepository.lockById(gameId);
        Game game = getGameById(gameId);
        if ("COMPLETED".equals(game.getStatus()) || "CANCELLED".equals(game.getStatus())) {
            throw new GameAlreadyClosedException("Cannot leave a " + game.getStatus() + " game.");
        }
        GameRegistration reg = registrationRepository.findByGameIdAndPlayerId(gameId, playerId)
                .orElseThrow(() -> new BusinessRuleException("Player is not registered for this game."));

        if ("CANCELLED".equals(reg.getRegStatus())) {
            throw new BusinessRuleException("Player has already left this game.");
        }

        boolean wasJoined = "JOINED".equals(reg.getRegStatus());
        registrationRepository.updateStatus(reg.getId(), "CANCELLED");

        String promotedPlayerName = null;
        if (wasJoined) {
            // FIFO Queue promotion: earliest waitlisted player (by joined_at ASC, id ASC) takes the open slot
            Queue<GameRegistration> waitlistQueue = new LinkedList<>(
                    registrationRepository.findByGameIdAndStatusOrdered(gameId, "WAITLIST"));
            GameRegistration nextInLine = waitlistQueue.poll();
            if (nextInLine != null) {
                registrationRepository.updateStatus(nextInLine.getId(), "JOINED");
                promotedPlayerName = nextInLine.getPlayerName();
            }
            int updatedJoined = registrationRepository.countByGameIdAndStatus(gameId, "JOINED");
            gameRepository.updateStatus(gameId, updatedJoined >= game.getMaxPlayers() ? "FULL" : "OPEN");
        }
        return Optional.ofNullable(promotedPlayerName);
    }

    @Transactional
    public void togglePaid(int gameId, int regId) {
        gameRepository.lockById(gameId);
        GameRegistration reg = registrationRepository.findById(regId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with ID: " + regId));
        if (!reg.getGameId().equals(gameId)) {
            throw new BusinessRuleException("Registration does not belong to game ID " + gameId + ".");
        }
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
        if ("CANCELLED".equals(game.getStatus())) {
            throw new BusinessRuleException("Cannot update payments for a CANCELLED game.");
        }
        if (!"JOINED".equals(reg.getRegStatus())) {
            throw new BusinessRuleException("Payment status can only be changed for joined players.");
        }
        registrationRepository.updatePaid(regId, !reg.isPaid());
    }

    @Transactional
    public String finalizeMatch(int gameId, FinalizeMatchForm form) {
        gameRepository.lockById(gameId);
        Game game = getGameById(gameId);
        if ("COMPLETED".equals(game.getStatus()) || "CANCELLED".equals(game.getStatus())) {
            throw new GameAlreadyClosedException("Cannot finalize a " + game.getStatus() + " game.");
        }
        if (form.getTeamAScore() == null || form.getTeamBScore() == null
                || form.getTeamAScore() < 0 || form.getTeamBScore() < 0) {
            throw new BusinessRuleException("Final team scores must be non-negative integers.");
        }

        List<PlayerResultInput> results = form.getResults() == null ? List.of() : form.getResults();
        List<GameRegistration> joinedRegistrations =
                registrationRepository.findByGameIdAndStatusOrdered(gameId, "JOINED");
        Set<Integer> joinedRegistrationIds = new HashSet<>();
        for (GameRegistration registration : joinedRegistrations) {
            joinedRegistrationIds.add(registration.getId());
        }
        Set<Integer> submittedRegistrationIds = new HashSet<>();
        List<GameRegistration> completedRegistrations = new ArrayList<>(results.size());
        int totalGoals = 0;
        for (PlayerResultInput input : results) {
            if (input == null || input.getRegistrationId() == null) {
                throw new BusinessRuleException("Every match result must identify a registration.");
            }
            if (!submittedRegistrationIds.add(input.getRegistrationId())) {
                throw new BusinessRuleException(
                        "Registration " + input.getRegistrationId() + " appears more than once in match results.");
            }
            if (input.getGoalsScored() == null || input.getGoalsScored() < 0) {
                throw new BusinessRuleException("Goals scored cannot be negative.");
            }
            if (input.getMatchRating() == null || input.getMatchRating() < 0.0 || input.getMatchRating() > 10.0) {
                throw new InvalidMatchRatingException(
                        "Match rating must be between 0.0 and 10.0 (received: " + input.getMatchRating() + ").");
            }
            totalGoals += input.getGoalsScored();
            completedRegistrations.add(resolveMatchRegistration(gameId, input));
        }
        if (!submittedRegistrationIds.equals(joinedRegistrationIds)) {
            throw new BusinessRuleException("Match results must include every joined registration exactly once.");
        }

        for (int i = 0; i < results.size(); i++) {
            PlayerResultInput input = results.get(i);
            GameRegistration registration = completedRegistrations.get(i);
            registrationRepository.updateStats(
                    registration.getId(),
                    input.getGoalsScored(),
                    input.getMatchRating());
        }

        for (GameRegistration waitlisted :
                registrationRepository.findByGameIdAndStatusOrdered(gameId, "WAITLIST")) {
            registrationRepository.updateStatus(waitlisted.getId(), "CANCELLED");
        }
        gameRepository.updateScoresAndStatus(gameId, form.getTeamAScore(), form.getTeamBScore(), "COMPLETED");

        for (GameRegistration registration : completedRegistrations) {
            int playerId = registration.getPlayerId();
            List<Double> ratings = playerRepository.findCompletedRatingsByPlayerId(playerId);
            double avg = ratings.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            String newTier = ratingTierStrategy.determineTier(avg, ratings.size());
            playerRepository.updateRatingTier(playerId, newTier);
        }

        Organizer organizer = organizerRepository.findById(game.getOrganizerId())
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with ID: " + game.getOrganizerId()));
        MatchReport report = new MatchReport(gameId, form.getTeamAScore(), form.getTeamBScore(), totalGoals, results.size());
        return organizer.finalizeMatch(report);
    }

    private GameRegistration resolveMatchRegistration(int gameId, PlayerResultInput input) {
        GameRegistration registration;
        if (input.getRegistrationId() != null) {
            registration = registrationRepository.findById(input.getRegistrationId())
                    .orElseThrow(() -> new BusinessRuleException(
                            "Registration not found with ID: " + input.getRegistrationId()));
        } else {
            if (input.getPlayerId() == null) {
                throw new BusinessRuleException("Player ID is required for a match result.");
            }
            registration = registrationRepository.findByGameIdAndPlayerId(gameId, input.getPlayerId())
                    .orElseThrow(() -> new BusinessRuleException(
                            "Registration missing for player ID: " + input.getPlayerId()));
        }

        if (registration.getGameId() == null || !registration.getGameId().equals(gameId)) {
            throw new BusinessRuleException(
                    "Registration " + registration.getId() + " does not belong to game ID " + gameId + ".");
        }
        if (!"JOINED".equals(registration.getRegStatus())) {
            throw new BusinessRuleException(
                    "Registration " + registration.getId() + " is not in the joined roster.");
        }
        if (input.getPlayerId() != null
                && !input.getPlayerId().equals(registration.getPlayerId())) {
            throw new BusinessRuleException(
                    "Player ID " + input.getPlayerId()
                            + " does not match registration " + registration.getId() + ".");
        }
        return registration;
    }

    private void validateGameForm(GameForm form, Pitch pitch, int currentJoinedCount) {
        if (form.getTitle() == null || form.getTitle().isBlank()) {
            throw new BusinessRuleException("Game title is required.");
        }
        if (form.getGameDate() == null) {
            throw new BusinessRuleException("Game date and time are required.");
        }
        if (form.getMaxPlayers() == null || form.getMaxPlayers() <= 0) {
            throw new BusinessRuleException("Max players must be greater than 0.");
        }
        if (form.getMaxPlayers() > pitch.getCapacity()) {
            throw new BusinessRuleException(
                    "Max players (" + form.getMaxPlayers()
                            + ") cannot exceed pitch capacity (" + pitch.getCapacity() + ").");
        }
        if (form.getMaxPlayers() < currentJoinedCount) {
            throw new BusinessRuleException(
                    "Cannot reduce max players to " + form.getMaxPlayers()
                            + " because " + currentJoinedCount + " player(s) are already joined.");
        }
        if (form.getFeePerPlayer() == null || form.getFeePerPlayer().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Fee per player cannot be negative.");
        }
    }

    private int requireId(Integer id, String label) {
        if (id == null || id <= 0) {
            throw new BusinessRuleException(label + " selection is required.");
        }
        return id;
    }
}
