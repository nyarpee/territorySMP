package com.nyarpee.badge;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Badge {

    private final UUID badgeId;
    private final String name;
    private final int level;
    private final BadgeCategory category;

    private BadgeState state;
    private long remainingMillis;
    

    private final List<BadgeEffect> effects = new ArrayList<>();

    public Badge(String name, BadgeCategory category, int level, long remainingMillis) {
        this.badgeId = UUID.randomUUID();
        this.name = name;
        this.category = category;
        this.level = level;
        this.remainingMillis = remainingMillis;
        this.state = BadgeState.ITEM;
    }

    public Badge(
            UUID badgeId,
            String name,
            BadgeCategory category,
            int level,
            long remainingMillis,
            BadgeState state
    ) {
        this.badgeId = badgeId;
        this.name = name;
        this.category = category;
        this.level = level;
        this.remainingMillis = remainingMillis;
        this.state = state;
    }

    public UUID getBadgeId() {
        return badgeId;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public BadgeCategory getCategory() {
        return category;
    }

    public BadgeState getState() {
        return state;
    }

    public void setState(BadgeState state) {
        this.state = state;
    }

    public long getRemainingMillis() {
        return remainingMillis;
    }

    public void reduceRemainingMillis(long millis) {
        if (remainingMillis < 0) {
            return;
        }

        remainingMillis = Math.max(0L, remainingMillis - millis);

        if (remainingMillis <= 0L) {
            state = BadgeState.EXPIRED;
        }
    }

    public boolean isExpired() {
        return state == BadgeState.EXPIRED || remainingMillis == 0L;
    }

    public List<BadgeEffect> getEffects() {
        return effects;
    }

    public void addEffect(BadgeEffect effect) {
        if (effect != null) {
            effects.add(effect);
        }
    }
}
