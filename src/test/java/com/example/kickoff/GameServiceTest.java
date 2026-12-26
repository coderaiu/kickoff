package com.example.kickoff;

import com.example.kickoff.dto.FinalizeMatchForm;
import com.example.kickoff.dto.GameForm;
import com.example.kickoff.dto.PlayerResultInput;
import com.example.kickoff.exception.BusinessRuleException;
import com.example.kickoff.exception.GameNotFoundException;
import com.example.kickoff.exception.InvalidMatchRatingException;
import com.example.kickoff.model.DashboardStats;
import com.example.kickoff.model.Game;
import com.example.kickoff.model.GameRegistration;
import com.example.kickoff.model.Player;
import com.example.kickoff.repository.GameRepository;
import com.example.kickoff.repository.RegistrationRepository;
import com.example.kickoff.service.AdminStatsService;
import com.example.kickoff.service.GameService;
import com.example.kickoff.service.PitchService;
import com.example.kickoff.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class GameServiceTest {

    @Autowired private GameService gameService;
    @Autowired private PlayerService playerService;
    @Autowired private PitchService pitchService;
    @Autowired private AdminStatsService adminStatsService;
    @Autowired private RegistrationRepository registrationRepository;
    @Autowired private GameRepository gameRepository;

    // (a) Leaving a FULL game promotes the earliest waitlisted player (FIFO Queue)
    @Test
    void leavingFullGamePromotesFirstWaitlistedPlayer() {
        gameService.leaveGame(1, 3); // Erlan Osmonov leaves Friday Night 3v3 (FULL 6/6)

        List<GameRegistration> joined = registrationRepository.findByGameIdAndStatusOrdered(1, "JOINED");
        List<GameRegistration> waitlist = registrationRepository.findByGameIdAndStatusOrdered(1, "WAITLIST");

        assertEquals(6, joined.size());
        assertTrue(joined.stream().anyMatch(r -> r.getPlayerId() == 7)); // Diana Kadyrova (12:00) promoted
        assertEquals(1, waitlist.size());
        assertEquals(8, waitlist.get(0).getPlayerId()); // Taalay Jumabaev (12:15) remains next in line
    }

    // (b) Deleting a player with existing registrations is blocked
    @Test
    void deletingPlayerWithRegistrationsIsBlocked() {
        assertThrows(BusinessRuleException.class, () -> playerService.deletePlayer(3));
        assertEquals(6, registrationRepository.countByGameIdAndStatus(1, "JOINED"));
        assertEquals(6, registrationRepository.countByGameIdAndStatus(3, "JOINED"));
    }

    // (c) Deleting a pitch with scheduled games is blocked
    @Test
    void deletingPitchWithScheduledGamesIsBlocked() {
        assertThrows(BusinessRuleException.class, () -> pitchService.deletePitch(1));
    }

    // (d) Creating or editing a game with max_players > pitch.capacity throws an exception
    @Test
    void creatingAndEditingGameAbovePitchCapacityThrows() {
        GameForm tooBig = new GameForm();
        tooBig.setTitle("Oversized Match");
        tooBig.setPitchId(1); // Arena A Futsal capacity = 10
        tooBig.setOrganizerId(1);
        tooBig.setGameDate(LocalDateTime.of(2027, 1, 10, 18, 0));
        tooBig.setMaxPlayers(12);
        tooBig.setFeePerPlayer(new BigDecimal("300.00"));
        assertThrows(BusinessRuleException.class, () -> gameService.createGame(tooBig));

        // Edit Game 1 (pitch 1, cap 10, 6 joined) above pitch capacity
        assertThrows(BusinessRuleException.class, () -> gameService.updateGame(1, tooBig));

        // Edit Game 1 below current joined count (6)
        tooBig.setMaxPlayers(4);
        assertThrows(BusinessRuleException.class, () -> gameService.updateGame(1, tooBig));
    }

    // (e) Finalizing with negative score or rating outside 0.0-10.0 is rejected
    @Test
    void finalizeRejectsNegativeScoreAndOutOfRangeRating() {
        FinalizeMatchForm badScore = new FinalizeMatchForm();
        badScore.setTeamAScore(-1);
        badScore.setTeamBScore(2);
        badScore.setResults(List.of());
        assertThrows(BusinessRuleException.class, () -> gameService.finalizeMatch(2, badScore));

        PlayerResultInput badRating = new PlayerResultInput();
        badRating.setRegistrationId(
                registrationRepository.findByGameIdAndPlayerId(2, 3).orElseThrow().getId());
        badRating.setPlayerId(3);
        badRating.setGoalsScored(1);
        badRating.setMatchRating(10.5);
        FinalizeMatchForm form = new FinalizeMatchForm();
        form.setTeamAScore(2);
        form.setTeamBScore(1);
        form.setResults(List.of(badRating));
        assertThrows(InvalidMatchRatingException.class, () -> gameService.finalizeMatch(2, form));
    }

    // (f) Cancelling a game excludes its fees from expected & collected revenue totals
    @Test
    void cancellingGameExcludesFeesFromRevenueTotals() {
        DashboardStats before = adminStatsService.getDashboardStats();
        assertEquals(new BigDecimal("6100.00"), before.getExpectedRevenue());
        assertEquals(new BigDecimal("4200.00"), before.getCollectedRevenue());

        gameService.cancelGame(2); // Sunday Morning 5v5: 4 joined * 250 = 1000 expected, 2 paid * 250 = 500 collected
        DashboardStats after = adminStatsService.getDashboardStats();
        assertEquals(new BigDecimal("5100.00"), after.getExpectedRevenue());
        assertEquals(new BigDecimal("3700.00"), after.getCollectedRevenue());
    }

    // (g) Two unsaved entities (id == null) are NOT equal under equals()
    @Test
    void unsavedEntitiesAreNotEqual() {
        Player p1 = new Player();
        p1.setName("Alpha");
        Player p2 = new Player();
        p2.setName("Beta");
        assertNotEquals(p1, p2);

        Game g1 = new Game();
        Game g2 = new Game();
        assertNotEquals(g1, g2);
    }

    // (h) Duplicate squad_number is rejected cleanly
    @Test
    void duplicateSquadNumberIsRejected() {
        Player duplicate = new Player();
        duplicate.setName("Newcomer");
        duplicate.setPhone("+996 700 999 000");
        duplicate.setPosition("FWD");
        duplicate.setSquadNumber(9); // Daniyar Alimov already wears #9
        duplicate.setRatingTier("BRONZE");
        assertThrows(BusinessRuleException.class, () -> playerService.createPlayer(duplicate));
    }

    // Extra: increasing maxPlayers on a FULL game promotes waitlisted players in FIFO order
    @Test
    void raisingMaxPlayersPromotesWaitlistedPlayers() {
        GameForm expand = new GameForm();
        expand.setTitle("Friday Night 4v4");
        expand.setPitchId(1); // capacity 10
        expand.setOrganizerId(1);
        expand.setGameDate(LocalDateTime.of(2026, 12, 25, 19, 0));
        expand.setMaxPlayers(7); // +1 spot -> Diana (7) promoted, Taalay (8) stays WAITLIST
        expand.setFeePerPlayer(new BigDecimal("350.00"));

        gameService.updateGame(1, expand);

        List<GameRegistration> joined = registrationRepository.findByGameIdAndStatusOrdered(1, "JOINED");
        List<GameRegistration> waitlist = registrationRepository.findByGameIdAndStatusOrdered(1, "WAITLIST");
        assertEquals(7, joined.size());
        assertTrue(joined.stream().anyMatch(r -> r.getPlayerId() == 7));
        assertEquals(1, waitlist.size());
        assertEquals(8, waitlist.get(0).getPlayerId());
        assertEquals("FULL", gameService.getGameById(1).getStatus());
    }

    // Extra: deleting a COMPLETED game is blocked
    @Test
    void deletingCompletedGameIsBlocked() {
        assertThrows(BusinessRuleException.class, () -> gameService.deleteGame(3));
    }

    @Test
    void finalizingGameRejectsRegistrationFromAnotherGame() {
        PlayerResultInput crossGameInput = new PlayerResultInput();
        crossGameInput.setRegistrationId(1);
        crossGameInput.setPlayerId(1);
        crossGameInput.setGoalsScored(1);
        crossGameInput.setMatchRating(8.0);

        FinalizeMatchForm form = new FinalizeMatchForm();
        form.setTeamAScore(1);
        form.setTeamBScore(0);
        form.setResults(List.of(crossGameInput));

        assertThrows(BusinessRuleException.class, () -> gameService.finalizeMatch(2, form));
    }

    @Test
    void lockingMissingGameThrowsNotFoundException() {
        assertThrows(GameNotFoundException.class, () -> gameRepository.lockById(999));
    }

    @Test
    void togglePaidRejectsWaitlistedAndCancelledGameRegistrations() {
        GameRegistration waitlisted = registrationRepository
                .findByGameIdAndStatusOrdered(1, "WAITLIST").get(0);
        assertThrows(BusinessRuleException.class,
                () -> gameService.togglePaid(1, waitlisted.getId()));

        GameRegistration joined = registrationRepository
                .findByGameIdAndStatusOrdered(2, "JOINED").get(0);
        gameService.cancelGame(2);
        assertThrows(BusinessRuleException.class,
                () -> gameService.togglePaid(2, joined.getId()));
    }

    @Test
    void finalizationRequiresEveryJoinedRegistrationExactlyOnce() {
        FinalizeMatchForm missingResult = validFinalizeForm(1);
        missingResult.getResults().remove(missingResult.getResults().size() - 1);
        assertThrows(BusinessRuleException.class,
                () -> gameService.finalizeMatch(1, missingResult));

        FinalizeMatchForm duplicateResult = validFinalizeForm(1);
        duplicateResult.getResults().add(duplicateResult.getResults().get(0));
        assertThrows(BusinessRuleException.class,
                () -> gameService.finalizeMatch(1, duplicateResult));
    }

    @Test
    void finalizationCancelsWaitlistAndUpdatesTiersFromRegistrationPlayers() {
        gameService.finalizeMatch(1, validFinalizeForm(1));

        assertEquals(0, registrationRepository.countByGameIdAndStatus(1, "WAITLIST"));
        assertEquals(2, registrationRepository.countByGameIdAndStatus(1, "CANCELLED"));
        assertEquals("GOLD", playerService.getPlayerById(1).getRatingTier());
    }

    @Test
    void pitchCapacityCannotDropBelowScheduledGameMaximum() {
        var pitch = pitchService.getPitchById(1);
        pitch.setCapacity(5);

        assertThrows(BusinessRuleException.class, () -> pitchService.updatePitch(1, pitch));
        assertEquals(10, pitchService.getPitchById(1).getCapacity());
    }

    private FinalizeMatchForm validFinalizeForm(int gameId) {
        FinalizeMatchForm form = new FinalizeMatchForm();
        form.setTeamAScore(1);
        form.setTeamBScore(0);
        for (GameRegistration registration :
                registrationRepository.findByGameIdAndStatusOrdered(gameId, "JOINED")) {
            PlayerResultInput result = new PlayerResultInput();
            result.setRegistrationId(registration.getId());
            result.setGoalsScored(0);
            result.setMatchRating(9.0);
            form.getResults().add(result);
        }
        return form;
    }
}
