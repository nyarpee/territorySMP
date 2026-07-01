package com.nyarpee.command;

import com.nyarpee.chat.TeamChatService;
import com.nyarpee.economy.GoldTransactionResult;
import com.nyarpee.economy.GoldTransactionService;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TeamChatCommand implements CommandExecutor {

    private static final int GLOBAL_CHAT_COST = 1;

    private final TeamChatService teamChatService;
    private final GoldTransactionService goldTransactionService;

    public TeamChatCommand(
            TeamChatService teamChatService,
            GoldTransactionService goldTransactionService
    ) {
        this.teamChatService = teamChatService;
        this.goldTransactionService = goldTransactionService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 0) {
            sendUsage(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("global")) {
            if (args.length < 2) {
                player.sendMessage(ChatColor.YELLOW + "Usage: /teamchat global <message>");
                return true;
            }

            String message = joinArgs(args, 1);

            if (!teamChatService.isInTeam(player)) {
                player.sendMessage(ChatColor.RED + "You are not in a team.");
                return true;
            }

            GoldTransactionResult result = goldTransactionService.spend(
                    player.getUniqueId(),
                    GLOBAL_CHAT_COST
            );

            if (!result.isSuccess()) {
                player.sendMessage(ChatColor.RED + "Global team chat costs "
                        + ChatColor.YELLOW + GLOBAL_CHAT_COST + " gold"
                        + ChatColor.RED + ".");
                player.sendMessage(result.getMessage());
                return true;
            }

            teamChatService.sendGlobalTeamChat(player, message);
            player.sendMessage(ChatColor.GRAY + "Global team chat cost: "
                    + ChatColor.YELLOW + GLOBAL_CHAT_COST + " gold");
            return true;
        }

        String message = joinArgs(args, 0);
        teamChatService.sendLocalTeamChat(player, message);
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(ChatColor.YELLOW + "Usage: /teamchat <message>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /teamchat global <message>");
        player.sendMessage(ChatColor.GRAY + "Alias: /tc");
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
