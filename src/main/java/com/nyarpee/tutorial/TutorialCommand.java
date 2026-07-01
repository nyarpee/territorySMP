package com.nyarpee.tutorial;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TutorialCommand implements CommandExecutor {

    private final TutorialMessageService tutorialMessageService;

    public TutorialCommand(TutorialMessageService tutorialMessageService) {
        this.tutorialMessageService = tutorialMessageService;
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

        if (args.length > 0 && args[0].equalsIgnoreCase("off")) {
            tutorialMessageService.setHidden(player, true);

            if (tutorialMessageService.isJapanese(player)) {
                player.sendMessage(ChatColor.GRAY + "チュートリアル表示をオフにしました。戻すには "
                        + ChatColor.WHITE + "/tutorial on"
                        + ChatColor.GRAY + " を使ってください。");
            } else {
                player.sendMessage(ChatColor.GRAY + "Tutorial messages are now hidden. Use "
                        + ChatColor.WHITE + "/tutorial on"
                        + ChatColor.GRAY + " to enable them again.");
            }

            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("on")) {
            tutorialMessageService.setHidden(player, false);

            if (tutorialMessageService.isJapanese(player)) {
                player.sendMessage(ChatColor.GREEN + "チュートリアル表示をオンにしました。");
            } else {
                player.sendMessage(ChatColor.GREEN + "Tutorial messages are enabled.");
            }

            return true;
        }

        if (args.length > 0
                && (args[0].equalsIgnoreCase("territory")
                || args[0].equalsIgnoreCase("land"))) {
            tutorialMessageService.sendTerritoryGuide(player);
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("team")) {
            tutorialMessageService.sendTeamGuide(player);
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("badge")) {
            tutorialMessageService.sendFullBadgeGuide(player);
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("market")) {
            tutorialMessageService.sendMarketGuide(player);
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("shop")) {
            tutorialMessageService.sendShopGuide(player);
            return true;
        }

        tutorialMessageService.sendManualGuide(player);
        return true;
    }
}
