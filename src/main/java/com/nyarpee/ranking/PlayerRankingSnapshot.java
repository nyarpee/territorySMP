package com.nyarpee.ranking;

import java.util.UUID;

public class PlayerRankingSnapshot {

    private final UUID playerId;
    private final String playerName;
    private final UUID teamId;
    private final String teamName;
    private final int territoryOwned;
    private final int powerContributed;

    public PlayerRankingSnapshot(
            UUID playerId,
            String playerName,
            UUID teamId,
            String teamName,
            int territoryOwned,
            int powerContributed
    ) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.teamId = teamId;
        this.teamName = teamName;
        this.territoryOwned = territoryOwned;
        this.powerContributed = powerContributed;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public UUID getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public int getTerritoryOwned() {
        return territoryOwned;
    }

    public int getPowerContributed() {
        return powerContributed;
    }
}
