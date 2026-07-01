package com.nyarpee.player.stat;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeEffect;
import com.nyarpee.badge.BadgeEffectType;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.player.badge.PlayerBadgeInventory;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.protection.TerritoryBadgeEffectCalculator;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.Chunk;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlayerStatCalculator {

    private final TerritoryManager territoryManager;
    private final TerritoryBadgeEffectCalculator territoryBadgeEffectCalculator;
    private final TeamManager teamManager;

    private final BadgeManager badgeManager;
    private final PlayerBadgeInventoryRepository playerBadgeInventoryRepository;

    public PlayerStatCalculator(
            TerritoryManager territoryManager,
            TerritoryBadgeEffectCalculator territoryBadgeEffectCalculator,
            TeamManager teamManager,
            BadgeManager badgeManager,
            PlayerBadgeInventoryRepository playerBadgeInventoryRepository
    ) {
        this.territoryManager = territoryManager;
        this.territoryBadgeEffectCalculator = territoryBadgeEffectCalculator;
        this.teamManager = teamManager;
        this.badgeManager = badgeManager;
        this.playerBadgeInventoryRepository = playerBadgeInventoryRepository;
    }

    public PlayerStats calculate(Player player) {
        PlayerStats stats = new PlayerStats();

        addTerritoryBadgeStats(player, stats);
        addPlayerBadgeStats(player, stats);

        return stats;
    }

    private void addTerritoryBadgeStats(Player player, PlayerStats stats) {
        Chunk chunk = player.getLocation().getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            return;
        }

        stats.addSpeedPercent(
                territoryBadgeEffectCalculator.getTotalEffectPercent(
                        territory,
                        BadgeEffectType.SPEED_PERCENT,
                        player,
                        teamManager
                )
        );

        stats.addMaxHealthPercent(
                territoryBadgeEffectCalculator.getTotalEffectPercent(
                        territory,
                        BadgeEffectType.MAX_HEALTH_PERCENT,
                        player,
                        teamManager
                )
        );

        stats.addAttackPercent(
                territoryBadgeEffectCalculator.getTotalEffectPercent(
                        territory,
                        BadgeEffectType.ATTACK_PERCENT,
                        player,
                        teamManager
                )
        );
    }

    private void addPlayerBadgeStats(Player player, PlayerStats stats) {
        PlayerBadgeInventory inventory =
                playerBadgeInventoryRepository.getOrCreate(
                        player.getUniqueId()
                );

        for (UUID badgeId : inventory.getBadgeSlots().values()) {
            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            for (BadgeEffect effect : badge.getEffects()) {
                addEffectToStats(stats, effect);
            }
        }
    }

    private void addEffectToStats(PlayerStats stats, BadgeEffect effect) {
        switch (effect.getType()) {
            case SPEED_PERCENT:
                stats.addSpeedPercent(effect.getValue());
                break;

            case MAX_HEALTH_PERCENT:
                stats.addMaxHealthPercent(effect.getValue());
                break;

            case ATTACK_PERCENT:
                stats.addAttackPercent(effect.getValue());
                break;

            default:
                break;
        }
    }
}
