package com.nyarpee.shop;

import com.nyarpee.badge.BadgeEffectType;
import com.nyarpee.economy.GoldFormat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ShopMenu {

    private static final String TITLE = "Shop";
    private static final int SIZE = 54;

    private static final int[] LIMITED_SLOTS = {11, 13, 15};
    private static final int[] STATIC_SLOTS = {28, 29, 31, 33, 34};

    public Inventory createInventory(
            Player player,
            ShopService shopService
    ) {
        ShopMenuHolder holder = new ShopMenuHolder();

        Inventory inventory = Bukkit.createInventory(
                holder,
                SIZE,
                TITLE
        );

        fillBackground(inventory);

        inventory.setItem(
                4,
                createInfoItem(
                        Material.CLOCK,
                        ChatColor.GOLD + "Limited Shop",
                        List.of(
                                ChatColor.GRAY + "Refresh: "
                                        + ChatColor.WHITE
                                        + formatRemaining(shopService.getRemainingRefreshMillis()),
                                ChatColor.GRAY + "Limited badges roll stats on purchase."
                        )
                )
        );

        List<ShopOffer> limitedOffers = shopService.getLimitedOffers();

        for (int i = 0; i < LIMITED_SLOTS.length && i < limitedOffers.size(); i++) {
            ShopOffer offer = limitedOffers.get(i);
            int slot = LIMITED_SLOTS[i];

            inventory.setItem(slot, createOfferItem(player, offer, shopService));
            holder.setOfferId(slot, offer.getOfferId());
        }

        inventory.setItem(
                22,
                createInfoItem(
                        Material.GOLD_INGOT,
                        ChatColor.YELLOW + "Always Available / Starter Support",
                        List.of(
                                ChatColor.GRAY + "Common stat badges.",
                                ChatColor.GRAY + "Normal price: "
                                        + ChatColor.YELLOW + "100"
                                        + ChatColor.GRAY + " gold.",
                                ChatColor.AQUA + "Starter support gacha: "
                                        + ChatColor.WHITE + shopService.getRemainingStarterShopDiscounts(player)
                                        + ChatColor.AQUA + "/3 left at "
                                        + ChatColor.YELLOW + "10"
                                        + ChatColor.AQUA + " gold."
                        )
                )
        );

        List<ShopOffer> staticOffers = shopService.getStaticOffers();

        for (int i = 0; i < STATIC_SLOTS.length && i < staticOffers.size(); i++) {
            ShopOffer offer = staticOffers.get(i);
            int slot = STATIC_SLOTS[i];

            inventory.setItem(slot, createOfferItem(player, offer, shopService));
            holder.setOfferId(slot, offer.getOfferId());
        }

        inventory.setItem(
                49,
                createInfoItem(
                        Material.BARRIER,
                        ChatColor.RED + "Close",
                        List.of(ChatColor.GRAY + "Click to close.")
                )
        );

        return inventory;
    }

    private ItemStack createOfferItem(
            Player player,
            ShopOffer offer,
            ShopService shopService
    ) {
        ItemStack item = new ItemStack(getDisplayMaterial(offer));
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.setDisplayName(getOfferName(offer));

        List<String> lore = new ArrayList<>();
        double price = shopService.getPriceFor(player, offer);

        lore.add(ChatColor.GRAY + "Rarity: " + getRarityColor(offer) + offer.getRarity().getDisplayName());
        lore.add(ChatColor.GRAY + "Price: "
                + ChatColor.YELLOW + GoldFormat.format(price)
                + " gold");

        if (offer.getOfferType() == ShopOfferType.STATIC && price < offer.getPrice()) {
            lore.add(ChatColor.AQUA + "Starter gacha discount active.");
            lore.add(ChatColor.GRAY + "Remaining: "
                    + ChatColor.WHITE + shopService.getRemainingStarterShopDiscounts(player)
                    + ChatColor.GRAY + "/3");
        }

        if (offer.getOfferType() == ShopOfferType.LIMITED) {
            lore.add(ChatColor.GRAY + "Stock: " + ChatColor.WHITE + offer.getStock());
            lore.add(ChatColor.GRAY + "Refresh: " + ChatColor.WHITE + formatRemaining(shopService.getRemainingRefreshMillis()));
            lore.add(ChatColor.DARK_GRAY + "Stats are rolled on purchase.");
        } else {
            if (offer.getBadgeKind() == ShopBadgeKind.TARGET) {
                lore.add(ChatColor.GRAY + "Target: " + ChatColor.WHITE + "random team / other / me");
                lore.add(ChatColor.GRAY + "Lets territory badges affect only");
                lore.add(ChatColor.GRAY + "the rolled target group.");
                lore.add(ChatColor.DARK_GRAY + "Use it to narrow who gets buffs.");
                lore.add(ChatColor.DARK_GRAY + "Target is rolled on purchase.");
            } else {
                lore.add(ChatColor.GRAY + "Value: " + ChatColor.WHITE + "about 7% +/- 5%");
                lore.add(ChatColor.DARK_GRAY + "Common stat badge.");
            }
        }

        lore.add("");
        lore.add(ChatColor.GREEN + "Click to buy");

        meta.setLore(lore);
        item.setItemMeta(meta);

        return item;
    }

    private Material getDisplayMaterial(ShopOffer offer) {
        if (offer.getOfferType() == ShopOfferType.LIMITED) {
            if (offer.getBadgeKind() == ShopBadgeKind.CROP) {
                return getCropDisplayMaterial(offer.getCropType());
            }

            return Material.ENCHANTED_BOOK;
        }

        BadgeEffectType type = offer.getStatEffectType();

        if (offer.getBadgeKind() == ShopBadgeKind.TARGET) {
            return Material.ENDER_EYE;
        }

        switch (type) {
            case ATTACK_PERCENT:
                return Material.IRON_SWORD;
            case MAX_HEALTH_PERCENT:
                return Material.GOLDEN_APPLE;
            case SPEED_PERCENT:
                return Material.SUGAR;
            case EXPERIENCE_PERCENT:
            default:
                return Material.EXPERIENCE_BOTTLE;
        }
    }

    private Material getCropDisplayMaterial(Material cropType) {
        switch (cropType) {
            case CARROTS:
                return Material.CARROT;
            case POTATOES:
                return Material.POTATO;
            case BEETROOTS:
                return Material.BEETROOT;
            case COCOA:
                return Material.COCOA_BEANS;
            case WHEAT:
                return Material.WHEAT;
            case NETHER_WART:
            default:
                return Material.NETHER_WART;
        }
    }

    private String getOfferName(ShopOffer offer) {
        if (offer.getOfferType() == ShopOfferType.LIMITED) {
            return getRarityColor(offer)
                    + offer.getRarity().getDisplayName()
                    + " "
                    + offer.getDisplayName()
                    + " Badge";
        }

        if (offer.getBadgeKind() == ShopBadgeKind.TARGET) {
            return ChatColor.LIGHT_PURPLE + "Common Target Badge";
        }

        return ChatColor.WHITE + "Common " + offer.getDisplayName() + " Badge";
    }

    private ChatColor getRarityColor(ShopOffer offer) {
        switch (offer.getRarity()) {
            case UNCOMMON:
                return ChatColor.GREEN;
            case RARE:
                return ChatColor.AQUA;
            case EPIC:
                return ChatColor.LIGHT_PURPLE;
            case LEGENDARY:
                return ChatColor.GOLD;
            case UNIQUE:
                return ChatColor.DARK_PURPLE;
            case COMMON:
            default:
                return ChatColor.WHITE;
        }
    }

    private void fillBackground(Inventory inventory) {
        ItemStack limitedPane = createInfoItem(
                Material.PURPLE_STAINED_GLASS_PANE,
                " ",
                List.of()
        );
        ItemStack dividerPane = createInfoItem(
                Material.YELLOW_STAINED_GLASS_PANE,
                " ",
                List.of()
        );
        ItemStack staticPane = createInfoItem(
                Material.GREEN_STAINED_GLASS_PANE,
                " ",
                List.of()
        );

        for (int i = 0; i < inventory.getSize(); i++) {
            if (i < 18) {
                inventory.setItem(i, limitedPane);
                continue;
            }

            if (i < 27) {
                inventory.setItem(i, dividerPane);
                continue;
            }

            inventory.setItem(i, staticPane);
        }
    }

    private ItemStack createInfoItem(
            Material material,
            String name,
            List<String> lore
    ) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        return item;
    }

    private String formatRemaining(long millis) {
        long totalSeconds = millis / 1000L;
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;

        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }

        return minutes + "m";
    }

    public static class ShopMenuHolder implements InventoryHolder {

        private final Map<Integer, UUID> slotOfferIds = new HashMap<>();

        public void setOfferId(int slot, UUID offerId) {
            slotOfferIds.put(slot, offerId);
        }

        public UUID getOfferId(int slot) {
            return slotOfferIds.get(slot);
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
