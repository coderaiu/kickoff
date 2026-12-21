package com.example.kickoff.controller;

import com.example.kickoff.dto.FinalizeMatchForm;
import com.example.kickoff.dto.GameForm;
import com.example.kickoff.exception.BusinessRuleException;
import com.example.kickoff.exception.ResourceNotFoundException;
import com.example.kickoff.model.Game;
import com.example.kickoff.model.Pitch;
import com.example.kickoff.model.Player;
import com.example.kickoff.service.AdminStatsService;
import com.example.kickoff.service.GameService;
import com.example.kickoff.service.OrganizerService;
import com.example.kickoff.service.PitchService;
import com.example.kickoff.service.PlayerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminWebController {

    private final GameService gameService;
    private final PitchService pitchService;
    private final PlayerService playerService;
    private final OrganizerService organizerService;
    private final AdminStatsService adminStatsService;

    public AdminWebController(GameService gameService,
                              PitchService pitchService,
                              PlayerService playerService,
                              OrganizerService organizerService,
                              AdminStatsService adminStatsService) {
        this.gameService = gameService;
        this.pitchService = pitchService;
        this.playerService = playerService;
        this.organizerService = organizerService;
        this.adminStatsService = adminStatsService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", adminStatsService.getDashboardStats());
        model.addAttribute("games", gameService.getAllGames());
        return "admin/dashboard";
    }

    @GetMapping("/games/new")
    public String newGameForm(Model model) {
        model.addAttribute("pageTitle", "New Game");
        model.addAttribute("gameForm", new GameForm());
        model.addAttribute("pitches", pitchService.getAllPitches());
        model.addAttribute("organizers", organizerService.getAllOrganizers());
        model.addAttribute("isEdit", false);
        return "admin/game-form";
    }

    @PostMapping("/games")
    public String createGame(@ModelAttribute GameForm gameForm, RedirectAttributes redirectAttributes) {
        try {
            Game created = gameService.createGame(gameForm);
            redirectAttributes.addFlashAttribute("successMessage", "Game '" + created.getTitle() + "' created.");
            return "redirect:/admin";
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/games/new";
        }
    }

    @GetMapping("/games/{id}/edit")
    public String editGameForm(@PathVariable int id, Model model) {
        Game game = gameService.getGameById(id);
        GameForm form = new GameForm();
        form.setId(game.getId());
        form.setTitle(game.getTitle());
        form.setPitchId(game.getPitchId());
        form.setOrganizerId(game.getOrganizerId());
        form.setGameDate(game.getGameDate());
        form.setMaxPlayers(game.getMaxPlayers());
        form.setFeePerPlayer(game.getFeePerPlayer());

        model.addAttribute("pageTitle", "Edit Game");
        model.addAttribute("gameForm", form);
        model.addAttribute("pitches", pitchService.getAllPitches());
        model.addAttribute("organizers", organizerService.getAllOrganizers());
        model.addAttribute("isEdit", true);
        return "admin/game-form";
    }

    @PostMapping("/games/{id}/edit")
    public String updateGame(@PathVariable int id,
                             @ModelAttribute GameForm gameForm,
                             RedirectAttributes redirectAttributes) {
        try {
            gameService.updateGame(id, gameForm);
            redirectAttributes.addFlashAttribute("successMessage", "Game updated.");
            return "redirect:/admin";
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/games/" + id + "/edit";
        }
    }

    @GetMapping("/games/{id}/manage")
    public String manageGame(@PathVariable int id, Model model) {
        Game game = gameService.getGameById(id);
        model.addAttribute("game", game);
        model.addAttribute("joinedPlayers", gameService.getRegistrationsByStatus(id, "JOINED"));
        model.addAttribute("waitlistPlayers", gameService.getRegistrationsByStatus(id, "WAITLIST"));
        return "admin/game-manage";
    }

    @PostMapping("/games/{gameId}/registrations/{regId}/toggle-paid")
    public String togglePaid(@PathVariable int gameId,
                             @PathVariable int regId,
                             RedirectAttributes redirectAttributes) {
        try {
            gameService.togglePaid(gameId, regId);
            redirectAttributes.addFlashAttribute("successMessage", "Payment status updated.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/games/" + gameId + "/manage";
    }

    @PostMapping("/games/{id}/finalize")
    public String finalizeMatch(@PathVariable int id,
                                @ModelAttribute FinalizeMatchForm form,
                                RedirectAttributes redirectAttributes) {
        try {
            String summary = gameService.finalizeMatch(id, form);
            redirectAttributes.addFlashAttribute("successMessage", summary);
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/games/" + id + "/manage";
    }

    @PostMapping("/games/{id}/cancel")
    public String cancelGame(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            gameService.cancelGame(id);
            redirectAttributes.addFlashAttribute("successMessage", "Game cancelled and excluded from revenue totals.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/games/{id}/delete")
    public String deleteGame(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            gameService.deleteGame(id);
            redirectAttributes.addFlashAttribute("successMessage", "Game deleted.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }

    // ---- Pitches CRUD ----

    @GetMapping("/pitches")
    public String listPitches(Model model) {
        model.addAttribute("pitches", pitchService.getAllPitches());
        model.addAttribute("newPitch", new Pitch());
        return "admin/pitches";
    }

    @PostMapping("/pitches")
    public String createPitch(@ModelAttribute Pitch pitch, RedirectAttributes redirectAttributes) {
        try {
            pitchService.createPitch(pitch);
            redirectAttributes.addFlashAttribute("successMessage", "Pitch added.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/pitches";
    }

    @GetMapping("/pitches/{id}/edit")
    public String editPitchForm(@PathVariable int id, Model model) {
        model.addAttribute("pitch", pitchService.getPitchById(id));
        return "admin/pitch-edit";
    }

    @PostMapping("/pitches/{id}/edit")
    public String updatePitch(@PathVariable int id,
                              @ModelAttribute Pitch pitch,
                              RedirectAttributes redirectAttributes) {
        try {
            pitchService.updatePitch(id, pitch);
            redirectAttributes.addFlashAttribute("successMessage", "Pitch updated.");
            return "redirect:/admin/pitches";
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/pitches/" + id + "/edit";
        }
    }

    @PostMapping("/pitches/{id}/delete")
    public String deletePitch(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            pitchService.deletePitch(id);
            redirectAttributes.addFlashAttribute("successMessage", "Pitch deleted.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/pitches";
    }

    // ---- Players CRUD ----

    @GetMapping("/players")
    public String listPlayers(Model model) {
        model.addAttribute("players", playerService.getAllPlayers());
        model.addAttribute("newPlayer", new Player());
        return "admin/players";
    }

    @PostMapping("/players")
    public String createPlayer(@ModelAttribute Player player, RedirectAttributes redirectAttributes) {
        try {
            playerService.createPlayer(player);
            redirectAttributes.addFlashAttribute("successMessage", "Player added.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/players";
    }

    @GetMapping("/players/{id}/edit")
    public String editPlayerForm(@PathVariable int id, Model model) {
        model.addAttribute("player", playerService.getPlayerById(id));
        return "admin/player-edit";
    }

    @PostMapping("/players/{id}/edit")
    public String updatePlayer(@PathVariable int id,
                               @ModelAttribute Player player,
                               RedirectAttributes redirectAttributes) {
        try {
            playerService.updatePlayer(id, player);
            redirectAttributes.addFlashAttribute("successMessage", "Player updated.");
            return "redirect:/admin/players";
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/players/" + id + "/edit";
        }
    }

    @PostMapping("/players/{id}/delete")
    public String deletePlayer(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            playerService.deletePlayer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Player deleted.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/players";
    }
}
