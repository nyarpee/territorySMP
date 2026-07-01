package com.nyarpee.command;

import com.nyarpee.economy.GoldFormat;
import com.nyarpee.economy.GoldTransactionResult;
import com.nyarpee.economy.GoldTransactionService;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GoldCommand implements CommandExecutor {

    private final GoldTransactionService goldTransactionService;

    public GoldCommand(GoldTransactionService goldTransactionService) {
        this.goldTransactionService = goldTransactionService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("balance")) {
            double balance = goldTransactionService.getBalance(player.getUniqueId());
            player.sendMessage(ChatColor.YELLOW + "Gold Balance: "
                    + ChatColor.WHITE + GoldFormat.format(balance));
            return true;
        }

        if (args.length == 1
                && (args[0].equalsIgnoreCase("deposit")
                || args[0].equalsIgnoreCase("claim"))) {
            GoldTransactionResult result = goldTransactionService.depositHeldRawGold(player);
            player.sendMessage(result.getMessage());
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("withdraw")) {
            int amount = parseIntegerAmount(player, args[1]);
            if (amount <= 0) return true;

            GoldTransactionResult result = goldTransactionService.withdraw(player, amount);
            player.sendMessage(result.getMessage());
            return true;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("transfer")) {
            Player target = Bukkit.getPlayer(args[1]);

            if (target == null || !target.isOnline()) {
                player.sendMessage(ChatColor.RED + "Player not found.");
                return true;
            }

            double amount = parseDecimalAmount(player, args[2]);
            if (amount <= 0) return true;

            GoldTransactionResult result = goldTransactionService.transfer(
                    player.getUniqueId(),
                    target.getUniqueId(),
                    amount
            );

            player.sendMessage(result.getMessage());

            if (result.isSuccess()) {
                target.sendMessage(ChatColor.GREEN + "You received "
                        + ChatColor.WHITE + GoldFormat.format(amount)
                        + ChatColor.GREEN + " gold from "
                        + ChatColor.WHITE + player.getName());
            }

            return true;
        }

        player.sendMessage(ChatColor.YELLOW + "Usage: /gold balance");
        player.sendMessage(ChatColor.YELLOW + "Usage: /gold claim");
        player.sendMessage(ChatColor.YELLOW + "Usage: /gold deposit");
        player.sendMessage(ChatColor.YELLOW + "Usage: /gold withdraw <amount>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /gold transfer <player> <amount>");
        return true;
    }

    private int parseIntegerAmount(Player player, String raw) {
        try {
            int amount = Integer.parseInt(raw);

            if (!Double.isFinite(amount) || amount <= 0) {
                player.sendMessage(ChatColor.RED + "Amount must be greater than 0.");
                return -1;
            }

            return amount;
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Invalid number.");
            return -1;
        }
    }

    private double parseDecimalAmount(Player player, String raw) {
        try {
            double amount = Double.parseDouble(raw);

            if (amount <= 0) {
                player.sendMessage(ChatColor.RED + "Amount must be greater than 0.");
                return -1.0;
            }

            return amount;
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Invalid number.");
            return -1.0;
        }
    }
}
