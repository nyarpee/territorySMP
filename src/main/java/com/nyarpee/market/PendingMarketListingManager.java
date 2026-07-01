package com.nyarpee.market;

import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PendingMarketListingManager {

    private final Map<UUID, ItemStack> pendingItems = new HashMap<>();

    public void setPendingItem(UUID playerId, ItemStack item) {
        if (item == null) {
            pendingItems.remove(playerId);
            return;
        }

        pendingItems.put(playerId, item.clone());
    }

    public ItemStack getPendingItem(UUID playerId) {
        ItemStack item = pendingItems.get(playerId);
        return item == null ? null : item.clone();
    }

    public ItemStack takePendingItem(UUID playerId) {
        ItemStack item = pendingItems.remove(playerId);
        return item == null ? null : item.clone();
    }

    public void clear(UUID playerId) {
        pendingItems.remove(playerId);
    }
}
