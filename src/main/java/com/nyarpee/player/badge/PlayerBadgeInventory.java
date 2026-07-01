package com.nyarpee.player.badge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerBadgeInventory {

    private static final int SIZE = 9;
    private static final int EQUIP_SLOTS = 3;

    private final UUID playerId;
    private final Map<Integer, UUID> badgeSlots = new HashMap<>();

    public PlayerBadgeInventory(UUID playerId) {
        this.playerId = playerId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public int getSize() {
        return SIZE;
    }

    public int getEquipSlots() {
        return EQUIP_SLOTS;
    }

    public Map<Integer, UUID> getBadgeSlots() {
        return badgeSlots;
    }

    public UUID getBadgeId(int slot) {
        return badgeSlots.get(slot);
    }

    public void setBadge(int slot, UUID badgeId) {
        if (slot < 0 || slot >= EQUIP_SLOTS) {
            return;
        }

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