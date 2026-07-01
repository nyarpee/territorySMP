package com.nyarpee.market.ui.listener;

import com.nyarpee.market.MarketService;
import com.nyarpee.market.MarketSortMode;
import com.nyarpee.market.ui.MarketListingCreateMenu;
import com.nyarpee.market.ui.MarketMenu;
import com.nyarpee.market.ui.MyMarketMenu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class MyMarketMenuListener implements Listener {

    private final MyMarketMenu myMarketMenu;
    private final MarketMenu marketMenu;
    private final MarketListingCreateMenu marketListingCreateMenu;
    private final MarketService marketService;
    private final Set<UUID> suppressReturnToMarket = new HashSet<>();

    public MyMarketMenuListener(
            MarketService marketService,
            MyMarketMenu myMarketMenu,
            MarketMenu marketMenu,
            MarketListingCreateMenu marketListingCreateMenu
    ) {
        this.marketService = marketService;
        this.myMarketMenu = myMarketMenu;
        this.marketMenu = marketMenu;
        this.marketListingCreateMenu = marketListingCreateMenu;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MyMarketMenu.MyMarketMenuHolder holder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot < 0 || slot >= event.getInventory().getSize()) {
            return;
        }

        if (slot >= 0 && slot < 18) {
            UUID listingId = holder.getListingId(slot);

            if (listingId != null) {
                marketService.cancelListing(player, listingId);
                suppressReturnToMarket.add(player.getUniqueId());
                player.openInventory(myMarketMenu.createInventory(player, 0));
                return;
            }

            suppressReturnToMarket.add(player.getUniqueId());
            player.openInventory(
                    marketListingCreateMenu.createInventory()
            );
            return;
        }

        if (slot == 49) {
            suppressReturnToMarket.add(player.getUniqueId());
            player.openInventory(
                    marketMenu.createInventory(
                            marketService.getListings("", MarketSortMode.LATEST),
                            0,
                            "",
                            MarketSortMode.LATEST
                    )
            );
            return;
        }

        if (slot == 51) {
            suppressReturnToMarket.add(player.getUniqueId());
            player.closeInventory();
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof MyMarketMenu.MyMarketMenuHolder)) {
            return;
        }

        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        UUID playerId = player.getUniqueId();

        if (suppressReturnToMarket.remove(playerId)) {
            return;
        }

        org.bukkit.plugin.Plugin plugin = org.bukkit.Bukkit.getPluginManager().getPlugin("TerritoryPlugin");

        if (plugin == null || !plugin.isEnabled()) {
            return;
        }

        org.bukkit.Bukkit.getScheduler().runTask(
                plugin,
                () -> {
                    if (!player.isOnline()) {
                        return;
                    }

                    player.openInventory(
                            marketMenu.createInventory(
                                    marketService.getListings("", MarketSortMode.LATEST),
                                    0,
                                    "",
                                    MarketSortMode.LATEST
                            )
                    );
                }
        );
    }
}
