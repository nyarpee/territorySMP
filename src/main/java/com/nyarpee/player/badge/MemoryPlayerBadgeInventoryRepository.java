package com.nyarpee.player.badge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Collection;

public class MemoryPlayerBadgeInventoryRepository
        implements PlayerBadgeInventoryRepository {

    private final Map<UUID, PlayerBadgeInventory> inventories =
            new HashMap<>();

    @Override
    public PlayerBadgeInventory getOrCreate(UUID playerId) {

        PlayerBadgeInventory inventory =
                inventories.get(playerId);

        if (inventory == null) {
            inventory = new PlayerBadgeInventory(playerId);
            inventories.put(playerId, inventory);
        }

        return inventory;
    }

    @Override
    public void save(PlayerBadgeInventory inventory) {
        inventories.put(
                inventory.getPlayerId(),
                inventory
        );
    }

    @Override
    public Collection<PlayerBadgeInventory> findAll() {
        return inventories.values();
    }
}
