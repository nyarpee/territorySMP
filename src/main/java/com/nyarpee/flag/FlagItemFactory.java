package com.nyarpee.flag;

import com.nyarpee.team.Team;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;

public class FlagItemFactory {

    private final NamespacedKey teamIdKey;
    private final NamespacedKey buyerIdKey;
    private final NamespacedKey buyerNameKey;
    private final NamespacedKey valueKey;
    private final NamespacedKey typeKey;

    public FlagItemFactory(JavaPlugin plugin) {
        this.teamIdKey = new NamespacedKey(plugin, "flag_team_id");
        this.buyerIdKey = new NamespacedKey(plugin, "flag_buyer_id");
        this.buyerNameKey = new NamespacedKey(plugin, "flag_buyer_name");
        this.valueKey = new NamespacedKey(plugin, "flag_value");
        this.typeKey = new NamespacedKey(plugin, "flag_type");
    }

    public ItemStack createFlag(Team team, Player buyer, int value) {
        ItemStack item = new ItemStack(Material.WHITE_BANNER, 1);
        BannerMeta meta = (BannerMeta) item.getItemMeta();

        if (meta == null) {
            return item;
        }

        String teamName = team == null ? "None" : team.getName();

        meta.setDisplayName("Territory Flag [" + value + "]");
        meta.setLore(List.of(
                "Team: " + teamName,
                "Buyer: " + buyer.getName(),
                "Value: " + value,
                "TerritoryPlugin Flag"
        ));

        PersistentDataContainer container = meta.getPersistentDataContainer();

        if (team != null) {
            container.set(teamIdKey, PersistentDataType.STRING, team.getTeamId().toString());
        }

        container.set(typeKey, PersistentDataType.STRING, "territory");
        container.set(buyerIdKey, PersistentDataType.STRING, buyer.getUniqueId().toString());
        container.set(buyerNameKey, PersistentDataType.STRING, buyer.getName());
        container.set(valueKey, PersistentDataType.INTEGER, value);

        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createContestFlag(Player buyer) {
        ItemStack item = new ItemStack(Material.RED_BANNER, 1);
        BannerMeta meta = (BannerMeta) item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.setDisplayName("Contest Flag");
        meta.setLore(List.of(
                "Buyer: " + buyer.getName(),
                "Declares a contest for an existing territory.",
                "TerritoryPlugin Contest Flag"
        ));

        PersistentDataContainer container = meta.getPersistentDataContainer();

        container.set(typeKey, PersistentDataType.STRING, "contest");
        container.set(buyerIdKey, PersistentDataType.STRING, buyer.getUniqueId().toString());
        container.set(buyerNameKey, PersistentDataType.STRING, buyer.getName());

        item.setItemMeta(meta);
        return item;
    }

    public boolean isTerritoryFlag(ItemStack item) {
        if (item == null || !item.getType().name().endsWith("_BANNER")) {
            return false;
        }

        if (!(item.getItemMeta() instanceof BannerMeta meta)) {
            return false;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();

        String type = container.get(typeKey, PersistentDataType.STRING);

        return (type == null || type.equals("territory"))
                && container.has(buyerIdKey, PersistentDataType.STRING)
                && container.has(valueKey, PersistentDataType.INTEGER);
    }

    public boolean isContestFlag(ItemStack item) {
        if (item == null || !item.getType().name().endsWith("_BANNER")) {
            return false;
        }

        if (!(item.getItemMeta() instanceof BannerMeta meta)) {
            return false;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(typeKey, PersistentDataType.STRING);

        return "contest".equals(type)
                && container.has(buyerIdKey, PersistentDataType.STRING);
    }

    public FlagItemData readFlagData(ItemStack item) {
        if (!isTerritoryFlag(item) && !isContestFlag(item)) {
            return null;
        }

        BannerMeta meta = (BannerMeta) item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();

        String teamIdRaw = container.get(teamIdKey, PersistentDataType.STRING);
        String buyerIdRaw = container.get(buyerIdKey, PersistentDataType.STRING);
        String buyerName = container.get(buyerNameKey, PersistentDataType.STRING);
        Integer value = container.get(valueKey, PersistentDataType.INTEGER);
        boolean contestFlag = isContestFlag(item);

        if (buyerIdRaw == null) {
            return null;
        }

        return new FlagItemData(
                teamIdRaw == null ? null : UUID.fromString(teamIdRaw),
                UUID.fromString(buyerIdRaw),
                buyerName == null ? "Unknown" : buyerName,
                value == null ? 0 : value,
                contestFlag
        );
    }
}
