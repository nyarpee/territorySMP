package com.nyarpee.badge;

public class BadgeEffect {

    private final BadgeEffectType type;
    private final double value;
    private final String targetName;

    public BadgeEffect(BadgeEffectType type, double value) {
        this(type, value, null);
    }

    public BadgeEffect(BadgeEffectType type, double value, String targetName) {
        this.type = type;
        this.value = value;
        this.targetName = targetName;
    }

    public BadgeEffectType getType() {
        return type;
    }

    public double getValue() {
        return value;
    }

    public String getTargetName() {
        return targetName;
    }

    public boolean hasTargetName() {
        return targetName != null && !targetName.isBlank();
    }
}