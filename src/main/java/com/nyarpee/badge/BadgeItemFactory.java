package com.nyarpee.badge;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BadgeItemFactory {

    private final NamespacedKey badgeIdKey;

    public BadgeItemFactory(JavaPlugin plugin) {
        this.badgeIdKey = new NamespacedKey(plugin, "badge_id");
    }

    public ItemStack createBadgeItem(Badge badge) {
        ItemStack item = new ItemStack(getMaterialForBadge(badge), 1);

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName("§d" + badge.getName());

        List<String> lore = new ArrayList<>();
        lore.add("§7Badge ID: §8" + badge.getBadgeId());
        lore.add("§7Remaining: §f" + formatRemainingTime(badge.getRemainingMillis()));
        lore.add("§8----------------");

        for (BadgeEffect effect : badge.getEffects()) {
            lore.add(formatEffect(effect));
        }

        meta.setLore(lore);

        meta.getPersistentDataContainer().set(
                badgeIdKey,
                PersistentDataType.STRING,
                badge.getBadgeId().toString()
        );

        item.setItemMeta(meta);
        return item;
    }

    public boolean isBadgeItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        return meta.getPersistentDataContainer().has(
                badgeIdKey,
                PersistentDataType.STRING
        );
    }

    public UUID readBadgeId(ItemStack item) {
        if (!isBadgeItem(item)) {
            return null;
        }

        String raw = item.getItemMeta()
                .getPersistentDataContainer()
                .get(badgeIdKey, PersistentDataType.STRING);

        if (raw == null) {
            return null;
        }

        return UUID.fromString(raw);
    }

    private Material getMaterialForBadge(Badge badge) {
        switch (badge.getCategory()) {
            case COMBAT:
                return Material.RED_STAINED_GLASS_PANE;
            case DEFENSE:
                return Material.BLUE_STAINED_GLASS_PANE;
            case MOB:
                return Material.YELLOW_STAINED_GLASS_PANE;
            case CROP:
                return Material.GREEN_STAINED_GLASS_PANE;
            case MINING:
                return Material.LIGHT_BLUE_STAINED_GLASS_PANE;
            case UTILITY:
                return Material.PURPLE_STAINED_GLASS_PANE;
            default:
                return Material.WHITE_STAINED_GLASS_PANE;
        }
    }

    private String formatEffect(BadgeEffect effect) {
        String valueText = "+" + formatPercent(effect.getValue());

        switch (effect.getType()) {
            case ATTACK_PERCENT:
                return "§c⚔ Attack " + valueText;

            case DEFENSE_PERCENT:
                return "§9🛡 Defense " + valueText;

            case MOB_DROP_PERCENT:
            case DROP_RATE_PERCENT:
                return "§6☠ " + getTargetPrefix(effect, "Mob") + " Drop " + valueText;

            case MOB_EXP_PERCENT:
            case EXPERIENCE_PERCENT:
                return "§a✦ " + getTargetPrefix(effect, "Mob") + " EXP " + valueText;

            case CROP_GROWTH_PERCENT:
                return "§2☘ Crop Growth " + valueText;

            case CROP_DROP_PERCENT:
                return "§e☀ Crop Drop " + valueText;

            case MINING_DROP_PERCENT:
                return "§7⛏ Mining Drop " + valueText;

            case SPEED_PERCENT:
                return "§b➤ Speed " + valueText;

            case MAX_HEALTH_PERCENT:
                return "§c❤ Max HP " + valueText;

            case MINING_SPEED_PERCENT:
                return "§e⛏ Mining Speed " + valueText;

            case TARGET_SCOPE:
                return "§dTarget: " + getTargetPrefix(effect, "all");

            default:
                return "§fUnknown Effect " + valueText;
        }
    }

    private String formatPercent(double value) {
        return (int) Math.round(value) + "%";
    }

    private String formatRemainingTime(long millis) {
        if (millis < 0) {
            return "Permanent";
        }

        long totalSeconds = millis / 1000;

        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        }

        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }

        return minutes + "m";
    }

    private String getTargetPrefix(BadgeEffect effect, String fallback) {
        if (effect.hasTargetName()) {
            return effect.getTargetName();
        }

        return fallback;
    }


    public ItemStack refreshBadgeItem(ItemStack item, BadgeManager badgeManager) {
        if (!isBadgeItem(item)) {
            return item;
        }

        UUID badgeId = readBadgeId(item);

        if (badgeId == null) {
            return item;
        }

        Badge badge = badgeManager.getBadge(badgeId);

        if (badge == null) {
            return item;
        }

        return createBadgeItem(badge);
    }


}
