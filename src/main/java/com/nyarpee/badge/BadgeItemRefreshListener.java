package com.nyarpee.badge;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.ItemStack;

public class BadgeItemRefreshListener implements Listener {

    private final BadgeDisplayService badgeDisplayService;

    public BadgeItemRefreshListener(
            BadgeDisplayService badgeDisplayService
    ) {
        this.badgeDisplayService = badgeDisplayService;
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        refreshPlayerInventory(player);
        player.updateInventory();
    }

    private void refreshPlayerInventory(Player player) {
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            ItemStack item = player.getInventory().getItem(slot);

            if (item == null) {
                continue;
            }

            ItemStack refreshed = badgeDisplayService.refreshItem(item);

            if (refreshed == item) {
                continue;
            }

            player.getInventory().setItem(slot, refreshed);
        }
    }
}