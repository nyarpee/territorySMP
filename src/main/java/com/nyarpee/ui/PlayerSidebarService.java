package com.nyarpee.ui;

import com.nyarpee.economy.GoldAccountManager;
import com.nyarpee.economy.GoldFormat;
import com.nyarpee.player.PlayerProfileManager;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.player.stat.PlayerStatCalculator;
import com.nyarpee.player.stat.PlayerStats;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.UUID;

public class PlayerSidebarService {

    private final PlayerProfileManager playerProfileManager;
    private final GoldAccountManager goldAccountManager;
    private final TeamManager teamManager;
    private final TerritoryManager territoryManager;
    private final PlayerStatCalculator playerStatCalculator;
    private final PlayerBadgeInventoryRepository playerBadgeInventoryRepository;
    private final TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository;

    public PlayerSidebarService(
            PlayerProfileManager playerProfileManager,
            GoldAccountManager goldAccountManager,
            TeamManager teamManager,
            TerritoryManager territoryManager,
            PlayerStatCalculator playerStatCalculator,
            PlayerBadgeInventoryRepository playerBadgeInventoryRepository,
            TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository
    ) {
        this.playerProfileManager = playerProfileManager;
        this.goldAccountManager = goldAccountManager;
        this.teamManager = teamManager;
        this.territoryManager = territoryManager;
        this.playerStatCalculator = playerStatCalculator;
        this.playerBadgeInventoryRepository = playerBadgeInventoryRepository;
        this.territoryBadgeInventoryRepository = territoryBadgeInventoryRepository;
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player);
        }
    }

    public void update(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();

        if (manager == null) {
            return;
        }

        Scoreboard board = manager.getNewScoreboard();

        Objective objective = board.registerNewObjective(
                "territory_sidebar",
                Criteria.DUMMY,
                ChatColor.GOLD + "Territory SMP"
        );

        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        UUID playerId = player.getUniqueId();

        double goldBalance = goldAccountManager.getBalance(playerId);

        Team team = teamManager.getTeamByPlayer(playerId);
        String teamName = team == null ? "None" : team.getName();

        int landAmount = countLandOwnerTerritories(playerId);
        int teamLandAmount = countTeamLandOwnerTerritories(team);

        int kills = playerProfileManager.getOrCreate(player).getKills();
        int deaths = playerProfileManager.getOrCreate(player).getDeaths();
        String playTime = formatPlayTime(playerProfileManager.getCurrentPlayTimeMillis(player));
        int playerBadges = countPlayerBadges(playerId);
        int territoryBadges = countCurrentTerritoryBadges(player);

        addLine(objective, " ", 15);
        addLine(objective, ChatColor.YELLOW + "Gold: " + ChatColor.WHITE + GoldFormat.format(goldBalance), 14);
        addLine(objective, ChatColor.AQUA + "Team: " + ChatColor.WHITE + teamName, 13);
        addLine(objective, ChatColor.GREEN + "Land: " + ChatColor.WHITE + landAmount, 12);
        addLine(objective, ChatColor.DARK_GREEN + "TeamLand: " + ChatColor.WHITE + teamLandAmount, 11);
        addLine(objective, ChatColor.RED + "Kills: " + ChatColor.WHITE + kills, 10);
        addLine(objective, ChatColor.LIGHT_PURPLE + "Deaths: " + ChatColor.WHITE + deaths, 9);
        addLine(objective, ChatColor.GOLD + "Play: " + ChatColor.WHITE + playTime, 8);
        addLine(objective, ChatColor.LIGHT_PURPLE + "Badges: "
                + ChatColor.WHITE + "P " + playerBadges
                + ChatColor.GRAY + " / "
                + ChatColor.WHITE + "T " + territoryBadges, 7);
        addLine(objective, "  ", 6);

        addStatLines(player, objective);

        player.setScoreboard(board);
    }

    private void addLine(Objective objective, String text, int score) {
        objective.getScore(text).setScore(score);
    }

    private int countLandOwnerTerritories(UUID playerId) {
        int count = 0;

        for (Territory territory : territoryManager.getTerritories()) {
            if (playerId.equals(territory.getLandOwnerPlayerId())) {
                count++;
            }
        }

        return count;
    }

    private int countTeamLandOwnerTerritories(Team team) {
        if (team == null) {
            return 0;
        }

        int count = 0;

        for (Territory territory : territoryManager.getTerritories()) {
            if (team.getTeamId().equals(territory.getOwnerTeamId())) {
                count++;
            }
        }

        return count;
    }

    private int countPlayerBadges(UUID playerId) {
        return playerBadgeInventoryRepository
                .getOrCreate(playerId)
                .getBadgeSlots()
                .size();
    }

    private int countCurrentTerritoryBadges(Player player) {
        Chunk chunk = player.getLocation().getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            return 0;
        }

        return territoryBadgeInventoryRepository
                .getOrCreate(territory.getKey())
                .getBadgeSlots()
                .size();
    }

    private String formatPlayTime(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }

        return minutes + "m";
    }

    private void addStatLines(Player player, Objective objective) {
        PlayerStats stats = playerStatCalculator.calculate(player);

        int score = 5;

        addLine(objective, ChatColor.LIGHT_PURPLE + "== Stats ==", score--);

        boolean hasStat = false;

        if (stats.getAttackPercent() > 0) {
            addLine(objective, ChatColor.RED + "ATK: " + ChatColor.WHITE + "+" + formatPercent(stats.getAttackPercent()), score--);
            hasStat = true;
        }

        if (stats.getSpeedPercent() > 0) {
            addLine(objective, ChatColor.AQUA + "SPD: " + ChatColor.WHITE + "+" + formatPercent(stats.getSpeedPercent()), score--);
            hasStat = true;
        }

        if (stats.getMaxHealthPercent() > 0) {
            addLine(objective, ChatColor.RED + "HP: " + ChatColor.WHITE + "+" + formatPercent(stats.getMaxHealthPercent()), score--);
            hasStat = true;
        }

        if (!hasStat) {
            addLine(objective, ChatColor.GRAY + "No stats", score);
        }
    }

    private String formatPercent(double value) {
        return (int) Math.round(value) + "%";
    }
}
