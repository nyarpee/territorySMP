package com.nyarpee.market.ui.listener;

import com.nyarpee.market.PendingMarketListingManager;
import com.nyarpee.market.MarketInputService;
import com.nyarpee.market.ui.MarketListingCreateMenu;
import com.nyarpee.market.ui.MyMarketMenu;

import org.bukkit.Material;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class MarketListingCreateMenuListener implements Listener {

    private static final int CANCEL_SLOT = 3;
    private static final int ITEM_SLOT = 4;
    private static final int CONFIRM_SLOT = 5;

    private final PendingMarketListingManager pendingMarketListingManager;
    private final MarketInputService marketInputService;
    private final MyMarketMenu myMarketMenu;
    private final Set<UUID> openingPriceInput = new HashSet<>();
    private final Set<UUID> openingMyMarket = new HashSet<>();

    public MarketListingCreateMenuListener(
            PendingMarketListingManager pendingMarketListingManager,
            MarketInputService marketInputService,
            MyMarketMenu myMarketMenu
    ) {
        this.pendingMarketListingManager = pendingMarketListingManager;
        this.marketInputService = marketInputService;
        this.myMarketMenu = myMarketMenu;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MarketListingCreateMenu.MarketListingCreateMenuHolder)) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int rawSlot = event.getRawSlot();

        if (rawSlot == CANCEL_SLOT) {
            event.setCancelled(true);
            pendingMarketListingManager.clear(player.getUniqueId());
            returnItem(player, event.getInventory());
            openingMyMarket.add(player.getUniqueId());
            player.openInventory(myMarketMenu.createInventory(player, 0));
            return;
            
        }

        if (rawSlot == CONFIRM_SLOT) {
            event.setCancelled(true);

            ItemStack item = event.getInventory().getItem(ITEM_SLOT);

            if (item == null || item.getType() == Material.AIR) {
                player.sendMessage("§cPut an item in the center slot first.");
                return;
            }

            pendingMarketListingManager.setPendingItem(
                    player.getUniqueId(),
                    item
            );

            event.getInventory().setItem(ITEM_SLOT, null);

            openingPriceInput.add(player.getUniqueId());
            player.closeInventory();
            marketInputService.requestPriceInput(player);

            return;
        }

        if (rawSlot >= 0 && rawSlot < event.getInventory().getSize()) {
            if (rawSlot != ITEM_SLOT) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof MarketListingCreateMenu.MarketListingCreateMenuHolder)) {
            return;
        }

        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        UUID playerId = player.getUniqueId();

        if (openingPriceInput.remove(playerId)) {
            return;
        }

        if (openingMyMarket.remove(playerId)) {
            return;
        }

        ItemStack item = event.getInventory().getItem(ITEM_SLOT);

        pendingMarketListingManager.clear(playerId);

        if (item == null || item.getType() == Material.AIR) {
            openMyMarketNextTick(player);
            return;
        }

        returnItem(player, event.getInventory());
        openMyMarketNextTick(player);
    }

    private void returnItem(Player player, Inventory inventory) {
        ItemStack item = inventory.getItem(ITEM_SLOT);

        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        player.getInventory().addItem(item).values()
                .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
        inventory.setItem(ITEM_SLOT, null);
    }

    private void openMyMarketNextTick(Player player) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("TerritoryPlugin");

        if (plugin == null || !plugin.isEnabled()) {
            return;
        }

        Bukkit.getScheduler().runTask(
                plugin,
                () -> {
                    if (player.isOnline()) {
                        player.openInventory(myMarketMenu.createInventory(player, 0));
                    }
                }
        );
    }
}
