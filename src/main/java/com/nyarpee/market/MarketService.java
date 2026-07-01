package com.nyarpee.market;

import com.nyarpee.economy.GoldAccountManager;
import com.nyarpee.economy.GoldFormat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class MarketService {

    private static final long LISTING_DURATION_MILLIS =
            24L * 60L * 60L * 1000L;
    private static final double MARKET_FEE_RATE = 0.05;

    private final GoldAccountManager goldAccountManager;
    private final MarketRepository marketRepository;

    public MarketService(
            MarketRepository marketRepository,
            GoldAccountManager goldAccountManager
    ) {
        this.marketRepository = marketRepository;
        this.goldAccountManager = goldAccountManager;
    }

    public boolean sellHeldItem(Player player, double price) {
        if (!Double.isFinite(price) || price <= 0) {
            player.sendMessage(ChatColor.RED + "Price must be greater than 0.");
            return false;
        }

        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || item.getType() == Material.AIR) {
            player.sendMessage(ChatColor.RED + "Hold the item you want to sell.");
            return false;
        }

        ItemStack listingItem = item.clone();

        boolean success = listItem(player, listingItem, price);

        if (!success) {
            return false;
        }

        player.getInventory().setItemInMainHand(null);

        return true;
    }

    public List<MarketListing> getAllListings() {
        return getListings("", MarketSortMode.LATEST);
    }

    public List<MarketListing> getListingsBySeller(Player player) {
        return marketRepository.findBySeller(player.getUniqueId()).stream()
                .filter(MarketListing::isActive)
                .toList();
    }

    public List<MarketListing> searchListings(String keyword) {
        return getListings(keyword, MarketSortMode.LATEST);
    }

    public List<MarketListing> getListings(String keyword, MarketSortMode sortMode) {
        String query = keyword == null ? "" : keyword.trim();
        MarketSortMode effectiveSortMode = sortMode == null ? MarketSortMode.LATEST : sortMode;

        return marketRepository.findAll().stream()
                .filter(MarketListing::isActive)
                .filter(listing -> !listing.isExpired())
                .filter(listing -> matchesKeyword(listing, query))
                .sorted(getComparator(effectiveSortMode))
                .toList();
    }

    private boolean matchesKeyword(MarketListing listing, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String lowerKeyword = keyword.toLowerCase();
        ItemStack item = listing.getItem();
        String typeName = item.getType().name().toLowerCase();
        String displayName = "";

        if (item.hasItemMeta()
                && item.getItemMeta().hasDisplayName()) {
            displayName = item.getItemMeta().getDisplayName().toLowerCase();
        }

        return typeName.contains(lowerKeyword)
                || displayName.contains(lowerKeyword)
                || listing.getSellerName().toLowerCase().contains(lowerKeyword);
    }

    private Comparator<MarketListing> getComparator(MarketSortMode sortMode) {
        switch (sortMode) {
            case OLDEST:
                return Comparator.comparingLong(MarketListing::getCreatedAtMillis);

            case MIN_PRICE:
                return Comparator.comparingDouble(MarketListing::getPrice)
                        .thenComparing(Comparator.comparingLong(MarketListing::getCreatedAtMillis).reversed());

            case MAX_PRICE:
                return Comparator.comparingDouble(MarketListing::getPrice)
                        .reversed()
                        .thenComparing(Comparator.comparingLong(MarketListing::getCreatedAtMillis).reversed());

            case LATEST:
            default:
                return Comparator.comparingLong(MarketListing::getCreatedAtMillis).reversed();
        }
    }

    public boolean buyListing(Player buyer, UUID listingId) {
        MarketListing listing = marketRepository.findById(listingId);

        if (listing == null || !listing.isActive() || listing.isExpired()) {
            buyer.sendMessage(ChatColor.RED + "This listing is no longer available.");
            return false;
        }

        if (listing.getSellerId().equals(buyer.getUniqueId())) {
            buyer.sendMessage(ChatColor.RED + "You cannot buy your own listing.");
            return false;
        }

        double price = listing.getPrice();

        if (goldAccountManager.getBalance(buyer.getUniqueId()) < price) {
            buyer.sendMessage(ChatColor.RED + "Not enough gold.");
            return false;
        }

        ItemStack item = listing.getItem();

        HashMap<Integer, ItemStack> leftover =
                buyer.getInventory().addItem(item);

        if (!leftover.isEmpty()) {
            buyer.sendMessage(ChatColor.RED + "Your inventory is full.");
            return false;
        }

        double fee = price * MARKET_FEE_RATE;
        double sellerReceive = price - fee;

        goldAccountManager.getOrCreate(buyer.getUniqueId()).removeBalance(price);
        goldAccountManager.getOrCreate(listing.getSellerId()).addBalance(sellerReceive);

        listing.markSold();
        marketRepository.save(listing);

        buyer.sendMessage(ChatColor.GREEN + "Purchased item for "
                + ChatColor.YELLOW + GoldFormat.format(price)
                + ChatColor.GREEN + " gold.");

        Player seller = Bukkit.getPlayer(listing.getSellerId());
        if (seller != null && seller.isOnline()) {
            seller.sendMessage(ChatColor.GREEN + "Your market listing was sold for "
                    + ChatColor.YELLOW + GoldFormat.format(price)
                    + ChatColor.GREEN + " gold.");
            seller.sendMessage(ChatColor.GRAY + "Market fee burned: "
                    + ChatColor.YELLOW + GoldFormat.format(fee)
                    + ChatColor.GRAY + " gold. You received "
                    + ChatColor.YELLOW + GoldFormat.format(sellerReceive)
                    + ChatColor.GRAY + " gold.");
        }

        return true;
    }

    public boolean listItem(Player player, ItemStack item, double price) {
        if (!Double.isFinite(price) || price <= 0) {
            player.sendMessage(ChatColor.RED + "Price must be greater than 0.");
            return false;
        }

        if (item == null || item.getType() == Material.AIR) {
            player.sendMessage(ChatColor.RED + "No item selected.");
            return false;
        }

        MarketListing listing = new MarketListing(
                player.getUniqueId(),
                player.getName(),
                item.clone(),
                price,
                LISTING_DURATION_MILLIS
        );

        marketRepository.save(listing);

        player.sendMessage(ChatColor.GREEN + "Item listed on market.");
        player.sendMessage(ChatColor.GRAY + "Price: "
                + ChatColor.YELLOW + GoldFormat.format(price)
                + ChatColor.GRAY + " gold");
        player.sendMessage(ChatColor.GRAY + "Fee on sale: "
                + ChatColor.YELLOW + "5%");
        player.sendMessage(ChatColor.GRAY + "Expires in: "
                + ChatColor.WHITE + "24h");

        return true;
    }

    public boolean cancelListing(Player player, UUID listingId) {
        MarketListing listing = marketRepository.findById(listingId);

        if (listing == null || !listing.isActive()) {
            player.sendMessage(ChatColor.RED + "This listing is no longer available.");
            return false;
        }

        if (!listing.getSellerId().equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You can only cancel your own listing.");
            return false;
        }

        HashMap<Integer, ItemStack> leftover =
                player.getInventory().addItem(listing.getItem());

        if (!leftover.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Your inventory is full.");
            return false;
        }

        listing.markCancelled();
        marketRepository.save(listing);

        player.sendMessage(ChatColor.GREEN + "Listing cancelled. Item returned.");
        return true;
    }
}
