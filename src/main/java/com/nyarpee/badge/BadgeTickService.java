package com.nyarpee.badge;

public class BadgeTickService {

    private final BadgeManager badgeManager;

    public BadgeTickService(BadgeManager badgeManager) {
        this.badgeManager = badgeManager;
    }

    public void tick(long millis) {

        for (Badge badge : badgeManager.getBadges()) {

            if (badge.getState() != BadgeState.ACTIVE) {
                continue;
            }

            badge.reduceRemainingMillis(millis);
        }
    }
}