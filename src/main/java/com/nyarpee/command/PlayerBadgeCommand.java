package com.nyarpee.command;

import com.nyarpee.ui.player.PlayerBadgeMenu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PlayerBadgeCommand implements CommandExecutor {

    private final PlayerBadgeMenu playerBadgeMenu;

    public PlayerBadgeCommand(PlayerBadgeMenu playerBadgeMenu) {
        this.playerBadgeMenu = playerBadgeMenu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        player.openInventory(
                playerBadgeMenu.createInventory(player)
        );

        return true;
    }
}