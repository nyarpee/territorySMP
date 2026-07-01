package com.nyarpee.flag;

import com.nyarpee.invasion.InvasionFlag;
import com.nyarpee.invasion.InvasionFlagManager;
import com.nyarpee.notification.TeamNotificationService;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryContribution;
import com.nyarpee.territory.TerritoryManager;
import com.nyarpee.util.LocationFormatUtil;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class FlagListener implements Listener {

    private final JavaPlugin plugin;
    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;
    private final FlagItemFactory flagItemFactory;
    private final InvasionFlagManager invasionFlagManager;
    private final TeamNotificationService teamNotificationService;

    public FlagListener(
            JavaPlugin plugin,
            TerritoryManager territoryManager,
            TeamManager teamManager,
            FlagItemFactory flagItemFactory,
            InvasionFlagManager invasionFlagManager,
            TeamNotificationService teamNotificationService
    ) {
        this.plugin = plugin;
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
        this.flagItemFactory = flagItemFactory;
        this.invasionFlagManager = invasionFlagManager;
        this.teamNotificationService = teamNotificationService;
    }

    @EventHandler
    public void onFlagPlace(BlockPlaceEvent event) {
        Block block = event.getBlockPlaced();

        if (!isBanner(block.getType())) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItemInHand();

        if (!flagItemFactory.isTerritoryFlag(item)
                && !flagItemFactory.isContestFlag(item)) {
            return;
        }

        FlagItemData flagData = flagItemFactory.readFlagData(item);

        if (flagData == null) {
            event.setCancelled(true);
            player.sendMessage("Invalid territory flag.");
            return;
        }

        Team team = teamManager.getTeamByPlayer(player.getUniqueId());
        UUID teamId = team == null ? null : team.getTeamId();

        if (flagData.isContestFlag()) {
            handleContestFlagPlace(event, block, player, teamId);
            return;
        }

        handleTerritoryFlagPlace(event, block, player, teamId, flagData);
    }

    private void handleTerritoryFlagPlace(
            BlockPlaceEvent event,
            Block block,
            Player player,
            UUID teamId,
            FlagItemData flagData
    ) {
        Chunk chunk = block.getChunk();

        if (territoryManager.isContested(chunk)) {
            event.setCancelled(true);
            player.sendMessage("This territory is already contested.");
            return;
        }

        String flagLocationText = LocationFormatUtil.formatBlock(block.getLocation());
        boolean wasUnclaimed = territoryManager.getTerritory(chunk) == null;

        territoryManager.claimOrAddContribution(
                chunk,
                teamId,
                player.getUniqueId(),
                createContribution(player, teamId, flagData)
        );

        removePlacedFlagNextTick(block);

        if (wasUnclaimed) {
            player.sendMessage("New territory claimed.");
            player.sendMessage("Land owner: " + player.getName());
        } else {
            player.sendMessage("Territory power added.");
        }

        player.sendMessage("Value: " + flagData.getValue());
        player.sendMessage("Location: " + flagLocationText);

        notifyTeamIfPresent(
                teamId,
                player.getName()
                        + " added territory power at "
                        + flagLocationText
                        + " +"
                        + flagData.getValue()
        );
    }

    private void handleContestFlagPlace(
            BlockPlaceEvent event,
            Block block,
            Player player,
            UUID attackerTeamId
    ) {
        Chunk chunk = block.getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            event.setCancelled(true);
            player.sendMessage("Contest flags can only be placed on claimed territory.");
            return;
        }

        if (territoryManager.isContested(chunk)) {
            event.setCancelled(true);
            player.sendMessage("This territory is already contested.");
            return;
        }

        if (player.getUniqueId().equals(territory.getLandOwnerPlayerId())) {
            event.setCancelled(true);
            player.sendMessage("You already own this territory.");
            return;
        }

        if (attackerTeamId != null && attackerTeamId.equals(territory.getOwnerTeamId())) {
            event.setCancelled(true);
            player.sendMessage("Same-team contests are not enabled yet.");
            return;
        }

        if (!territoryManager.canPlaceContestFlag(
                chunk,
                player.getUniqueId(),
                attackerTeamId
        )) {
            event.setCancelled(true);
            player.sendMessage("Contest flags must start from the outside edge or your adjacent territory.");
            return;
        }

        int attackPower = territoryManager.calculatePowerForSide(
                territory,
                player.getUniqueId(),
                attackerTeamId,
                teamManager
        );

        if (attackPower <= 0) {
            event.setCancelled(true);
            player.sendMessage("You need territory power in this chunk before declaring a contest.");
            return;
        }

        UUID defenderPlayerId = territory.getLandOwnerPlayerId();
        UUID defenderTeamId = territory.getOwnerTeamId();

        int defensePower = territoryManager.calculatePowerForSide(
                territory,
                defenderPlayerId,
                defenderTeamId,
                teamManager
        );

        long durationMillis = calculateContestDurationMillis(
                Math.max(1, defensePower),
                Math.max(1, attackPower)
        );

        boolean success = territoryManager.startInvasion(
                chunk,
                attackerTeamId,
                player.getUniqueId(),
                block.getLocation()
        );

        if (!success) {
            event.setCancelled(true);
            player.sendMessage("Failed to start contest.");
            return;
        }

        InvasionFlag invasionFlag = new InvasionFlag(
                block.getLocation(),
                attackerTeamId,
                defenderTeamId,
                player.getUniqueId(),
                player.getName(),
                attackerTeamId,
                0,
                durationMillis
        );

        invasionFlagManager.register(invasionFlag);

        String flagLocationText = LocationFormatUtil.formatBlock(block.getLocation());

        player.sendMessage("Contest started.");
        player.sendMessage("Attack power: " + attackPower);
        player.sendMessage("Defense power: " + defensePower);
        player.sendMessage("Capture time: " + formatDuration(durationMillis));

        notifyTeamIfPresent(
                defenderTeamId,
                "Your territory is under contest at "
                        + flagLocationText
                        + " Defense: "
                        + defensePower
                        + " Attack: "
                        + attackPower
        );

        notifyTeamIfPresent(
                attackerTeamId,
                player.getName()
                        + " started a contest at "
                        + flagLocationText
                        + " Attack: "
                        + attackPower
                        + " Defense: "
                        + defensePower
        );
    }

    @EventHandler
    public void onFlagBreak(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (!isBanner(block.getType())) {
            return;
        }

        if (!invasionFlagManager.hasFlag(block.getLocation())) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onFlagLeftClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();

        if (block == null || !isBanner(block.getType())) {
            return;
        }

        InvasionFlag invasionFlag = invasionFlagManager.get(block.getLocation());

        if (invasionFlag == null) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();
        Chunk chunk = block.getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null || !territoryManager.isContested(chunk)) {
            return;
        }

        Team playerTeam = teamManager.getTeamByPlayer(player.getUniqueId());

        if (player.getUniqueId().equals(invasionFlag.getActivatorId())
                || (playerTeam != null
                && playerTeam.getTeamId().equals(invasionFlag.getAttackerTeamId()))) {
            player.sendMessage("You cannot break your own invasion flag.");
            return;
        }

        int before = invasionFlag.getHp();
        int after = invasionFlag.damage(1);

        int beforeBar = (int) Math.ceil(before / 10.0);
        int afterBar = (int) Math.ceil(after / 10.0);

        if (afterBar < beforeBar) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.6f);
        } else {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.4f);
        }

        if (after <= 0) {
            territoryManager.removePowerForSide(
                    territory,
                    invasionFlag.getActivatorId(),
                    invasionFlag.getAttackerTeamId(),
                    teamManager
            );

            invasionFlagManager.remove(block.getLocation());
            territoryManager.cancelInvasion(chunk);

            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            player.sendMessage("Invasion flag destroyed. Defense succeeded.");

            notifyTeamIfPresent(
                    territory.getOwnerTeamId(),
                    "Defense succeeded at ["
                            + chunk.getX()
                            + ", "
                            + chunk.getZ()
                            + "]"
            );

            notifyTeamIfPresent(
                    invasionFlag.getAttackerTeamId(),
                    "Invasion failed at ["
                            + chunk.getX()
                            + ", "
                            + chunk.getZ()
                            + "]"
            );
        }
    }

    private boolean isBanner(Material material) {
        return material.name().endsWith("_BANNER");
    }

    private void removePlacedFlagNextTick(Block block) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (block.getType().name().endsWith("_BANNER")) {
                block.setType(Material.AIR);
            }
        }, 1L);
    }

    private long calculateContestDurationMillis(int defensePower, int attackPower) {
        long baseMillis = 5L * 60L * 1000L;
        double ratio = (double) defensePower / (double) attackPower;

        if (ratio > 1.0) {
            return Math.max(
                    60_000L,
                    (long) (baseMillis * Math.pow(ratio, 1.35))
            );
        }

        return Math.max(60_000L, (long) (baseMillis * ratio));
    }

    private String formatDuration(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return minutes + ":" + String.format("%02d", seconds);
    }

    private void notifyTeamIfPresent(UUID teamId, String message) {
        if (teamId == null) {
            return;
        }

        teamNotificationService.notifyTeam(teamId, message);
    }

    private TerritoryContribution createContribution(
            Player player,
            UUID teamId,
            FlagItemData flagData
    ) {
        return new TerritoryContribution(
                player.getUniqueId(),
                player.getName(),
                teamId,
                flagData.getValue(),
                flagData.getOriginalTeamId(),
                System.currentTimeMillis()
        );
    }
}
