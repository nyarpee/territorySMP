package com.nyarpee.shop;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.UUID;

public class ShopMenuListener implements Listener {

    private final ShopService shopService;
    private final ShopMenu shopMenu;

    public ShopMenuListener(
            ShopService shopService,
            ShopMenu shopMenu
    ) {
        this.shopService = shopService;
        this.shopMenu = shopMenu;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShopMenu.ShopMenuHolder holder)) {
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

        if (slot == 49) {
            player.closeInventory();
            return;
        }

        UUID offerId = holder.getOfferId(slot);

        if (offerId == null) {
            return;
        }

        shopService.buyOffer(player, offerId);

        player.openInventory(
                shopMenu.createInventory(player, shopService)
        );
    }
}
