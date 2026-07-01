package com.nyarpee.command;

import com.nyarpee.market.MarketService;
import com.nyarpee.market.MarketSortMode;
import com.nyarpee.market.ui.MarketMenu;
import com.nyarpee.market.ui.MyMarketMenu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MarketCommand implements CommandExecutor {

    private final MarketService marketService;
    private final MarketMenu marketMenu;
    private final MyMarketMenu myMarketMenu;

    public MarketCommand(
            MarketService marketService,
            MarketMenu marketMenu,
            MyMarketMenu myMarketMenu
    ) {
        this.marketService = marketService;
        this.marketMenu = marketMenu;
        this.myMarketMenu = myMarketMenu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 0) {
            player.openInventory(
                    marketMenu.createInventory(
                            marketService.getListings("", MarketSortMode.LATEST),
                            0,
                            "",
                            MarketSortMode.LATEST
                    )
            );
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("sell")) {
            double price;

            try {
                price = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cPrice must be a number.");
                return true;
            }

            marketService.sellHeldItem(player, price);
            return true;
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("search")) {
            String keyword = joinArgs(args, 1);

            player.openInventory(
                    marketMenu.createInventory(
                            marketService.getListings(keyword, MarketSortMode.LATEST),
                            0,
                            keyword,
                            MarketSortMode.LATEST
                    )
            );

            player.sendMessage("§aSearch results for: §f" + keyword);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("mine")) {
            player.openInventory(
                    myMarketMenu.createInventory(player, 0)
            );
            return true;
        }

        sendUsage(player);
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage("§eUsage: /market");
        player.sendMessage("§eUsage: /market sell <price>");
        player.sendMessage("§eUsage: /market search <keyword>");
        player.sendMessage("§eUsage: /market mine");
    }

    private String joinArgs(String[] args, int startIndex) {
        StringBuilder builder = new StringBuilder();

        for (int i = startIndex; i < args.length; i++) {
            if (i > startIndex) {
                builder.append(" ");
            }

            builder.append(args[i]);
        }

        return builder.toString();
    }
}
