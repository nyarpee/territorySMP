package com.nyarpee.badge;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BadgeManager {

    private final Map<UUID, Badge> badges = new HashMap<>();

    public void register(Badge badge) {
        badges.put(badge.getBadgeId(), badge);
    }

    public Badge getBadge(UUID badgeId) {
        return badges.get(badgeId);
    }

    public Collection<Badge> getBadges() {
        return badges.values();
    }

    public void remove(UUID badgeId) {
        badges.remove(badgeId);
    }

    public void clearPersistentData() {
        badges.clear();
    }
}
