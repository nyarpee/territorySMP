package com.nyarpee.badge;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class BadgeCommand implements CommandExecutor {

    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final BadgeGenerator badgeGenerator;

    public BadgeCommand(
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            BadgeGenerator badgeGenerator
    ) {
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.badgeGenerator = badgeGenerator;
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

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Use /badges to open your badge inventory.");
            return true;
        }

        if (args[0].equalsIgnoreCase("test")) {
            player.sendMessage(ChatColor.RED + "The badge test command is disabled.");
            return true;
        }

        return true;
    }

    private void generateTestBadge(Player player) {
        Badge badge = badgeGenerator.generateMobBadge(EntityType.ZOMBIE);

        badgeManager.register(badge);

        ItemStack item = badgeItemFactory.createBadgeItem(badge);

        player.getInventory().addItem(item);

        player.sendMessage(ChatColor.GREEN + "Generated badge: "
                + ChatColor.WHITE + badge.getName());
    }
}
