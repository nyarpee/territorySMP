package com.nyarpee.command;

import com.nyarpee.player.RandomSpawnService;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RandomSpawnCommand implements CommandExecutor {

    private final RandomSpawnService randomSpawnService;

    public RandomSpawnCommand(RandomSpawnService randomSpawnService) {
        this.randomSpawnService = randomSpawnService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Location location = randomSpawnService.findRandomSafeLocation(player.getWorld());

        if (location == null) {
            player.sendMessage(ChatColor.RED + "Could not find a safe random spawn.");
            return true;
        }

        player.teleport(location);
        player.sendMessage(ChatColor.GREEN + "Teleported to a random safe location.");
        player.sendMessage(ChatColor.GRAY + "Range: 5000 x 5000 around world spawn.");
        return true;
    }
}
