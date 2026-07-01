package com.nyarpee.market.ui.listener;

import com.nyarpee.market.MarketInputService;
import com.nyarpee.market.MarketService;
import com.nyarpee.market.MarketSortMode;
import com.nyarpee.market.ui.MarketMenu;
import com.nyarpee.market.ui.MyMarketMenu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.UUID;

public class MarketMenuListener implements Listener {

    private final MarketService marketService;
    private final MarketMenu marketMenu;
    private final MyMarketMenu myMarketMenu;
    private final MarketInputService marketInputService;

    public MarketMenuListener(
            MarketService marketService,
            MarketMenu marketMenu,
            MyMarketMenu myMarketMenu,
            MarketInputService marketInputService
    ) {
        this.marketService = marketService;
        this.marketMenu = marketMenu;
        this.myMarketMenu = myMarketMenu;
        this.marketInputService = marketInputService;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MarketMenu.MarketMenuHolder holder)) {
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

        int currentPage = holder.getPage();
        String searchQuery = holder.getSearchQuery();
        MarketSortMode sortMode = holder.getSortMode();

        if (slot >= 0 && slot < 45) {
            UUID listingId = holder.getListingId(slot);

            if (listingId == null) {
                return;
            }

            boolean success = marketService.buyListing(player, listingId);

            if (success) {
                openMarket(player, currentPage, searchQuery, sortMode);
            }

            return;
        }

        if (slot == 45) {
            openMarket(player, Math.max(0, currentPage - 1), searchQuery, sortMode);
            return;
        }

        if (slot == 53) {
            openMarket(player, currentPage + 1, searchQuery, sortMode);
            return;
        }

        if (slot == 47) {
            player.closeInventory();
            marketInputService.requestSearchInput(player, sortMode);
            return;
        }

        if (slot == 48) {
            openMarket(player, 0, searchQuery, sortMode.next());
            return;
        }

        if (slot == 49) {
            player.openInventory(
                    myMarketMenu.createInventory(player, 0)
            );
            return;
        }

        if (slot == 51) {
            player.closeInventory();
        }
    }

    private void openMarket(
            Player player,
            int page,
            String searchQuery,
            MarketSortMode sortMode
    ) {
        player.openInventory(
                marketMenu.createInventory(
                        marketService.getListings(searchQuery, sortMode),
                        page,
                        searchQuery,
                        sortMode
                )
        );
    }
}
