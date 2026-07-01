package com.nyarpee.ranking;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.sql.SQLException;
import java.util.List;

public class RankingCommand implements CommandExecutor {

    private static final int DEFAULT_LIMIT = 10;

    private final RankingService rankingService;

    public RankingCommand(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length >= 1 && args[0].equalsIgnoreCase("team")) {
            sender.sendMessage(ChatColor.YELLOW + "Team ranking is not available yet.");
            sender.sendMessage(ChatColor.GRAY + "Team ranking data is being collected in the background.");
            return true;
        }

        if (args.length != 3 || !args[0].equalsIgnoreCase("player")) {
            sendUsage(sender);
            return true;
        }

        RankingPeriod period = RankingPeriod.fromCommand(args[1]);
        RankingType type = RankingType.fromCommand(args[2]);

        if (period == null || type == null) {
            sendUsage(sender);
            return true;
        }

        try {
            List<RankingEntry> entries = rankingService.getPlayerRanking(
                    period,
                    type,
                    DEFAULT_LIMIT
            );

            sendPlayerRanking(sender, period, type, entries);
        } catch (SQLException e) {
            sender.sendMessage(ChatColor.RED + "Failed to load ranking.");
        }

        return true;
    }

    private void sendPlayerRanking(
            CommandSender sender,
            RankingPeriod period,
            RankingType type,
            List<RankingEntry> entries
    ) {
        sender.sendMessage(ChatColor.GOLD + "===== Player Ranking =====");
        sender.sendMessage(ChatColor.YELLOW + "Period: "
                + ChatColor.WHITE + period.getCommandName()
                + ChatColor.GRAY + " | "
                + ChatColor.YELLOW + "Type: "
                + ChatColor.WHITE + type.getDisplayName());

        if (entries.isEmpty()) {
            sender.sendMessage(ChatColor.GRAY + "No ranking data yet.");
            return;
        }

        int rank = 1;

        for (RankingEntry entry : entries) {
            sender.sendMessage(ChatColor.AQUA + "#" + rank
                    + ChatColor.WHITE + " " + entry.getName()
                    + ChatColor.GRAY + " - "
                    + ChatColor.YELLOW + entry.getScore());
            rank++;
        }
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(ChatColor.YELLOW + "Usage: /ranking player <day|week|month|all> <territory|power|kill|death>");
        sender.sendMessage(ChatColor.YELLOW + "Example: /ranking player month territory");
        sender.sendMessage(ChatColor.GRAY + "/ranking team will be added later. Data is already being collected.");
    }
}
