package com.nyarpee.chat;

import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class TeamChatService {

    private static final double LOCAL_TEAM_CHAT_RADIUS = 50.0;

    private final TeamManager teamManager;

    public TeamChatService(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    public boolean isInTeam(Player player) {
        return teamManager.getTeamByPlayer(player.getUniqueId()) != null;
    }

    public boolean sendLocalTeamChat(Player sender, String message) {
        Team senderTeam = teamManager.getTeamByPlayer(sender.getUniqueId());

        if (senderTeam == null) {
            sender.sendMessage("§cYou are not in a team.");
            return false;
        }

        for (Player receiver : Bukkit.getOnlinePlayers()) {
            Team receiverTeam = teamManager.getTeamByPlayer(receiver.getUniqueId());

            if (receiverTeam == null) {
                continue;
            }

            if (!receiverTeam.getTeamId().equals(senderTeam.getTeamId())) {
                continue;
            }

            if (!sender.getWorld().equals(receiver.getWorld())) {
                continue;
            }

            if (sender.getLocation().distance(receiver.getLocation()) > LOCAL_TEAM_CHAT_RADIUS) {
                continue;
            }

            receiver.sendMessage("§b[Team Local] §f" + sender.getName() + "§7: §f" + message);
        }

        return true;
    }

    public boolean sendGlobalTeamChat(Player sender, String message) {
        Team senderTeam = teamManager.getTeamByPlayer(sender.getUniqueId());

        if (senderTeam == null) {
            sender.sendMessage("§cYou are not in a team.");
            return false;
        }

        for (Player receiver : Bukkit.getOnlinePlayers()) {
            Team receiverTeam = teamManager.getTeamByPlayer(receiver.getUniqueId());

            if (receiverTeam == null) {
                continue;
            }

            if (!receiverTeam.getTeamId().equals(senderTeam.getTeamId())) {
                continue;
            }

            receiver.sendMessage("§6[Team Global] §f" + sender.getName() + "§7: §f" + message);
        }

        return true;
    }
}
