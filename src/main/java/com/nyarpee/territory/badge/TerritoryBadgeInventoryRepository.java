package com.nyarpee.territory.badge;

import java.util.Collection;

public interface TerritoryBadgeInventoryRepository {

    TerritoryBadgeInventory getOrCreate(String territoryKey);

    void save(TerritoryBadgeInventory inventory);

    Collection<TerritoryBadgeInventory> findAll();
}
