package com.nyarpee.ranking;

import java.util.UUID;

public class TeamRankingSnapshot {

    private final UUID teamId;
    private final String teamName;
    private final int territoryOwned;
    private final int powerContributed;
    private final int memberCount;

    public TeamRankingSnapshot(
            UUID teamId,
            String teamName,
            int territoryOwned,
            int powerContributed,
            int memberCount
    ) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.territoryOwned = territoryOwned;
        this.powerContributed = powerContributed;
        this.memberCount = memberCount;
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

    public int getMemberCount() {
        return memberCount;
    }
}
