package com.nyarpee.player;

import com.nyarpee.tutorial.TutorialMessageService;
import com.nyarpee.ranking.RankingService;
import com.nyarpee.economy.GoldTransactionService;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerProfileListener implements Listener {

    private static final double STARTER_GOLD = 5.0;

    private final JavaPlugin plugin;
    private final PlayerProfileManager playerProfileManager;
    private final TutorialMessageService tutorialMessageService;
    private final RankingService rankingService;
    private final RandomSpawnService initialSpawnService;
    private final RandomSpawnService deathSpawnService;
    private final GoldTransactionService goldTransactionService;

    public PlayerProfileListener(
            JavaPlugin plugin,
            PlayerProfileManager playerProfileManager,
            TutorialMessageService tutorialMessageService,
            RankingService rankingService,
            RandomSpawnService initialSpawnService,
            RandomSpawnService deathSpawnService,
            GoldTransactionService goldTransactionService
    ) {
        this.plugin = plugin;
        this.playerProfileManager = playerProfileManager;
        this.tutorialMessageService = tutorialMessageService;
        this.rankingService = rankingService;
        this.initialSpawnService = initialSpawnService;
        this.deathSpawnService = deathSpawnService;
        this.goldTransactionService = goldTransactionService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);

        Player player = event.getPlayer();
        boolean firstJoin = playerProfileManager.getProfile(player.getUniqueId()) == null;

        playerProfileManager.handleJoin(player);
        giveStarterGoldIfNeeded(player);

        if (firstJoin) {
            setInitialRandomSpawn(player);
        }

        tutorialMessageService.sendJoinGuide(player);
    }

    private void setInitialRandomSpawn(Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            Location location = initialSpawnService.findRandomSafeLocation(player.getWorld());

            if (location == null) {
                return;
            }

            player.teleport(location);
            player.setRespawnLocation(location, true);
        });
    }

    private void giveStarterGoldIfNeeded(Player player) {
        PlayerProfile profile = playerProfileManager.getOrCreate(player);

        if (profile.isStarterGoldClaimed()) {
            return;
        }

        goldTransactionService.receive(player.getUniqueId(), STARTER_GOLD);
        profile.setStarterGoldClaimed(true);
        player.sendMessage(ChatColor.GOLD + "Terry gave you "
                + ChatColor.WHITE + "5 gold"
                + ChatColor.GOLD + " as a one-time starter gift.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        playerProfileManager.handleQuit(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player deadPlayer = event.getEntity();
        playerProfileManager.addDeath(deadPlayer);
        rankingService.recordDeath(deadPlayer);

        Player killer = deadPlayer.getKiller();

        if (killer != null) {
            playerProfileManager.addKill(killer);
            rankingService.recordKill(killer);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (event.isBedSpawn() || event.isAnchorSpawn()) {
            return;
        }

        Location location = deathSpawnService.findRandomSafeLocation(event.getPlayer().getWorld());

        if (location == null) {
            return;
        }

        event.setRespawnLocation(location);
    }
}
