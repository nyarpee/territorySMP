package com.nyarpee.notification;

import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class TeamNotificationService {

    private final TeamManager teamManager;

    public TeamNotificationService(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    public void notifyTeam(UUID teamId, String message) {
        Team team = teamManager.getTeamById(teamId);

        if (team == null) {
            return;
        }

        for (UUID memberId : team.getMembers()) {
            Player player = Bukkit.getPlayer(memberId);

            if (player != null && player.isOnline()) {
                player.sendMessage("§6[Team Notice] §f" + message);
            }
        }
    }

    public void alertTeam(UUID teamId, String message) {
        Team team = teamManager.getTeamById(teamId);

        if (team == null) {
            return;
        }

        for (UUID memberId : team.getMembers()) {
            Player player = Bukkit.getPlayer(memberId);

            if (player != null && player.isOnline()) {
                player.sendMessage("§c[Team Alert] §f" + message);
                player.playSound(
                        player.getLocation(),
                        org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING,
                        1.0f,
                        1.0f
                );
            }
        }
    }
}