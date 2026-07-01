package com.nyarpee.team;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import java.util.HashSet;
import java.util.Set;
import org.bukkit.Bukkit;

public class TeamManager {

    private final Map<UUID, Team> teams = new HashMap<>();
    private final Map<UUID, UUID> playerTeams = new HashMap<>();
    private final Map<UUID, Set<UUID>> invitations = new HashMap<>();
    private final Map<UUID, Set<UUID>> joinRequests = new HashMap<>();

    public boolean hasTeam(UUID playerId) {
        return playerTeams.containsKey(playerId);
    }

    public Team getTeamByPlayer(UUID playerId) {
        UUID teamId = playerTeams.get(playerId);
        if (teamId == null) return null;
        return teams.get(teamId);
    }

    public Team getTeam(UUID teamId) {
        return teams.get(teamId);
    }

    public Map<UUID, Team> getTeams() {
        return teams;
    }

    public Map<UUID, UUID> getPlayerTeams() {
        return playerTeams;
    }

    public void loadTeam(Team team) {
        if (team == null) {
            return;
        }

        teams.put(team.getTeamId(), team);

        for (UUID memberId : team.getMembers()) {
            playerTeams.put(memberId, team.getTeamId());
        }
    }

    public void clearPersistentData() {
        teams.clear();
        playerTeams.clear();
        invitations.clear();
        joinRequests.clear();
    }

    public Team createTeam(UUID owner, String name) {
        if (hasTeam(owner)) {
            return null;
        }

        if (getTeamByPlayer(owner) != null) {
            return null;
        }

        if (getTeamByName(name) != null) {
            return null;
        }

        Team team = new Team(owner, name);
        teams.put(team.getTeamId(), team);
        playerTeams.put(owner, team.getTeamId());

        return team;
    }


    public boolean leaveTeam(UUID playerId) {
        UUID teamId = playerTeams.remove(playerId);

        if (teamId == null) {
            return false;
        }

        Team team = teams.get(teamId);

        if (team == null) {
            return false;
        }

        team.removeMember(playerId);

        // メンバー0人になったチームは削除
        if (team.getMembers().isEmpty()) {
            teams.remove(teamId);
        }

        return true;
    }

    
    public boolean invitePlayer(UUID inviter, UUID target) {
        Team team = getTeamByPlayer(inviter);

        if (team == null) return false;
        if (!team.hasRoleAtLeast(inviter, TeamRole.SUB_LEADER)) {
            return false;
        }
        if (hasTeam(target)) return false;

        invitations
                .computeIfAbsent(target, k -> new HashSet<>())
                .add(team.getTeamId());

        return true;
    }

    public boolean acceptInvite(UUID playerId, String teamName) {
        if (hasTeam(playerId)) return false;

        Set<UUID> invitedTeamIds = invitations.get(playerId);
        if (invitedTeamIds == null || invitedTeamIds.isEmpty()) return false;

        Team targetTeam = null;

        for (UUID teamId : invitedTeamIds) {
            Team team = teams.get(teamId);

            if (team != null && team.getName().equalsIgnoreCase(teamName)) {
                targetTeam = team;
                break;
            }
        }

        if (targetTeam == null) return false;

        targetTeam.addMember(playerId);
        playerTeams.put(playerId, targetTeam.getTeamId());

        invitations.remove(playerId);

        return true;
    }



    public boolean requestJoin(UUID playerId, String teamName) {

        if (hasTeam(playerId)) {
            return false;
        }

        Team targetTeam = null;

        for (Team team : teams.values()) {
            if (team.getName().equalsIgnoreCase(teamName)) {
                targetTeam = team;
                break;
            }
        }

        if (targetTeam == null) {
            return false;
        }

        joinRequests
                .computeIfAbsent(targetTeam.getTeamId(), k -> new HashSet<>())
                .add(playerId);

        return true;
    }

    public boolean acceptJoinRequest(UUID approverId, String playerName) {

        Team team = getTeamByPlayer(approverId);

        if (team == null) return false;

        if (!team.getOwner().equals(approverId))
            return false;

        UUID targetPlayer = null;

        for (UUID uuid : joinRequests.getOrDefault(team.getTeamId(), new HashSet<>())) {

            String name = Bukkit.getOfflinePlayer(uuid).getName();

            if (name != null && name.equalsIgnoreCase(playerName)) {
                targetPlayer = uuid;
                break;
            }
        }

        if (targetPlayer == null)
            return false;

        team.addMember(targetPlayer);

        playerTeams.put(targetPlayer, team.getTeamId());

        joinRequests.get(team.getTeamId()).remove(targetPlayer);

        return true;
    }



    public boolean kickPlayer(UUID kickerId, String playerName) {

        Team team = getTeamByPlayer(kickerId);

        if (team == null)
            return false;

        if (!team.hasRoleAtLeast(kickerId, TeamRole.LEADER)) {
            return false;
        }

        UUID targetPlayer = null;

        for (UUID uuid : team.getMembers()) {

            String name = Bukkit.getOfflinePlayer(uuid).getName();

            if (name != null &&
                    name.equalsIgnoreCase(playerName)) {

                targetPlayer = uuid;
                break;
            }
        }

        if (targetPlayer == null)
            return false;

        if (targetPlayer.equals(team.getOwner()))
            return false;

        team.removeMember(targetPlayer);

        playerTeams.remove(targetPlayer);

        return true;
    }


    public Team getTeamByName(String teamName) {
        for (Team team : teams.values()) {
            if (team.getName().equalsIgnoreCase(teamName)) {
                return team;
            }
        }
        return null;
    }

    public Team getTeamById(UUID teamId) {
        return teams.get(teamId);
    }


    public boolean hasPermission(UUID playerId, TeamRole requiredRole) {
        Team team = getTeamByPlayer(playerId);

        if (team == null) {
            return false;
        }

        return team.hasRoleAtLeast(playerId, requiredRole);
    }


    public boolean setRole(UUID executorId, String targetName, TeamRole newRole) {
    Team team = getTeamByPlayer(executorId);

    if (team == null) {
        return false;
    }

    // 今はOWNERだけが役職変更可能
    if (!team.getOwner().equals(executorId)) {
        return false;
    }

    UUID targetPlayer = null;

    for (UUID uuid : team.getMembers()) {
            String name = org.bukkit.Bukkit.getOfflinePlayer(uuid).getName();

            if (name != null && name.equalsIgnoreCase(targetName)) {
                targetPlayer = uuid;
                break;
            }
        }

        if (targetPlayer == null) {
            return false;
        }

        // OWNER変更は一旦禁止。あとで継承処理で対応する
        if (newRole == TeamRole.OWNER) {
            return false;
        }

        // 現OWNERを降格させるのも禁止
        if (targetPlayer.equals(team.getOwner())) {
            return false;
        }

        team.setRole(targetPlayer, newRole);
        return true;
    }

}
