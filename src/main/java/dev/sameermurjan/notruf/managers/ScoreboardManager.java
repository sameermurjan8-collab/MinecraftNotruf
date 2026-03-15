package dev.sameermurjan.notruf.managers;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scheduler.BukkitTask;
import java.util.*;

public class ScoreboardManager {

    private JavaPlugin plugin;
    private GameManager gameManager;
    private TeamManager teamManager;
    private BorderManager borderManager;
    private PlayerDataManager playerDataManager;
    private Map<UUID, Scoreboard> playerScoreboards = new HashMap<>();
    private BukkitTask updateTask;

    public ScoreboardManager(JavaPlugin plugin, GameManager gameManager, TeamManager teamManager,
                            BorderManager borderManager, PlayerDataManager playerDataManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.teamManager = teamManager;
        this.borderManager = borderManager;
        this.playerDataManager = playerDataManager;
        startScoreboardUpdater();
    }

    private void startScoreboardUpdater() {
        updateTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                updatePlayerScoreboard(player);
            }
        }, 0L, 20L); // Update every second
    }

    public void createScoreboard(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        
        Objective objective = scoreboard.registerNewObjective(
            "notruf", "dummy", 
            ChatColor.RED + "Minecraft Notalarm"
        );
        
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        playerScoreboards.put(player.getUniqueId(), scoreboard);
        updatePlayerScoreboard(player);

        player.setScoreboard(scoreboard);
    }

    private void updatePlayerScoreboard(Player player) {
        Scoreboard scoreboard = playerScoreboards.get(player.getUniqueId());
        if (scoreboard == null) {
            createScoreboard(player);
            scoreboard = playerScoreboards.get(player.getUniqueId());
        }

        Objective objective = scoreboard.getObjective("notruf");
        if (objective == null) return;

        // Clear old scores
        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        int line = 10;
        
        // Border size
        addScore(scoreboard, objective, "§7Bordergröße", line--);
        addScore(scoreboard, objective, "§b" + (int)borderManager.getBorderSize(), line--);
        
        addScore(scoreboard, objective, " ", line--);
        
        // Alive players and teams
        int aliveCount = teamManager.getAlivePlayerCount();
        int teamCount = teamManager.getAliveTeamCount();
        addScore(scoreboard, objective, "§7Lebende Spieler", line--);
        addScore(scoreboard, objective, "§b" + aliveCount + " §7in §b" + teamCount + " §7Teams", line--);
        
        addScore(scoreboard, objective, "  ", line--);
        
        // Kills
        addScore(scoreboard, objective, "§7Kills", line--);
        int playerKills = playerDataManager.getKills(player);
        TeamManager.Team team = teamManager.getPlayerTeam(player);
        int teamKills = team != null ? teamManager.getTotalTeamKills(team.getNumber()) : 0;
        addScore(scoreboard, objective, "§b" + playerKills + " §7/ §b" + teamKills, line--);
    }

    private void addScore(Scoreboard scoreboard, Objective objective, String displayName, int score) {
        Score scoreObj = objective.getScore(displayName);
        scoreObj.setScore(score);
    }

    public void removeScoreboard(Player player) {
        playerScoreboards.remove(player.getUniqueId());
    }

    public void stop() {
        if (updateTask != null) {
            updateTask.cancel();
        }
        playerScoreboards.clear();
    }
}