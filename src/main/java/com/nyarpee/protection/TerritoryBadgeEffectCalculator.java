package com.nyarpee.protection;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeEffect;
import com.nyarpee.badge.BadgeEffectType;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.badge.BadgeTargetScope;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.badge.TerritoryBadgeInventory;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;

import org.bukkit.entity.Player;

import java.util.UUID;

public class TerritoryBadgeEffectCalculator {

    private final BadgeManager badgeManager;
    private final TerritoryBadgeInventoryRepository badgeInventoryRepository;

    public TerritoryBadgeEffectCalculator(
            BadgeManager badgeManager,
            TerritoryBadgeInventoryRepository badgeInventoryRepository
    ) {
        this.badgeManager = badgeManager;
        this.badgeInventoryRepository = badgeInventoryRepository;
    }

    public double getTotalEffectPercent(
            Territory territory,
            BadgeEffectType targetType
    ) {
        if (territory == null || targetType == null) {
            return 0.0;
        }

        TerritoryBadgeInventory inventory =
                badgeInventoryRepository.getOrCreate(territory.getKey());

        double total = 0.0;

        for (UUID badgeId : inventory.getBadgeSlots().values()) {
            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            for (BadgeEffect effect : badge.getEffects()) {
                if (effect.getType() == targetType) {
                    total += effect.getValue();
                }
            }
        }

        return total;
    }

    public double getTotalEffectPercent(
            Territory territory,
            BadgeEffectType targetType,
            Player player,
            TeamManager teamManager
    ) {
        return getTotalEffectPercent(
                territory,
                targetType,
                player,
                teamManager,
                null
        );
    }

    public double getTotalEffectPercent(
            Territory territory,
            BadgeEffectType targetType,
            Player player,
            TeamManager teamManager,
            String targetName
    ) {
        if (!canApplyToPlayer(territory, player, teamManager)) {
            return 0.0;
        }

        if (territory == null || targetType == null) {
            return 0.0;
        }

        TerritoryBadgeInventory inventory =
                badgeInventoryRepository.getOrCreate(territory.getKey());

        double total = 0.0;

        for (UUID badgeId : inventory.getBadgeSlots().values()) {
            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            for (BadgeEffect effect : badge.getEffects()) {
                if (effect.getType() != targetType) {
                    continue;
                }

                if (!matchesTargetName(effect, targetName)) {
                    continue;
                }

                total += effect.getValue();
            }
        }

        return total;
    }

    public BadgeTargetScope getTargetScope(Territory territory) {
        if (territory == null) {
            return BadgeTargetScope.ALL;
        }

        TerritoryBadgeInventory inventory =
                badgeInventoryRepository.getOrCreate(territory.getKey());

        for (UUID badgeId : inventory.getBadgeSlots().values()) {
            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            for (BadgeEffect effect : badge.getEffects()) {
                if (effect.getType() != BadgeEffectType.TARGET_SCOPE) {
                    continue;
                }

                return parseTargetScope(effect.getTargetName());
            }
        }

        return BadgeTargetScope.ALL;
    }

    private boolean canApplyToPlayer(
            Territory territory,
            Player player,
            TeamManager teamManager
    ) {
        if (territory == null || player == null) {
            return false;
        }

        BadgeTargetScope scope = getTargetScope(territory);

        switch (scope) {
            case ME:
                return player.getUniqueId().equals(territory.getLandOwnerPlayerId());
            case TEAM:
                return isSameTeamOrLandOwner(territory, player, teamManager);
            case OTHER:
                return !isSameTeamOrLandOwner(territory, player, teamManager);
            case ALL:
            default:
                return true;
        }
    }

    private boolean isSameTeamOrLandOwner(
            Territory territory,
            Player player,
            TeamManager teamManager
    ) {
        if (player.getUniqueId().equals(territory.getLandOwnerPlayerId())) {
            return true;
        }

        if (territory.getOwnerTeamId() == null) {
            return false;
        }

        Team team = teamManager.getTeamByPlayer(player.getUniqueId());

        return team != null && territory.getOwnerTeamId().equals(team.getTeamId());
    }

    private BadgeTargetScope parseTargetScope(String raw) {
        if (raw == null) {
            return BadgeTargetScope.ALL;
        }

        try {
            return BadgeTargetScope.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            return BadgeTargetScope.ALL;
        }
    }

    private boolean matchesTargetName(BadgeEffect effect, String targetName) {
        if (targetName == null || targetName.isBlank()) {
            return true;
        }

        if (!effect.hasTargetName()) {
            return true;
        }

        return effect.getTargetName().equalsIgnoreCase(targetName);
    }
}
