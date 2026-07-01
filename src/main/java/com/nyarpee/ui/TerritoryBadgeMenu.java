package com.nyarpee.ui;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeItemFactory;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.badge.TerritoryBadgeInventory;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;
import com.nyarpee.badge.BadgeDisplayService;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.UUID;

public class TerritoryBadgeMenu {

    private static final String TITLE = "Territory Badges";
    private static final int MENU_SIZE = 9;

    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final TerritoryBadgeInventoryRepository repository;
    private final BadgeDisplayService badgeDisplayService;

    public TerritoryBadgeMenu(
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            TerritoryBadgeInventoryRepository repository,
            BadgeDisplayService badgeDisplayService
    ) {
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.repository = repository;
        this.badgeDisplayService = badgeDisplayService;
    }

    public Inventory createInventory(Territory territory) {
        return createInventory(territory, territory.getLandOwnerPlayerId());
    }

    public Inventory createInventory(Territory territory, UUID editorPlayerId) {
        TerritoryBadgeInventory badgeInventory = repository.getOrCreate(
                territory.getKey()
        );

        Inventory inventory = Bukkit.createInventory(
                new TerritoryBadgeMenuHolder(
                        territory.getKey(),
                        editorPlayerId
                ),
                MENU_SIZE,
                TITLE
        );

        for (Map.Entry<Integer, UUID> entry : badgeInventory.getBadgeSlots().entrySet()) {
            int slot = entry.getKey();
            UUID badgeId = entry.getValue();

            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            if (slot < 0 || slot >= inventory.getSize()) {
                continue;
            }

            ItemStack item = badgeItemFactory.createBadgeItem(badge);
            inventory.setItem(slot, item);
        }

        for (int slot = badgeInventory.getSize(); slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, createLockedSlot());
        }

        badgeDisplayService.refreshInventory(inventory);

        return inventory;
    }

    private ItemStack createLockedSlot() {
        ItemStack item = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName("§8Locked");
            item.setItemMeta(meta);
        }

        return item;
    }

    public static class TerritoryBadgeMenuHolder implements InventoryHolder {

        private final String territoryKey;
        private final UUID editorPlayerId;

        public TerritoryBadgeMenuHolder(
                String territoryKey,
                UUID editorPlayerId
        ) {
            this.territoryKey = territoryKey;
            this.editorPlayerId = editorPlayerId;
        }

        public String getTerritoryKey() {
            return territoryKey;
        }

        public UUID getEditorPlayerId() {
            return editorPlayerId;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
