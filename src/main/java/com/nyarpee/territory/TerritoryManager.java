package com.nyarpee.territory;


import org.bukkit.Chunk;
import org.bukkit.Location;

import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TerritoryManager {

    private final Map<String, Territory> territories = new HashMap<>();

    public boolean isClaimed(Chunk chunk) {
        return territories.containsKey(ChunkKey.fromChunk(chunk));
    }

    public void claim(Chunk chunk, UUID teamId, UUID playerId) {
        String key = ChunkKey.fromChunk(chunk);

        Territory territory = territories.get(key);

        if (territory == null) {
            territory = new Territory(
                    chunk.getWorld().getName(),
                    chunk.getX(),
                    chunk.getZ(),
                    teamId,
                    playerId
            );

            territories.put(key, territory);
            return;
        }

        territory.setOwnerTeamId(teamId);

        if (territory.getLandOwnerPlayerId() == null) {
            territory.setLandOwnerPlayerId(playerId);
        }

        territory.setStatus(TerritoryStatus.OWNED);
    }

    public UUID getOwner(Chunk chunk) {
        Territory territory = territories.get(ChunkKey.fromChunk(chunk));

        if (territory == null) {
            return null;
        }

        return territory.getOwnerTeamId();
    }

    public UUID getOwner(String worldName, int chunkX, int chunkZ) {
        Territory territory = territories.get(ChunkKey.from(worldName, chunkX, chunkZ));

        if (territory == null) {
            return null;
        }

        return territory.getOwnerTeamId();
    }

    public Territory getTerritory(Chunk chunk) {
        return territories.get(ChunkKey.fromChunk(chunk));
    }

    public Territory getTerritory(String worldName, int chunkX, int chunkZ) {
        return territories.get(ChunkKey.from(worldName, chunkX, chunkZ));
    }

    public Collection<Territory> getTerritories() {
        return territories.values();
    }

    public void loadTerritory(Territory territory) {
        if (territory == null) {
            return;
        }

        territories.put(territory.getKey(), territory);
    }

    public void clearPersistentData() {
        territories.clear();
    }

    public boolean isSameOwner(String worldName, int chunkX, int chunkZ, UUID ownerTeamId) {
        UUID otherOwner = getOwner(worldName, chunkX, chunkZ);
        return ownerTeamId.equals(otherOwner);
    }

    public boolean isContested(Chunk chunk) {
        Territory territory = getTerritory(chunk);

        return territory != null && territory.getStatus() == TerritoryStatus.CONTESTED;
    }

    public boolean isContested(String worldName, int chunkX, int chunkZ) {
        Territory territory = getTerritory(worldName, chunkX, chunkZ);

        return territory != null && territory.getStatus() == TerritoryStatus.CONTESTED;
    }

    public boolean startInvasion(Chunk chunk, UUID attackerTeamId, Location flagLocation) {
        Territory territory = getTerritory(chunk);

        if (territory == null) {
            return false;
        }

        if (territory.getStatus() == TerritoryStatus.CONTESTED) {
            return false;
        }

        if (territory.getOwnerTeamId().equals(attackerTeamId)) {
            return false;
        }

        territory.startInvasion(attackerTeamId, flagLocation);
        return true;
    }

    public boolean cancelInvasion(Chunk chunk) {
        Territory territory = getTerritory(chunk);

        if (territory == null) {
            return false;
        }

        if (territory.getStatus() != TerritoryStatus.CONTESTED) {
            return false;
        }

        territory.cancelInvasion();
        return true;
    }

    public boolean completeInvasion(
            Chunk chunk,
            UUID newOwnerTeamId,
            TerritoryContribution contribution
    ) {
        Territory territory = getTerritory(chunk);

        if (territory == null) {
            return false;
        }

        if (territory.getStatus() != TerritoryStatus.CONTESTED) {
            return false;
        }

        territory.completeInvasion(newOwnerTeamId, contribution);
        return true;
    }

    public Territory claimOrAddContribution(
            Chunk chunk,
            UUID teamId,
            TerritoryContribution contribution
    ) {
        String key = ChunkKey.fromChunk(chunk);

        Territory territory = territories.get(key);

        if (territory == null) {
            territory = new Territory(
                    chunk.getWorld().getName(),
                    chunk.getX(),
                    chunk.getZ(),
                    teamId
            );

            territories.put(key, territory);
        }

        territory.setOwnerTeamId(teamId);
        territory.setStatus(TerritoryStatus.OWNED);
        territory.addContribution(contribution);

        return territory;
    }

    public boolean isTeamInConflict(UUID teamId) {
        for (Territory territory : territories.values()) {
            if (territory.getStatus() != TerritoryStatus.CONTESTED) {
                continue;
            }

            if (teamId.equals(territory.getOwnerTeamId())) {
                return true;
            }

            if (teamId.equals(territory.getAttackerTeamId())) {
                return true;
            }
        }

        return false;
    }

    public void syncLandOwnerTeam(UUID playerId, UUID newTeamId) {
        if (playerId == null) {
            return;
        }

        for (Territory territory : territories.values()) {
            if (!playerId.equals(territory.getLandOwnerPlayerId())) {
                continue;
            }

            territory.setOwnerTeamId(newTeamId);
        }
    }

    public boolean canPlaceContestFlag(
            Chunk targetChunk,
            UUID playerId,
            UUID playerTeamId
    ) {
        Territory target = getTerritory(targetChunk);

        if (target == null) {
            return false;
        }

        if (playerId != null && playerId.equals(target.getLandOwnerPlayerId())) {
            return false;
        }

        String worldName = targetChunk.getWorld().getName();
        int chunkX = targetChunk.getX();
        int chunkZ = targetChunk.getZ();

        return canContestFromNeighbor(worldName, chunkX + 1, chunkZ, playerId, playerTeamId)
                || canContestFromNeighbor(worldName, chunkX - 1, chunkZ, playerId, playerTeamId)
                || canContestFromNeighbor(worldName, chunkX, chunkZ + 1, playerId, playerTeamId)
                || canContestFromNeighbor(worldName, chunkX, chunkZ - 1, playerId, playerTeamId);
    }

    public int calculatePowerForSide(
            Territory territory,
            UUID sidePlayerId,
            UUID sideTeamId,
            TeamManager teamManager
    ) {
        int power = 0;

        for (TerritoryContribution contribution : territory.getContributions()) {
            if (!isContributionForSide(contribution, sidePlayerId, sideTeamId, teamManager)) {
                continue;
            }

            power += contribution.getValue();
        }

        return power;
    }

    public int removePowerForSide(
            Territory territory,
            UUID sidePlayerId,
            UUID sideTeamId,
            TeamManager teamManager
    ) {
        if (territory == null) {
            return 0;
        }

        return territory.removeContributionsIf(contribution ->
                isContributionForSide(contribution, sidePlayerId, sideTeamId, teamManager)
        );
    }

    public boolean completeContestInvasion(
            Chunk chunk,
            UUID newOwnerTeamId,
            UUID newLandOwnerPlayerId,
            UUID losingPlayerId,
            UUID losingTeamId,
            TeamManager teamManager
    ) {
        Territory territory = getTerritory(chunk);

        if (territory == null) {
            return false;
        }

        if (territory.getStatus() != TerritoryStatus.CONTESTED) {
            return false;
        }

        removePowerForSide(
                territory,
                losingPlayerId,
                losingTeamId,
                teamManager
        );

        territory.setOwnerTeamId(newOwnerTeamId);
        territory.setLandOwnerPlayerId(newLandOwnerPlayerId);
        territory.cancelInvasion();

        return true;
    }




    public Territory claimOrAddContribution(
            Chunk chunk,
            UUID teamId,
            UUID playerId,
            TerritoryContribution contribution
    ) {
        String key = ChunkKey.fromChunk(chunk);

        Territory territory = territories.get(key);

        if (territory == null) {
            territory = new Territory(
                    chunk.getWorld().getName(),
                    chunk.getX(),
                    chunk.getZ(),
                    teamId,
                    playerId
            );

            territories.put(key, territory);
        }

        if (territory.getLandOwnerPlayerId() == null) {
            territory.setLandOwnerPlayerId(playerId);
        }

        territory.addContribution(contribution);

        return territory;
    }


    public boolean startInvasion(
            Chunk chunk,
            UUID attackerTeamId,
            UUID attackerPlayerId,
            Location flagLocation
    ) {
        Territory territory = getTerritory(chunk);

        if (territory == null) {
            return false;
        }

        if (territory.getStatus() == TerritoryStatus.CONTESTED) {
            return false;
        }

        if (territory.getLandOwnerPlayerId() != null
                && territory.getLandOwnerPlayerId().equals(attackerPlayerId)) {
            return false;
        }

        territory.startInvasion(
                attackerTeamId,
                attackerPlayerId,
                flagLocation
        );

        return true;
    }

    public boolean completeInvasion(
            Chunk chunk,
            UUID newOwnerTeamId,
            UUID newLandOwnerPlayerId,
            TerritoryContribution contribution
    ) {
        Territory territory = getTerritory(chunk);

        if (territory == null) {
            return false;
        }

        if (territory.getStatus() != TerritoryStatus.CONTESTED) {
            return false;
        }

        territory.completeInvasion(
                newOwnerTeamId,
                newLandOwnerPlayerId,
                contribution
        );

        return true;
    }

    public UUID getLandOwner(Chunk chunk) {
        Territory territory = getTerritory(chunk);

        if (territory == null) {
            return null;
        }

        return territory.getLandOwnerPlayerId();
    }

    private boolean canContestFromNeighbor(
            String worldName,
            int chunkX,
            int chunkZ,
            UUID playerId,
            UUID playerTeamId
    ) {
        Territory neighbor = getTerritory(worldName, chunkX, chunkZ);

        if (neighbor == null) {
            return true;
        }

        if (playerTeamId != null) {
            return playerTeamId.equals(neighbor.getOwnerTeamId());
        }

        return playerId != null && playerId.equals(neighbor.getLandOwnerPlayerId());
    }

    private boolean isContributionForSide(
            TerritoryContribution contribution,
            UUID sidePlayerId,
            UUID sideTeamId,
            TeamManager teamManager
    ) {
        if (sideTeamId == null) {
            return sidePlayerId != null
                    && sidePlayerId.equals(contribution.getActivatedPlayerId());
        }

        Team contributionTeam =
                teamManager.getTeamByPlayer(contribution.getActivatedPlayerId());

        return contributionTeam != null
                && sideTeamId.equals(contributionTeam.getTeamId());
    }
}
