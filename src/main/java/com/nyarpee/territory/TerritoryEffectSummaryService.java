package com.nyarpee.territory;

import com.nyarpee.badge.*;
import com.nyarpee.territory.badge.*;

import java.util.UUID;

public class TerritoryEffectSummaryService {

    private final BadgeManager badgeManager;
    private final TerritoryBadgeInventoryRepository repository;

    public TerritoryEffectSummaryService(
            BadgeManager badgeManager,
            TerritoryBadgeInventoryRepository repository
    ) {
        this.badgeManager = badgeManager;
        this.repository = repository;
    }

    public TerritoryEffectSummary summarize(Territory territory) {

        TerritoryEffectSummary summary =
                new TerritoryEffectSummary();

        TerritoryBadgeInventory inventory =
                repository.getOrCreate(territory.getKey());

        for (UUID badgeId : inventory.getBadgeSlots().values()) {

            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            switch (badge.getCategory()) {

                case MOB:
                    summary.addMobBadge();
                    break;

                case CROP:
                    summary.addCropBadge();
                    break;

                case MINING:
                    summary.addMiningBadge();
                    break;

                case UTILITY:
                    summary.addUtilityBadge();
                    break;
            }

            for (BadgeEffect effect : badge.getEffects()) {

                if (effect.getType() == BadgeEffectType.ATTACK_PERCENT) {
                    summary.addAttackPercent(effect.getValue());
                }

                if (effect.getType() == BadgeEffectType.DEFENSE_PERCENT) {
                    summary.addDefensePercent(effect.getValue());
                }
            }
        }

        return summary;
    }
}