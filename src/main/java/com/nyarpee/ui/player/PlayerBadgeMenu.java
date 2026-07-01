package com.nyarpee.ui.player;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeItemFactory;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.player.badge.PlayerBadgeInventory;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.badge.BadgeDisplayService;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.UUID;

public class PlayerBadgeMenu {

    private static final String TITLE = "Player Badges";

    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final PlayerBadgeInventoryRepository repository;
    private final BadgeDisplayService badgeDisplayService;

    public PlayerBadgeMenu(
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            PlayerBadgeInventoryRepository repository,
            BadgeDisplayService badgeDisplayService
    ) {
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.repository = repository;
        this.badgeDisplayService = badgeDisplayService;
    }

    public Inventory createInventory(Player player) {
        PlayerBadgeInventory badgeInventory =
                repository.getOrCreate(player.getUniqueId());

        Inventory inventory = Bukkit.createInventory(
                new PlayerBadgeMenuHolder(player.getUniqueId()),
                badgeInventory.getSize(),
                TITLE
        );

        for (Map.Entry<Integer, UUID> entry : badgeInventory.getBadgeSlots().entrySet()) {
            int slot = entry.getKey();
            UUID badgeId = entry.getValue();

            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            if (slot < 0 || slot >= badgeInventory.getEquipSlots()) {
                continue;
            }

            ItemStack item = badgeItemFactory.createBadgeItem(badge);
            inventory.setItem(slot, item);
        }

        for (int slot = badgeInventory.getEquipSlots(); slot < badgeInventory.getSize(); slot++) {
            inventory.setItem(
                    slot,
                    createButton(
                            Material.RED_STAINED_GLASS_PANE,
                            "§cLocked"
                    )
            );
        }

        badgeDisplayService.refreshInventory(inventory);

        return inventory;
    }

    private ItemStack createButton(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }

        return item;
    }

    public static class PlayerBadgeMenuHolder implements InventoryHolder {

        private final UUID playerId;

        public PlayerBadgeMenuHolder(UUID playerId) {
            this.playerId = playerId;
        }

        public UUID getPlayerId() {
            return playerId;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}