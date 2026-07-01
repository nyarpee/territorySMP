package com.nyarpee.badge;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class BadgeDisplayService {

    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;

    public BadgeDisplayService(
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory
    ) {
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
    }

    public ItemStack refreshItem(ItemStack item) {
        if (!badgeItemFactory.isBadgeItem(item)) {
            return item;
        }

        UUID badgeId = badgeItemFactory.readBadgeId(item);

        if (badgeId == null) {
            return item;
        }

        Badge badge = badgeManager.getBadge(badgeId);

        if (badge == null) {
            return item;
        }

        return badgeItemFactory.createBadgeItem(badge);
    }

    public void refreshInventory(Inventory inventory) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);

            if (!badgeItemFactory.isBadgeItem(item)) {
                continue;
            }

            inventory.setItem(slot, refreshItem(item));
        }
    }

    public void refreshContents(ItemStack[] contents) {
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];

            if (!badgeItemFactory.isBadgeItem(item)) {
                continue;
            }

            contents[i] = refreshItem(item);
        }
    }
}