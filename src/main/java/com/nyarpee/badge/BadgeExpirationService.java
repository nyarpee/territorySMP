package com.nyarpee.badge;

public class BadgeExpirationService {

    private final BadgeManager badgeManager;

    public BadgeExpirationService(
            BadgeManager badgeManager
    ) {
        this.badgeManager = badgeManager;
    }

    public void tick(long elapsedMillis) {
        for (Badge badge : badgeManager.getBadges()) {
            if (badge.getRemainingMillis() < 0) {
                continue;
            }

            if (badge.isExpired()) {
                continue;
            }

            badge.reduceRemainingMillis(elapsedMillis);
        }
    }
}