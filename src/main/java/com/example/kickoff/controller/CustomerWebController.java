package com.example.kickoff.controller;

import com.example.kickoff.exception.BusinessRuleException;
import com.example.kickoff.model.Game;
import com.example.kickoff.model.Player;
import com.example.kickoff.service.GameService;
import com.example.kickoff.service.PitchService;
import com.example.kickoff.service.PlayerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class CustomerWebController {

    private final GameService gameService;
    private final PitchService pitchService;
    private final PlayerService playerService;

    public CustomerWebController(GameService gameService,
                                 PitchService pitchService,
                                 PlayerService playerService) {
        this.gameService = gameService;
        this.pitchService = pitchService;
        this.playerService = playerService;
    }

    @GetMapping("/")
    public String listGames(@RequestParam(required = false) Integer pitchId,
                            @RequestParam(required = false) String status,
                            Model model) {
        List<Game> games = gameService.getFilteredGames(pitchId, status);
        model.addAttribute("games", games);
        model.addAttribute("groupedGames", gameService.groupGamesByStatus(games));
        model.addAttribute("pitches", pitchService.getAllPitches());
        model.addAttribute("selectedPitchId", pitchId);
        model.addAttribute("selectedStatus", status == null || status.isBlank() ? "ALL" : status.toUpperCase());
        return "customer/games";
    }

    @GetMapping("/games/{id}")
    public String gameDetail(@PathVariable int id, Model model) {
        Game game = gameService.getGameById(id);
        model.addAttribute("game", game);
        model.addAttribute("joinedPlayers", gameService.getRegistrationsByStatus(id, "JOINED"));
        model.addAttribute("waitlistPlayers", gameService.getRegistrationsByStatus(id, "WAITLIST"));
        model.addAttribute("allPlayers", playerService.getAllPlayers());
        return "customer/game-detail";
    }

    @PostMapping("/games/{id}/join")
    public String joinGame(@PathVariable int id,
                           @RequestParam Integer playerId,
                           RedirectAttributes redirectAttributes) {
        try {
            String resultStatus = gameService.joinGame(id, playerId);
            String message = "JOINED".equals(resultStatus)
                    ? "Player successfully joined the match roster."
                    : "Match is full — player was added to the FIFO waitlist.";
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/games/" + id;
    }

    @PostMapping("/games/{id}/leave")
    public String leaveGame(@PathVariable int id,
                            @RequestParam Integer playerId,
                            RedirectAttributes redirectAttributes) {
        try {
            Optional<String> promoted = gameService.leaveGame(id, playerId);
            String message = promoted
                    .map(name -> "Player left the match. Promoted from waitlist: " + name + ".")
                    .orElse("Player left the match.");
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/games/" + id;
    }

    @GetMapping("/leaderboard")
    public String leaderboard(@RequestParam(defaultValue = "rating") String sort,
                              @RequestParam(defaultValue = "ALL") String position,
                              Model model) {
        List<Player> ranked = playerService.getLeaderboard(sort, position);
        model.addAttribute("players", ranked);
        model.addAttribute("playersByPosition", playerService.groupPlayersByPosition(ranked));
        model.addAttribute("selectedSort", sort.toLowerCase());
        model.addAttribute("selectedPosition", position.toUpperCase());
        return "customer/leaderboard";
    }
}
