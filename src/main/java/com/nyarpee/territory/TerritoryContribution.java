package com.nyarpee.territory;

import java.util.UUID;

public class TerritoryContribution {

    private final UUID activatedPlayerId;
    private final String activatedPlayerName;
    private final UUID activatedTeamId;

    private final int value;

    private final UUID flagOriginalTeamId;

    private final long activatedTimeMillis;

    public TerritoryContribution(
            UUID activatedPlayerId,
            String activatedPlayerName,
            UUID activatedTeamId,
            int value,
            UUID flagOriginalTeamId,
            long activatedTimeMillis
    ) {
        this.activatedPlayerId = activatedPlayerId;
        this.activatedPlayerName = activatedPlayerName;
        this.activatedTeamId = activatedTeamId;
        this.value = value;
        this.flagOriginalTeamId = flagOriginalTeamId;
        this.activatedTimeMillis = activatedTimeMillis;
    }

    public UUID getActivatedPlayerId() {
        return activatedPlayerId;
    }

    public String getActivatedPlayerName() {
        return activatedPlayerName;
    }

    public UUID getActivatedTeamId() {
        return activatedTeamId;
    }

    public int getValue() {
        return value;
    }

    public UUID getFlagOriginalTeamId() {
        return flagOriginalTeamId;
    }

    public long getActivatedTimeMillis() {
        return activatedTimeMillis;
    }
}