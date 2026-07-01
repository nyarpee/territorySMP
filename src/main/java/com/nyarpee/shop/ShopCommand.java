package com.nyarpee.shop;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShopCommand implements CommandExecutor {

    private final ShopService shopService;
    private final ShopMenu shopMenu;

    public ShopCommand(
            ShopService shopService,
            ShopMenu shopMenu
    ) {
        this.shopService = shopService;
        this.shopMenu = shopMenu;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            return true;
        }

        player.openInventory(
                shopMenu.createInventory(player, shopService)
        );

        return true;
    }
}
