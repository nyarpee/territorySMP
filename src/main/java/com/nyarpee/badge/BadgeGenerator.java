package com.nyarpee.badge;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BadgeGenerator {

    private static final double STAT_STANDARD_DEVIATION = 7.0;
    private static final double DAYS_STANDARD_DEVIATION = 5.0;

    private final Random random = new Random();

    public Badge generateMobBadge(EntityType entityType) {
        BadgeRarity rarity = rollRarity();

        return generateMobBadge(entityType, rarity);
    }

    public Badge generateMobBadge(EntityType entityType, BadgeRarity rarity) {

        String mobName = formatEntityName(entityType);
        String badgeName = rarity.getDisplayName() + " " + mobName + " Badge";

        int durationDays = rollDurationDays(rarity);
        long remainingMillis = rarity.isPermanent()
                ? -1L
                : durationDays * 24L * 60L * 60L * 1000L;

        Badge badge = new Badge(
                badgeName,
                BadgeCategory.MOB,
                1,
                remainingMillis
        );

        double dropRate = rollPercent(rarity.getBasePercent());
        double experience = rollPercent(rarity.getBasePercent());

        badge.addEffect(new BadgeEffect(
                BadgeEffectType.MOB_DROP_PERCENT,
                dropRate,
                mobName
        ));

        badge.addEffect(new BadgeEffect(
                BadgeEffectType.MOB_EXP_PERCENT,
                experience,
                mobName
        ));

        for (BadgeEffect bonus : rollBonusEffects(rarity)) {
            badge.addEffect(bonus);
        }

        return badge;
    }

    public Badge generateCropBadge(Material cropType) {
        BadgeRarity rarity = rollRarity();

        return generateCropBadge(cropType, rarity);
    }

    public Badge generateCropBadge(Material cropType, BadgeRarity rarity) {

        String cropName = formatMaterialName(cropType);
        String badgeName = rarity.getDisplayName() + " " + cropName + " Badge";

        int durationDays = rollDurationDays(rarity);
        long remainingMillis = rarity.isPermanent()
                ? -1L
                : durationDays * 24L * 60L * 60L * 1000L;

        Badge badge = new Badge(
                badgeName,
                BadgeCategory.CROP,
                1,
                remainingMillis
        );

        double growth = rollPercent(rarity.getBasePercent());
        double dropRate = rollPercent(rarity.getBasePercent());

        badge.addEffect(new BadgeEffect(
                BadgeEffectType.CROP_GROWTH_PERCENT,
                growth,
                cropName
        ));

        badge.addEffect(new BadgeEffect(
                BadgeEffectType.CROP_DROP_PERCENT,
                dropRate,
                cropName
        ));

        for (BadgeEffect bonus : rollBonusEffects(rarity)) {
            badge.addEffect(bonus);
        }

        return badge;
    }

    public Badge generateStatBadge(
            String statName,
            BadgeEffectType effectType,
            BadgeRarity rarity
    ) {
        int durationDays = rollDurationDays(rarity);
        long remainingMillis = rarity.isPermanent()
                ? -1L
                : durationDays * 24L * 60L * 60L * 1000L;

        Badge badge = new Badge(
                rarity.getDisplayName() + " " + statName + " Badge",
                BadgeCategory.UTILITY,
                1,
                remainingMillis
        );

        badge.addEffect(new BadgeEffect(
                effectType,
                rollSmallPercent()
        ));

        return badge;
    }

    public Badge generateTargetBadge() {
        BadgeTargetScope scope = rollTargetScope();

        Badge badge = new Badge(
                "Common Target " + formatEnumName(scope.name()) + " Badge",
                BadgeCategory.UTILITY,
                1,
                10L * 24L * 60L * 60L * 1000L
        );

        badge.addEffect(new BadgeEffect(
                BadgeEffectType.TARGET_SCOPE,
                0.0,
                scope.name().toLowerCase()
        ));

        return badge;
    }

    private BadgeTargetScope rollTargetScope() {
        BadgeTargetScope[] scopes = {
                BadgeTargetScope.TEAM,
                BadgeTargetScope.OTHER,
                BadgeTargetScope.ME
        };

        return scopes[random.nextInt(scopes.length)];
    }

    private BadgeRarity rollRarity() {
        if (random.nextDouble() < 0.0001) {
            return BadgeRarity.UNIQUE;
        }

        double roll = random.nextDouble();

        double cumulative = 0.0;

        for (BadgeRarity rarity : List.of(
                BadgeRarity.COMMON,
                BadgeRarity.UNCOMMON,
                BadgeRarity.RARE,
                BadgeRarity.EPIC,
                BadgeRarity.LEGENDARY
        )) {
            cumulative += rarity.getWeight();

            if (roll <= cumulative) {
                return rarity;
            }
        }

        return BadgeRarity.COMMON;
    }

    private double rollPercent(double basePercent) {
        double value =
                basePercent + random.nextGaussian() * STAT_STANDARD_DEVIATION;

        double min = 0.0;
        double max = basePercent * 2.0;

        return roundOneDecimal(clamp(value, min, max));
    }

    private int rollDurationDays(BadgeRarity rarity) {
        if (rarity.isPermanent()) {
            return -1;
        }

        double baseDays = rarity.getBaseDays();

        double value =
                baseDays + random.nextGaussian() * DAYS_STANDARD_DEVIATION;

        double min = 1.0;
        double max = baseDays * 2.0;

        return (int) Math.round(clamp(value, min, max));
    }

    private double rollSmallPercent() {
        double value = 7.0 + random.nextGaussian() * 5.0;

        return roundOneDecimal(clamp(value, 1.0, 20.0));
    }

    private List<BadgeEffect> rollBonusEffects(BadgeRarity rarity) {
        int count = rollBonusCount(rarity);

        List<BadgeEffect> effects = new ArrayList<>();

        List<BadgeEffectType> candidates = List.of(
                BadgeEffectType.SPEED_PERCENT,
                BadgeEffectType.ATTACK_PERCENT,
                BadgeEffectType.MAX_HEALTH_PERCENT
                // BadgeEffectType.MINING_SPEED_PERCENT
        );

        List<BadgeEffectType> available = new ArrayList<>(candidates);

        for (int i = 0; i < count; i++) {
            if (available.isEmpty()) {
                break;
            }

            BadgeEffectType type =
                    available.remove(random.nextInt(available.size()));

            double value = 1 + random.nextInt(5);

            effects.add(new BadgeEffect(type, value));
        }

        return effects;
    }

    private int rollBonusCount(BadgeRarity rarity) {
        double roll = random.nextDouble();

        switch (rarity) {
            case UNCOMMON:
                return rollBonusCountByThresholds(roll, 0.15, 0.85, 0.98);
            case RARE:
                return rollBonusCountByThresholds(roll, 0.10, 0.80, 0.97);
            case EPIC:
                return rollBonusCountByThresholds(roll, 0.05, 0.75, 0.96);
            case LEGENDARY:
                return rollBonusCountByThresholds(roll, 0.00, 0.70, 0.95);
            case UNIQUE:
                return rollBonusCountByThresholds(roll, 0.00, 0.60, 0.90);
            case COMMON:
            default:
                return rollBonusCountByThresholds(roll, 0.20, 0.90, 0.99);
        }
    }

    private int rollBonusCountByThresholds(
            double roll,
            double zeroThreshold,
            double oneThreshold,
            double twoThreshold
    ) {
        if (roll < zeroThreshold) {
            return 0;
        }

        if (roll < oneThreshold) {
            return 1;
        }

        if (roll < twoThreshold) {
            return 2;
        }

        return 3;
    }

    private String formatEntityName(EntityType entityType) {
        return formatEnumName(entityType.name());
    }

    private String formatMaterialName(Material material) {
        return formatEnumName(material.name());
    }

    private String formatEnumName(String enumName) {
        String[] parts = enumName.toLowerCase().split("_");

        StringBuilder builder = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            builder.append(Character.toUpperCase(part.charAt(0)));
            builder.append(part.substring(1));
            builder.append(" ");
        }

        return builder.toString().trim();
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
