package com.nyarpee.command;

import com.nyarpee.economy.GoldTransactionResult;
import com.nyarpee.economy.GoldTransactionService;
import com.nyarpee.flag.FlagItemFactory;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FlagCommand implements CommandExecutor {

    private static final int CONTEST_FLAG_PRICE = 50;

    private final TeamManager teamManager;
    private final GoldTransactionService goldTransactionService;
    private final FlagItemFactory flagItemFactory;

    public FlagCommand(
            TeamManager teamManager,
            GoldTransactionService goldTransactionService,
            FlagItemFactory flagItemFactory
    ) {
        this.teamManager = teamManager;
        this.goldTransactionService = goldTransactionService;
        this.flagItemFactory = flagItemFactory;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("buy")) {
            int value = parseAmount(player, args[1]);
            if (value <= 0) return true;

            GoldTransactionResult result = goldTransactionService.spend(
                    player.getUniqueId(),
                    value
            );

            if (!result.isSuccess()) {
                player.sendMessage(result.getMessage());
                return true;
            }

            Team team = teamManager.getTeamByPlayer(player.getUniqueId());
            ItemStack flag = flagItemFactory.createFlag(team, player, value);
            player.getInventory().addItem(flag);

            player.sendMessage("Purchased territory flag.");
            player.sendMessage("Value: " + value);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("buycontest")) {
            GoldTransactionResult result = goldTransactionService.spend(
                    player.getUniqueId(),
                    CONTEST_FLAG_PRICE
            );

            if (!result.isSuccess()) {
                player.sendMessage(ChatColor.RED + "Not enough gold. Contest Flag costs "
                        + ChatColor.YELLOW + CONTEST_FLAG_PRICE
                        + ChatColor.RED + " gold.");
                return true;
            }

            ItemStack flag = flagItemFactory.createContestFlag(player);
            player.getInventory().addItem(flag);

            player.sendMessage(ChatColor.GREEN + "Purchased contest flag for "
                    + ChatColor.YELLOW + CONTEST_FLAG_PRICE
                    + ChatColor.GREEN + " gold.");
            return true;
        }

        player.sendMessage("Usage: /flag buy <value>");
        player.sendMessage("Usage: /flag buycontest");
        return true;
    }

    private int parseAmount(Player player, String raw) {
        try {
            int amount = Integer.parseInt(raw);

            if (amount <= 0) {
                player.sendMessage("Amount must be greater than 0.");
                return -1;
            }

            return amount;
        } catch (NumberFormatException e) {
            player.sendMessage("Invalid number.");
            return -1;
        }
    }
}
