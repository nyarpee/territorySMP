package com.nyarpee.market.ui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MarketListingCreateMenu {

    private static final String TITLE = "Create Market Listing";
    private static final int SIZE = 9;

    public Inventory createInventory() {
        Inventory inventory = Bukkit.createInventory(
                new MarketListingCreateMenuHolder(),
                SIZE,
                TITLE
        );

        for (int i = 0; i < SIZE; i++) {
            inventory.setItem(i, createButton(
                    Material.BLACK_STAINED_GLASS_PANE,
                    "§8"
            ));
        }

        inventory.setItem(3, createButton(Material.RED_STAINED_GLASS_PANE, "§cCancel"));
        inventory.setItem(4, null);
        inventory.setItem(5, createButton(Material.LIME_STAINED_GLASS_PANE, "§aConfirm"));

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

    public static class MarketListingCreateMenuHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public Inventory createInventory(ItemStack item) {
        Inventory inventory = createInventory();

        if (item != null && item.getType() != Material.AIR) {
            inventory.setItem(4, item.clone());
        }

        return inventory;
    }
}
