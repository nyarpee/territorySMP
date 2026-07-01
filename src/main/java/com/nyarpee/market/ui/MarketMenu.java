package com.nyarpee.market.ui;

import com.nyarpee.badge.BadgeDisplayService;
import com.nyarpee.economy.GoldFormat;
import com.nyarpee.market.MarketListing;
import com.nyarpee.market.MarketSortMode;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MarketMenu {

    private static final String TITLE = "Market";
    private static final int SIZE = 54;
    private static final int ITEMS_PER_PAGE = 45;

    private final BadgeDisplayService badgeDisplayService;

    public MarketMenu(BadgeDisplayService badgeDisplayService) {
        this.badgeDisplayService = badgeDisplayService;
    }

    public Inventory createInventory(List<MarketListing> listings, int page) {
        return createInventory(listings, page, "", MarketSortMode.LATEST);
    }

    public Inventory createInventory(
            List<MarketListing> listings,
            int page,
            String searchQuery,
            MarketSortMode sortMode
    ) {
        MarketMenuHolder holder = new MarketMenuHolder(page, searchQuery, sortMode);

        Inventory inventory = Bukkit.createInventory(
                holder,
                SIZE,
                TITLE
        );

        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, listings.size());

        int slot = 0;

        for (int i = startIndex; i < endIndex; i++) {
            MarketListing listing = listings.get(i);

            ItemStack displayItem = listing.getItem().clone();

            displayItem = badgeDisplayService.refreshItem(displayItem);

            ItemMeta meta = displayItem.getItemMeta();

            if (meta != null) {
                List<String> lore = meta.getLore();

                if (lore == null) {
                    lore = new ArrayList<>();
                } else {
                    lore = new ArrayList<>(lore);
                }

                lore.add("§8----------------");
                lore.add("§7Seller: §f" + listing.getSellerName());
                lore.add("§7Price: §e" + GoldFormat.format(listing.getPrice()) + " gold");
                lore.add("§7Click to buy");

                meta.setLore(lore);
                displayItem.setItemMeta(meta);
            }

            inventory.setItem(slot, displayItem);
            holder.setListingId(slot, listing.getListingId());

            slot++;
        }

        inventory.setItem(45, createButton(Material.ARROW, "§ePrevious Page"));
        inventory.setItem(47, createSearchButton(searchQuery));
        inventory.setItem(48, createFilterButton(sortMode));
        inventory.setItem(49, createButton(Material.CHEST, "§eMy Listings"));
        inventory.setItem(51, createButton(Material.BLACK_STAINED_GLASS_PANE, "§cBack"));
        inventory.setItem(53, createButton(Material.ARROW, "§eNext Page"));

        return inventory;
    }

    private ItemStack createSearchButton(String searchQuery) {
        String query = searchQuery == null || searchQuery.isBlank()
                ? "None"
                : searchQuery;

        return createButton(
                Material.OAK_SIGN,
                "§eSearch",
                List.of(
                        "§7Current: §f" + query,
                        "§7Click to type a keyword.",
                        "§8Leave blank to clear search."
                )
        );
    }

    private ItemStack createFilterButton(MarketSortMode sortMode) {
        MarketSortMode effectiveSortMode = sortMode == null ? MarketSortMode.LATEST : sortMode;

        return createButton(
                Material.DROPPER,
                "§eFilter: §f" + effectiveSortMode.getLabel(),
                List.of(
                        "§7Click to switch filter.",
                        "§8Latest -> Oldest -> Min Price -> Max Price"
                )
        );
    }

    private ItemStack createButton(Material material, String name) {
        return createButton(material, name, null);
    }

    private ItemStack createButton(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);

            if (lore != null) {
                meta.setLore(lore);
            }

            item.setItemMeta(meta);
        }

        return item;
    }

    public static class MarketMenuHolder implements InventoryHolder {

        private final int page;
        private final String searchQuery;
        private final MarketSortMode sortMode;
        private final Map<Integer, UUID> slotListingIds = new HashMap<>();

        public MarketMenuHolder(int page) {
            this(page, "", MarketSortMode.LATEST);
        }

        public MarketMenuHolder(int page, String searchQuery, MarketSortMode sortMode) {
            this.page = page;
            this.searchQuery = searchQuery == null ? "" : searchQuery;
            this.sortMode = sortMode == null ? MarketSortMode.LATEST : sortMode;
        }

        public int getPage() {
            return page;
        }

        public String getSearchQuery() {
            return searchQuery;
        }

        public MarketSortMode getSortMode() {
            return sortMode;
        }

        public void setListingId(int slot, UUID listingId) {
            slotListingIds.put(slot, listingId);
        }

        public UUID getListingId(int slot) {
            return slotListingIds.get(slot);
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
