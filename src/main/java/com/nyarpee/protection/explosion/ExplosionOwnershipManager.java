package com.nyarpee.protection.explosion;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ExplosionOwnershipManager {

    private final Map<UUID, ExplosionOwner> explosionOwners = new HashMap<>();

    public void register(UUID tntId, UUID playerId, UUID teamId) {
        if (tntId == null || playerId == null) {
            return;
        }

        explosionOwners.put(tntId, new ExplosionOwner(playerId, teamId));
    }

    public ExplosionOwner getOwner(UUID tntId) {
        if (tntId == null) {
            return null;
        }

        return explosionOwners.get(tntId);
    }

    public UUID getOwnerTeamId(UUID tntId) {
        ExplosionOwner owner = getOwner(tntId);
        return owner == null ? null : owner.getTeamId();
    }

    public void remove(UUID tntId) {
        if (tntId == null) {
            return;
        }

        explosionOwners.remove(tntId);
    }

    public boolean hasOwner(UUID tntId) {
        return getOwner(tntId) != null;
    }

    public void clear() {
        explosionOwners.clear();
    }
}
