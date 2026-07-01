package com.nyarpee.ui;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeItemFactory;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.badge.BadgeState;
import com.nyarpee.territory.badge.TerritoryBadgeInventory;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class TerritoryBadgeMenuListener implements Listener {

    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final TerritoryBadgeInventoryRepository repository;

    public TerritoryBadgeMenuListener(
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            TerritoryBadgeInventoryRepository repository
    ) {
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.repository = repository;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();

        if (!(inventory.getHolder() instanceof TerritoryBadgeMenu.TerritoryBadgeMenuHolder holder)) {
            return;
        }

        String territoryKey = holder.getTerritoryKey();

        if (event.getPlayer() instanceof Player player
                && !player.getUniqueId().equals(holder.getEditorPlayerId())) {
            player.sendMessage("You cannot update this territory badge menu.");
            return;
        }

        TerritoryBadgeInventory badgeInventory = repository.getOrCreate(territoryKey);

        Map<Integer, UUID> newBadgeSlots = new HashMap<>();

        for (int slot = 0; slot < badgeInventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);

            if (!badgeItemFactory.isBadgeItem(item)) {
                continue;
            }

            UUID badgeId = badgeItemFactory.readBadgeId(item);

            if (badgeId == null) {
                continue;
            }

            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            newBadgeSlots.put(slot, badgeId);
            badge.setState(BadgeState.ACTIVE);
        }

        for (UUID oldBadgeId : new HashSet<>(badgeInventory.getBadgeSlots().values())) {
            if (!newBadgeSlots.containsValue(oldBadgeId)) {
                Badge badge = badgeManager.getBadge(oldBadgeId);

                if (badge != null && badge.getState() != BadgeState.EXPIRED) {
                    badge.setState(BadgeState.ITEM);
                }
            }
        }

        badgeInventory.clear();

        for (Map.Entry<Integer, UUID> entry : newBadgeSlots.entrySet()) {
            badgeInventory.setBadge(entry.getKey(), entry.getValue());
        }

        repository.save(badgeInventory);

        if (event.getPlayer() instanceof Player player) {
            player.sendMessage("§aTerritory badges updated.");
        }
    }
}
