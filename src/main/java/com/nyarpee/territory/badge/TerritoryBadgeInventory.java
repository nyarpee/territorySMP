package com.nyarpee.territory.badge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TerritoryBadgeInventory {

    private static final int SIZE = 5;

    private final String territoryKey;
    private final Map<Integer, UUID> badgeSlots = new HashMap<>();

    public TerritoryBadgeInventory(String territoryKey) {
        this.territoryKey = territoryKey;
    }

    public String getTerritoryKey() {
        return territoryKey;
    }

    public int getSize() {
        return SIZE;
    }

    public Map<Integer, UUID> getBadgeSlots() {
        return badgeSlots;
    }

    public UUID getBadgeId(int slot) {
        return badgeSlots.get(slot);
    }

    public void setBadge(int slot, UUID badgeId) {
        if (slot < 0 || slot >= SIZE) return;

        if (badgeId == null) {
            badgeSlots.remove(slot);
            return;
        }

        badgeSlots.put(slot, badgeId);
    }

    public void clear() {
        badgeSlots.clear();
    }
}
