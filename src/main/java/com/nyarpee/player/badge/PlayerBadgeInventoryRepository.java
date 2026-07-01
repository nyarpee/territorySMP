package com.nyarpee.player.badge;

import java.util.UUID;
import java.util.Collection;

public interface PlayerBadgeInventoryRepository {

    PlayerBadgeInventory getOrCreate(UUID playerId);

    void save(PlayerBadgeInventory inventory);

    Collection<PlayerBadgeInventory> findAll();
}
