package com.nyarpee.protection;

import com.nyarpee.invasion.InvasionFlag;
import com.nyarpee.invasion.InvasionFlagManager;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryManager;
import com.nyarpee.territory.TerritoryStatus;

import org.bukkit.Chunk;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TerritoryProtectionListener implements Listener {

    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;
    private final MiningFatigueService miningFatigueService;
    private final InvasionFlagManager invasionFlagManager;

    public TerritoryProtectionListener(
            TerritoryManager territoryManager,
            TeamManager teamManager,
            InvasionFlagManager invasionFlagManager,
            MiningFatigueService miningFatigueService
    ) {
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
        this.invasionFlagManager = invasionFlagManager;
        this.miningFatigueService = miningFatigueService;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Chunk chunk = block.getChunk();

        Block above = block.getRelative(0, 1, 0);

        if (invasionFlagManager.hasFlag(above.getLocation())) {
            event.setCancelled(true);
            player.sendMessage("You cannot break the block under a contest flag.");
            return;
        }

        // Block breaking is intentionally allowed in territory.
        // Mining fatigue or similar pressure can be layered on later.
    }

    @EventHandler
    public void onBlockDamage(BlockDamageEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Chunk chunk = block.getChunk();

        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            return;
        }

        if (territory.getStatus() != TerritoryStatus.CONTESTED
                && !territory.canAccessBreak(player.getUniqueId())) {
            applyBreakFatigue(player);
            return;
        }

        if (territory.getStatus() != TerritoryStatus.CONTESTED) {
            return;
        }

        Team playerTeam = teamManager.getTeamByPlayer(player.getUniqueId());
        boolean isAttacker = player.getUniqueId().equals(territory.getAttackerPlayerId())
                || (playerTeam != null
                && playerTeam.getTeamId().equals(territory.getAttackerTeamId()));

        if (!isAttacker) {
            return;
        }

        if (territory.getInvasionFlagLocation() == null) {
            return;
        }

        InvasionFlag invasionFlag = invasionFlagManager.get(
                territory.getInvasionFlagLocation()
        );

        if (invasionFlag == null) {
            return;
        }

        int attackValue = Math.max(1, invasionFlag.getValue());
        int defenseValue = Math.max(1, territory.getValue());

        miningFatigueService.apply(player, attackValue, defenseValue);
    }

    private void applyBreakFatigue(Player player) {
        player.addPotionEffect(
                new PotionEffect(
                        PotionEffectType.MINING_FATIGUE,
                        40,
                        4,
                        true,
                        false,
                        false
                )
        );
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlockPlaced();
        Chunk chunk = block.getChunk();

        if (isBanner(block.getType())) {
            return;
        }

        if (territoryManager.isContested(chunk)) {
            return;
        }

        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null || territory.canAccessPlace(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);
        explainMissingAccess(player, territory, "place", "place blocks");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) {
            return;
        }

        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        Chunk chunk = block.getChunk();

        if (territoryManager.isContested(chunk)) {
            return;
        }

        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            return;
        }

        Material type = block.getType();

        if (isProtectedInteraction(type)) {
            if (territory.canAccessChest(player.getUniqueId())) {
                return;
            }

            event.setCancelled(true);
            explainMissingAccess(player, territory, "chest", "use containers here");
            return;
        }

        if (isAllowedInteraction(type)) {
            return;
        }

        if (territory.canAccess(player.getUniqueId())) {
            return;
        }
    }

    private void explainMissingAccess(
            Player player,
            Territory territory,
            String accessType,
            String actionText
    ) {
        String ownerName = getPlayerName(territory);

        player.sendMessage(ChatColor.RED + "No territory access: " + ChatColor.GRAY + actionText);
        player.sendMessage(ChatColor.YELLOW + "Ask LandOwner " + ChatColor.WHITE + ownerName
                + ChatColor.YELLOW + " for: "
                + ChatColor.AQUA + "/territory access " + accessType + " " + player.getName());
    }

    private String getPlayerName(Territory territory) {
        if (territory.getLandOwnerPlayerId() == null) {
            return "Unknown";
        }

        String name = org.bukkit.Bukkit.getOfflinePlayer(territory.getLandOwnerPlayerId()).getName();
        return name == null ? "Unknown" : name;
    }

    private boolean isAllowedInteraction(Material type) {
        String name = type.name();

        return name.endsWith("_DOOR")
                || name.endsWith("_TRAPDOOR")
                || name.endsWith("_FENCE_GATE")
                || type == Material.CRAFTING_TABLE;
    }

    private boolean isProtectedInteraction(Material type) {
        String name = type.name();

        return type == Material.CHEST
                || type == Material.TRAPPED_CHEST
                || type == Material.BARREL
                || type == Material.FURNACE
                || type == Material.BLAST_FURNACE
                || type == Material.SMOKER
                || type == Material.HOPPER
                || type == Material.DISPENSER
                || type == Material.DROPPER
                || name.endsWith("SHULKER_BOX")
                || type == Material.BEACON
                || type == Material.ENCHANTING_TABLE
                || type == Material.ANVIL
                || type == Material.CHIPPED_ANVIL
                || type == Material.DAMAGED_ANVIL
                || type == Material.BREWING_STAND;
    }

    private boolean isBanner(Material material) {
        return material.name().endsWith("_BANNER");
    }
}
