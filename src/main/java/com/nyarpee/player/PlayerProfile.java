package com.nyarpee.player;

import java.util.UUID;

public class PlayerProfile {

    private final UUID playerId;
    private String name;

    private int kills;
    private int deaths;

    private long firstJoinTimeMillis;
    private long lastJoinTimeMillis;
    private long playTimeMillis;
    private boolean tutorialMessagesHidden;
    private boolean starterGoldClaimed;
    private int starterShopPurchases;

    public PlayerProfile(UUID playerId, String name) {
        this.playerId = playerId;
        this.name = name;

        long now = System.currentTimeMillis();
        this.firstJoinTimeMillis = now;
        this.lastJoinTimeMillis = now;
        this.playTimeMillis = 0L;
        this.starterGoldClaimed = false;
        this.starterShopPurchases = 0;
    }

    public PlayerProfile(
            UUID playerId,
            String name,
            int kills,
            int deaths,
            long firstJoinTimeMillis,
            long lastJoinTimeMillis,
            long playTimeMillis
    ) {
        this(
                playerId,
                name,
                kills,
                deaths,
                firstJoinTimeMillis,
                lastJoinTimeMillis,
                playTimeMillis,
                false,
                false
        );
    }

    public PlayerProfile(
            UUID playerId,
            String name,
            int kills,
            int deaths,
            long firstJoinTimeMillis,
            long lastJoinTimeMillis,
            long playTimeMillis,
            boolean tutorialMessagesHidden
    ) {
        this(
                playerId,
                name,
                kills,
                deaths,
                firstJoinTimeMillis,
                lastJoinTimeMillis,
                playTimeMillis,
                tutorialMessagesHidden,
                false,
                0
        );
    }

    public PlayerProfile(
            UUID playerId,
            String name,
            int kills,
            int deaths,
            long firstJoinTimeMillis,
            long lastJoinTimeMillis,
            long playTimeMillis,
            boolean tutorialMessagesHidden,
            boolean starterGoldClaimed
    ) {
        this(
                playerId,
                name,
                kills,
                deaths,
                firstJoinTimeMillis,
                lastJoinTimeMillis,
                playTimeMillis,
                tutorialMessagesHidden,
                starterGoldClaimed,
                0
        );
    }

    public PlayerProfile(
            UUID playerId,
            String name,
            int kills,
            int deaths,
            long firstJoinTimeMillis,
            long lastJoinTimeMillis,
            long playTimeMillis,
            boolean tutorialMessagesHidden,
            boolean starterGoldClaimed,
            int starterShopPurchases
    ) {
        this.playerId = playerId;
        this.name = name;
        this.kills = kills;
        this.deaths = deaths;
        this.firstJoinTimeMillis = firstJoinTimeMillis;
        this.lastJoinTimeMillis = lastJoinTimeMillis;
        this.playTimeMillis = playTimeMillis;
        this.tutorialMessagesHidden = tutorialMessagesHidden;
        this.starterGoldClaimed = starterGoldClaimed;
        this.starterShopPurchases = Math.max(0, starterShopPurchases);
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getName() {
        return name;
    }

    public void updateName(String name) {
        this.name = name;
    }

    public int getKills() {
        return kills;
    }

    public void addKill() {
        this.kills++;
    }

    public int getDeaths() {
        return deaths;
    }

    public void addDeath() {
        this.deaths++;
    }

    public long getFirstJoinTimeMillis() {
        return firstJoinTimeMillis;
    }

    public long getLastJoinTimeMillis() {
        return lastJoinTimeMillis;
    }

    public void setLastJoinTimeMillis(long lastJoinTimeMillis) {
        this.lastJoinTimeMillis = lastJoinTimeMillis;
    }

    public long getPlayTimeMillis() {
        return playTimeMillis;
    }

    public void addPlayTimeMillis(long millis) {
        this.playTimeMillis += millis;
    }

    public boolean isTutorialMessagesHidden() {
        return tutorialMessagesHidden;
    }

    public void setTutorialMessagesHidden(boolean tutorialMessagesHidden) {
        this.tutorialMessagesHidden = tutorialMessagesHidden;
    }

    public boolean isStarterGoldClaimed() {
        return starterGoldClaimed;
    }

    public void setStarterGoldClaimed(boolean starterGoldClaimed) {
        this.starterGoldClaimed = starterGoldClaimed;
    }

    public int getStarterShopPurchases() {
        return starterShopPurchases;
    }

    public int getRemainingStarterShopPurchases() {
        return Math.max(0, 3 - starterShopPurchases);
    }

    public boolean hasStarterShopDiscount() {
        return getRemainingStarterShopPurchases() > 0;
    }

    public void addStarterShopPurchase() {
        this.starterShopPurchases++;
    }
}
