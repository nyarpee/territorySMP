package com.nyarpee.territory.badge;

import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

public class MemoryTerritoryBadgeInventoryRepository implements TerritoryBadgeInventoryRepository {

    private final Map<String, TerritoryBadgeInventory> inventories = new HashMap<>();

    @Override
    public TerritoryBadgeInventory getOrCreate(String territoryKey) {
        return inventories.computeIfAbsent(
                territoryKey,
                TerritoryBadgeInventory::new
        );
    }

    @Override
    public void save(TerritoryBadgeInventory inventory) {
        inventories.put(inventory.getTerritoryKey(), inventory);
    }

    @Override
    public Collection<TerritoryBadgeInventory> findAll() {
        return inventories.values();
    }
}
