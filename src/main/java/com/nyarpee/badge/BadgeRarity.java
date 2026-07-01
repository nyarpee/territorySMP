package com.nyarpee.badge;

public enum BadgeRarity {
    COMMON(
            "Common",
            0.50,
            15.0,
            10
    ),

    UNCOMMON(
            "Uncommon",
            0.30,
            25.0,
            20
    ),

    RARE(
            "Rare",
            0.15,
            35.0,
            30
    ),

    EPIC(
            "Epic",
            0.04,
            45.0,
            40
    ),

    LEGENDARY(
            "Legendary",
            0.01,
            55.0,
            50
    ),

    UNIQUE(
            "Unique",
            0.0001,
            55.0,
            -1
    );

    private final String displayName;
    private final double weight;
    private final double basePercent;
    private final int baseDays;

    BadgeRarity(
            String displayName,
            double weight,
            double basePercent,
            int baseDays
    ) {
        this.displayName = displayName;
        this.weight = weight;
        this.basePercent = basePercent;
        this.baseDays = baseDays;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getWeight() {
        return weight;
    }

    public double getBasePercent() {
        return basePercent;
    }

    public int getBaseDays() {
        return baseDays;
    }

    public boolean isPermanent() {
        return this == UNIQUE;
    }
}