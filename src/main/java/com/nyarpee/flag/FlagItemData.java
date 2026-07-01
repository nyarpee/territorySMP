package com.nyarpee.flag;

import java.util.UUID;

public class FlagItemData {

    private final UUID originalTeamId;
    private final UUID buyerId;
    private final String buyerName;
    private final int value;
    private final boolean contestFlag;

    public FlagItemData(UUID originalTeamId, UUID buyerId, String buyerName, int value) {
        this(originalTeamId, buyerId, buyerName, value, false);
    }

    public FlagItemData(
            UUID originalTeamId,
            UUID buyerId,
            String buyerName,
            int value,
            boolean contestFlag
    ) {
        this.originalTeamId = originalTeamId;
        this.buyerId = buyerId;
        this.buyerName = buyerName;
        this.value = value;
        this.contestFlag = contestFlag;
    }

    public UUID getOriginalTeamId() {
        return originalTeamId;
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public int getValue() {
        return value;
    }

    public boolean isContestFlag() {
        return contestFlag;
    }
}
