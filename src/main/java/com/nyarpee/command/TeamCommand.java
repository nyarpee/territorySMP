package com.nyarpee.command;

import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.team.TeamRole;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class TeamCommand implements CommandExecutor {

    private final TeamManager teamManager;
    private final TerritoryManager territoryManager;

    public TeamCommand(
            TeamManager teamManager,
            TerritoryManager territoryManager
    ) {
        this.teamManager = teamManager;
        this.territoryManager = territoryManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("create")) {
            return handleCreate(player, args[1]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("invite")) {
            return handleInvite(player, args[1]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("acceptinvite")) {
            return handleAcceptInvite(player, args[1]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("join")) {
            return handleJoin(player, args[1]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("acceptjoin")) {
            return handleAcceptJoin(player, args[1]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("kick")) {
            return handleKick(player, args[1]);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("role")) {
            return handleRole(player, args[1], args[2]);
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("info")) {
            return handleInfo(player);
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("leave")) {
            return handleLeave(player);
        }

        sendUsage(player);
        return true;
    }

    private boolean handleCreate(Player player, String teamName) {
        if (teamManager.getTeamByPlayer(player.getUniqueId()) != null) {
            player.sendMessage("You already belong to a team.");
            return true;
        }

        if (teamManager.getTeamByName(teamName) != null) {
            player.sendMessage("That team name is already taken.");
            return true;
        }

        Team team = teamManager.createTeam(player.getUniqueId(), teamName);

        if (team == null) {
            player.sendMessage("Failed to create team.");
            return true;
        }

        territoryManager.syncLandOwnerTeam(
                player.getUniqueId(),
                team.getTeamId()
        );

        player.sendMessage("Team created: " + team.getName());
        return true;
    }

    private boolean handleInvite(Player player, String targetName) {
        Player target = Bukkit.getPlayer(targetName);

        if (target == null || !target.isOnline()) {
            player.sendMessage("Player not found.");
            return true;
        }

        boolean success = teamManager.invitePlayer(
                player.getUniqueId(),
                target.getUniqueId()
        );

        if (!success) {
            player.sendMessage("Invite failed.");
            return true;
        }

        Team inviterTeam = teamManager.getTeamByPlayer(player.getUniqueId());

        player.sendMessage("Invited " + target.getName());

        if (inviterTeam != null) {
            target.sendMessage("You were invited to team " + inviterTeam.getName());
            target.sendMessage("Use: /team acceptinvite " + inviterTeam.getName());
        }

        return true;
    }

    private boolean handleAcceptInvite(Player player, String teamName) {
        boolean success = teamManager.acceptInvite(player.getUniqueId(), teamName);

        if (!success) {
            player.sendMessage("No valid invite found for that team.");
            return true;
        }

        Team team = teamManager.getTeamByPlayer(player.getUniqueId());

        if (team != null) {
            territoryManager.syncLandOwnerTeam(
                    player.getUniqueId(),
                    team.getTeamId()
            );

            player.sendMessage("Joined team: " + team.getName());
        }

        return true;
    }

    private boolean handleJoin(Player player, String teamName) {
        boolean success = teamManager.requestJoin(
                player.getUniqueId(),
                teamName
        );

        if (!success) {
            player.sendMessage("Join request failed.");
            return true;
        }

        player.sendMessage("Join request sent to " + teamName);

        Team targetTeam = teamManager.getTeamByName(teamName);

        if (targetTeam != null) {
            Player owner = Bukkit.getPlayer(targetTeam.getOwner());

            if (owner != null && owner.isOnline()) {
                owner.sendMessage(player.getName() + " wants to join your team " + targetTeam.getName());
                owner.sendMessage("Use: /team acceptjoin " + player.getName());
            }
        }

        return true;
    }

    private boolean handleAcceptJoin(Player player, String targetName) {
        boolean success = teamManager.acceptJoinRequest(
                player.getUniqueId(),
                targetName
        );

        if (!success) {
            player.sendMessage("Accept failed.");
            return true;
        }

        player.sendMessage("Player accepted.");

        Team team = teamManager.getTeamByPlayer(player.getUniqueId());
        UUID targetId = findMemberIdByName(team, targetName);

        if (team != null) {
            territoryManager.syncLandOwnerTeam(
                    targetId,
                    team.getTeamId()
            );
        }

        Player target = Bukkit.getPlayer(targetName);

        if (target != null && target.isOnline()) {
            if (team != null) {
                target.sendMessage("Your join request was accepted.");
                target.sendMessage("You joined team: " + team.getName());
            }
        }

        return true;
    }

    private boolean handleKick(Player player, String targetName) {
        Team team = teamManager.getTeamByPlayer(player.getUniqueId());
        UUID targetId = findMemberIdByName(team, targetName);

        boolean success = teamManager.kickPlayer(
                player.getUniqueId(),
                targetName
        );

        if (!success) {
            player.sendMessage("Kick failed.");
            return true;
        }

        territoryManager.syncLandOwnerTeam(targetId, null);
        player.sendMessage("Player kicked.");

        Player target = Bukkit.getPlayer(targetName);

        if (target != null && target.isOnline()) {
            target.sendMessage("You were kicked from the team.");
        }

        return true;
    }

    private boolean handleRole(Player player, String targetName, String roleName) {
        TeamRole role;

        try {
            role = TeamRole.valueOf(roleName.toUpperCase());
        } catch (IllegalArgumentException e) {
            player.sendMessage("Invalid role. Use: OWNER, LEADER, SUB_LEADER, MEMBER");
            return true;
        }

        boolean success = teamManager.setRole(
                player.getUniqueId(),
                targetName,
                role
        );

        if (!success) {
            player.sendMessage("Failed to set role.");
            return true;
        }

        player.sendMessage("Role updated.");
        return true;
    }

    private boolean handleInfo(Player player) {
        if (teamManager.getTeams().isEmpty()) {
            player.sendMessage("No teams exist yet.");
            return true;
        }

        player.sendMessage("===== Team Info =====");

        for (Team team : teamManager.getTeams().values()) {
            String ownerName = Bukkit.getOfflinePlayer(team.getOwner()).getName();

            player.sendMessage("Team: " + team.getName());
            player.sendMessage("ID: " + team.getTeamId());
            player.sendMessage("Owner: " + ownerName);
            player.sendMessage("Members: " + team.getMembers().size());
            player.sendMessage("-------------------");
        }

        return true;
    }

    private boolean handleLeave(Player player) {
        Team team = teamManager.getTeamByPlayer(player.getUniqueId());

        if (team == null) {
            player.sendMessage("You are not in a team.");
            return true;
        }

        if (territoryManager.isTeamInConflict(team.getTeamId())) {
            player.sendMessage("You cannot leave your team during an active conflict.");
            return true;
        }

        boolean success = teamManager.leaveTeam(player.getUniqueId());

        if (!success) {
            player.sendMessage("Failed to leave team.");
            return true;
        }

        territoryManager.syncLandOwnerTeam(player.getUniqueId(), null);
        player.sendMessage("You left your team.");
        return true;
    }

    private UUID findMemberIdByName(Team team, String playerName) {
        if (team == null) {
            return null;
        }

        for (UUID memberId : team.getMembers()) {
            String name = Bukkit.getOfflinePlayer(memberId).getName();

            if (name != null && name.equalsIgnoreCase(playerName)) {
                return memberId;
            }
        }

        return null;
    }

    private void sendUsage(Player player) {
        player.sendMessage("Usage: /team create <name>");
        player.sendMessage("Usage: /team invite <player>");
        player.sendMessage("Usage: /team acceptinvite <team>");
        player.sendMessage("Usage: /team join <team>");
        player.sendMessage("Usage: /team acceptjoin <player>");
        player.sendMessage("Usage: /team kick <player>");
        player.sendMessage("Usage: /team role <player> <OWNER|LEADER|SUB_LEADER|MEMBER>");
        player.sendMessage("Usage: /team info");
        player.sendMessage("Usage: /team leave");
    }
}
