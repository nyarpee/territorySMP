package com.nyarpee.team;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Team {

    private final UUID teamId;
    private UUID owner;
    private final String name;

    private final Map<UUID, TeamRole> members = new HashMap<>();

    public Team(UUID owner, String name) {
        this.teamId = UUID.randomUUID();
        this.owner = owner;
        this.name = name;
        this.members.put(owner, TeamRole.OWNER);
    }

    public Team(UUID teamId, UUID owner, String name) {
        this.teamId = teamId;
        this.owner = owner;
        this.name = name;
    }

    public UUID getTeamId() {
        return teamId;
    }

    public UUID getOwner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public Set<UUID> getMembers() {
        return members.keySet();
    }

    public Map<UUID, TeamRole> getMemberRoles() {
        return members;
    }

    public boolean isMember(UUID playerId) {
        return members.containsKey(playerId);
    }

    public void addMember(UUID playerId) {
        members.put(playerId, TeamRole.MEMBER);
    }

    public void addMember(UUID playerId, TeamRole role) {
        members.put(playerId, role);
    }

    public void removeMember(UUID playerId) {
        members.remove(playerId);
    }

    public TeamRole getRole(UUID playerId) {
        return members.get(playerId);
    }

    public void setRole(UUID playerId, TeamRole role) {
        if (!members.containsKey(playerId)) {
            return;
        }

        members.put(playerId, role);

        if (role == TeamRole.OWNER) {
            this.owner = playerId;
        }
    }

    public boolean hasRoleAtLeast(UUID playerId, TeamRole requiredRole) {
        TeamRole role = members.get(playerId);

        if (role == null) {
            return false;
        }

        return role.isAtLeast(requiredRole);
    }
}
