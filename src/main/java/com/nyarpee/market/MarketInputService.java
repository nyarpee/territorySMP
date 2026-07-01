package com.nyarpee.market;

import com.nyarpee.input.VirtualSignInputResult;
import com.nyarpee.input.VirtualSignInputService;
import com.nyarpee.market.ui.MarketListingCreateMenu;
import com.nyarpee.market.ui.MarketMenu;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class MarketInputService implements Listener {

    private final JavaPlugin plugin;
    private final VirtualSignInputService virtualSignInputService;
    private final PendingMarketListingManager pendingManager;
    private final MarketService marketService;
    private final MarketListingCreateMenu marketListingCreateMenu;
    private final MarketMenu marketMenu;

    public MarketInputService(
            JavaPlugin plugin,
            VirtualSignInputService virtualSignInputService,
            PendingMarketListingManager pendingManager,
            MarketService marketService,
            MarketListingCreateMenu marketListingCreateMenu,
            MarketMenu marketMenu
    ) {
        this.plugin = plugin;
        this.virtualSignInputService = virtualSignInputService;
        this.pendingManager = pendingManager;
        this.marketService = marketService;
        this.marketListingCreateMenu = marketListingCreateMenu;
        this.marketMenu = marketMenu;
    }

    public void requestPriceInput(Player player) {
        ItemStack item = pendingManager.getPendingItem(player.getUniqueId());

        if (item == null || item.getType() == Material.AIR) {
            player.sendMessage("§cNo pending market item found.");
            return;
        }

        boolean opened = virtualSignInputService.open(
                player,
                new String[]{"", "type price", "ex: 0.01, 100", "1k, 1.5k, 1m"},
                result -> handlePriceInput(player, result)
        );

        if (!opened) {
            player.sendMessage("§cCould not open price input.");
            returnPendingItem(player, "§eYour market item was returned.");
        }
    }

    public void requestSearchInput(Player player, MarketSortMode sortMode) {
        MarketSortMode effectiveSortMode = sortMode == null ? MarketSortMode.LATEST : sortMode;

        boolean opened = virtualSignInputService.open(
                player,
                new String[]{"", "Search keyword", "blank = all", ""},
                result -> handleSearchInput(player, result, effectiveSortMode)
        );

        if (!opened) {
            player.sendMessage("§cCould not open search input.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        returnPendingItem(event.getPlayer(), null);
    }

    private void handlePriceInput(Player player, VirtualSignInputResult result) {
        if (result.isTimedOut()) {
            returnPendingItem(player, "§eYour market item was returned.");
            return;
        }

        String input = getCleanInput(result);

        try {
            double price = PriceParser.parse(input);
            ItemStack item = pendingManager.getPendingItem(player.getUniqueId());

            if (item == null || item.getType() == Material.AIR) {
                player.sendMessage("§cNo pending item found.");
                return;
            }

            boolean success = marketService.listItem(player, item, price);

            if (success) {
                pendingManager.clear(player.getUniqueId());
                return;
            }

            returnPendingItem(player, "§eYour market item was returned.");
        } catch (IllegalArgumentException e) {
            player.sendMessage("§c" + e.getMessage());
            player.sendMessage("§7Examples: §f0.01, 100, 1k, 1.5k, 1m, 1b");
            reopenCreateMenu(player);
        }
    }

    private void handleSearchInput(
            Player player,
            VirtualSignInputResult result,
            MarketSortMode sortMode
    ) {
        if (result.isTimedOut()) {
            return;
        }

        String query = getCleanInput(result);

        Bukkit.getScheduler().runTaskLater(plugin, () -> player.openInventory(
                marketMenu.createInventory(
                        marketService.getListings(query, sortMode),
                        0,
                        query,
                        sortMode
                )
        ), 1L);
    }

    private String getCleanInput(VirtualSignInputResult result) {
        for (String line : result.getLines()) {
            if (line == null) {
                continue;
            }

            String text = line.trim();

            if (text.isEmpty()) {
                continue;
            }

            text = removeIgnoreCase(text, "type price");
            text = removeIgnoreCase(text, "ex: 0.01, 100");
            text = removeIgnoreCase(text, "1k, 1.5k, 1m");
            text = removeIgnoreCase(text, "Search keyword");
            text = removeIgnoreCase(text, "blank = all");
            text = text.trim();

            if (!text.isEmpty()) {
                return text;
            }
        }

        return "";
    }

    private void reopenCreateMenu(Player player) {
        ItemStack item = pendingManager.takePendingItem(player.getUniqueId());

        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> player.openInventory(
                marketListingCreateMenu.createInventory(item)
        ), 1L);
    }

    private void returnPendingItem(Player player, String message) {
        ItemStack item = pendingManager.takePendingItem(player.getUniqueId());

        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);

        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }

        if (message != null) {
            player.sendMessage(message);
        }
    }

    private String removeIgnoreCase(String text, String target) {
        return text.replaceAll("(?i)" + java.util.regex.Pattern.quote(target), "");
    }
}
