package com.nyarpee.market.ui;

import com.nyarpee.market.MarketListing;
import com.nyarpee.market.MarketService;
import com.nyarpee.badge.BadgeDisplayService;
import com.nyarpee.economy.GoldFormat;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

public class MyMarketMenu {

    private static final String TITLE = "My Market Listings";
    private static final int SIZE = 54;
    private static final int LISTING_SLOTS = 18;

    private final MarketService marketService;
    private final BadgeDisplayService badgeDisplayService;

    public MyMarketMenu(
            MarketService marketService,
            BadgeDisplayService badgeDisplayService
    ) {
        this.marketService = marketService;
        this.badgeDisplayService = badgeDisplayService;
    }

    public Inventory createInventory(Player player, int page) {
        MyMarketMenuHolder holder = new MyMarketMenuHolder(page);

        Inventory inventory = Bukkit.createInventory(
                holder,
                SIZE,
                TITLE
        );

        List<MarketListing> listings =
                marketService.getListingsBySeller(player);

        int startIndex = 0;
        int endIndex = Math.min(startIndex + LISTING_SLOTS, listings.size());

        int slot = 0;

        for (int i = startIndex; i < endIndex; i++) {
            MarketListing listing = listings.get(i);


            ItemStack item = listing.getItem().clone();
            item = badgeDisplayService.refreshItem(item);
            // ItemStack item = listing.getItem();
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                meta.setLore(List.of(
                        "§7Price: §e" + GoldFormat.format(listing.getPrice()) + " gold",
                        "§7Status: §f" + getDisplayStatus(listing),
                        "§7Time left: §f" + getRemainingTimeText(listing),
                        listing.isExpired() && listing.isActive()
                                ? "§7Click to reclaim expired item"
                                : "§7Click to cancel and reclaim"
                ));
                item.setItemMeta(meta);
            }

            inventory.setItem(slot, item);
            holder.setListingId(slot, listing.getListingId());
            slot++;
        }

        while (slot < LISTING_SLOTS) {
            inventory.setItem(
                    slot,
                    createButton(
                            Material.LIME_STAINED_GLASS_PANE,
                            "§aClick to list item"
                    )
            );
            slot++;
        }

        for (int i = 18; i <= 44; i++) {
            inventory.setItem(
                    i,
                    createButton(
                            Material.GRAY_STAINED_GLASS_PANE,
                            "§8Locked"
                    )
            );
        }

        for (int i = 45; i <= 53; i++) {
            inventory.setItem(
                    i,
                    createButton(
                            Material.BLACK_STAINED_GLASS_PANE,
                            "§8"
                    )
            );
        }

        inventory.setItem(49, createButton(Material.CHEST, "§eBack to Market"));
        inventory.setItem(51, createButton(Material.BLACK_STAINED_GLASS_PANE, "§cClose"));

        badgeDisplayService.refreshInventory(
                inventory
        );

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

    private String getDisplayStatus(MarketListing listing) {
        if (listing.isActive() && listing.isExpired()) {
            return "EXPIRED";
        }

        return listing.getStatus().name();
    }

    private String getRemainingTimeText(MarketListing listing) {
        if (!listing.isActive()) {
            return "-";
        }

        long remainingMillis = listing.getExpiresAtMillis() - System.currentTimeMillis();

        if (remainingMillis <= 0L) {
            return "Expired";
        }

        long remainingMinutes = (remainingMillis + 59_999L) / 60_000L;
        long hours = remainingMinutes / 60L;
        long minutes = remainingMinutes % 60L;

        if (hours > 0L) {
            return hours + "h " + minutes + "m";
        }

        return minutes + "m";
    }

    public static class MyMarketMenuHolder implements InventoryHolder {

        private final int page;

        private final Map<Integer, UUID> slotListingIds = new HashMap<>();

        public void setListingId(int slot, UUID listingId) {
            slotListingIds.put(slot, listingId);
        }

        public UUID getListingId(int slot) {
            return slotListingIds.get(slot);
        }

        public MyMarketMenuHolder(int page) {
            this.page = page;
        }

        public int getPage() {
            return page;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
