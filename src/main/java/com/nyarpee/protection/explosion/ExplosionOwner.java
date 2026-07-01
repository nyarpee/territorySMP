package com.nyarpee.protection.explosion;

import java.util.UUID;

public class ExplosionOwner {

    private final UUID playerId;
    private final UUID teamId;

    public ExplosionOwner(UUID playerId, UUID teamId) {
        this.playerId = playerId;
        this.teamId = teamId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public UUID getTeamId() {
        return teamId;
    }
}
