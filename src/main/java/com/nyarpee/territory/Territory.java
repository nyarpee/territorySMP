package com.nyarpee.territory;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public class Territory {

    private final String worldName;
    private final int chunkX;
    private final int chunkZ;

    // 互換用。今後は「土地所有」ではなく「現在の所属/支援チーム」寄りにする
    private UUID ownerTeamId;

    // 新ルールの中心：土地の管理者
    private UUID landOwnerPlayerId;

    private TerritoryStatus status;

    private int value;
    private final List<TerritoryContribution> contributions = new ArrayList<>();
    private final Set<UUID> allAccessPlayerIds = new HashSet<>();
    private final Set<UUID> chestAccessPlayerIds = new HashSet<>();
    private final Set<UUID> placeAccessPlayerIds = new HashSet<>();
    private final Set<UUID> breakAccessPlayerIds = new HashSet<>();
    private final Set<UUID> tntAccessPlayerIds = new HashSet<>();
    private final Set<UUID> badgeAccessPlayerIds = new HashSet<>();

    private UUID attackerTeamId;
    private UUID attackerPlayerId;

    private Location invasionFlagLocation;
    private long invasionStartTimeMillis;

    public Territory(
            String worldName,
            int chunkX,
            int chunkZ,
            UUID ownerTeamId,
            UUID landOwnerPlayerId
    ) {
        this.worldName = worldName;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.ownerTeamId = ownerTeamId;
        this.landOwnerPlayerId = landOwnerPlayerId;
        this.status = TerritoryStatus.OWNED;
        this.value = 0;
    }

    // 既存コード互換用
    public Territory(String worldName, int chunkX, int chunkZ, UUID ownerTeamId) {
        this(worldName, chunkX, chunkZ, ownerTeamId, null);
    }

    public String getWorldName() {
        return worldName;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public UUID getOwnerTeamId() {
        return ownerTeamId;
    }

    public void setOwnerTeamId(UUID ownerTeamId) {
        this.ownerTeamId = ownerTeamId;
    }

    public UUID getLandOwnerPlayerId() {
        return landOwnerPlayerId;
    }

    public void setLandOwnerPlayerId(UUID landOwnerPlayerId) {
        this.landOwnerPlayerId = landOwnerPlayerId;
    }

    public boolean isLandOwner(UUID playerId) {
        return playerId != null && playerId.equals(landOwnerPlayerId);
    }

    public boolean canAccess(UUID playerId) {
        return isLandOwner(playerId)
                || (playerId != null && allAccessPlayerIds.contains(playerId));
    }

    public boolean canAccessChest(UUID playerId) {
        return canAccess(playerId)
                || (playerId != null && chestAccessPlayerIds.contains(playerId));
    }

    public boolean canAccessPlace(UUID playerId) {
        return canAccess(playerId)
                || (playerId != null && placeAccessPlayerIds.contains(playerId));
    }

    public boolean canAccessBreak(UUID playerId) {
        return canAccess(playerId)
                || (playerId != null && breakAccessPlayerIds.contains(playerId));
    }

    public boolean canAccessTnt(UUID playerId) {
        return canAccess(playerId)
                || (playerId != null && tntAccessPlayerIds.contains(playerId));
    }

    public boolean canAccessBadge(UUID playerId) {
        return canAccess(playerId)
                || (playerId != null && badgeAccessPlayerIds.contains(playerId));
    }

    public void grantAccess(UUID playerId) {
        grantAllAccess(playerId);
    }

    public void grantAllAccess(UUID playerId) {
        if (playerId == null || isLandOwner(playerId)) {
            return;
        }

        allAccessPlayerIds.add(playerId);
    }

    public void grantChestAccess(UUID playerId) {
        if (playerId == null || isLandOwner(playerId)) {
            return;
        }

        chestAccessPlayerIds.add(playerId);
    }

    public void grantPlaceAccess(UUID playerId) {
        if (playerId == null || isLandOwner(playerId)) {
            return;
        }

        placeAccessPlayerIds.add(playerId);
    }

    public void grantBreakAccess(UUID playerId) {
        if (playerId == null || isLandOwner(playerId)) {
            return;
        }

        breakAccessPlayerIds.add(playerId);
    }

    public void grantTntAccess(UUID playerId) {
        if (playerId == null || isLandOwner(playerId)) {
            return;
        }

        tntAccessPlayerIds.add(playerId);
    }

    public void grantBadgeAccess(UUID playerId) {
        if (playerId == null || isLandOwner(playerId)) {
            return;
        }

        badgeAccessPlayerIds.add(playerId);
    }

    public void revokeAccess(UUID playerId) {
        if (playerId == null) {
            return;
        }

        allAccessPlayerIds.remove(playerId);
        chestAccessPlayerIds.remove(playerId);
        placeAccessPlayerIds.remove(playerId);
        breakAccessPlayerIds.remove(playerId);
        tntAccessPlayerIds.remove(playerId);
        badgeAccessPlayerIds.remove(playerId);
    }

    public void revokeAllAccess(UUID playerId) {
        if (playerId == null) {
            return;
        }

        allAccessPlayerIds.remove(playerId);
    }

    public void revokeChestAccess(UUID playerId) {
        if (playerId == null) {
            return;
        }

        chestAccessPlayerIds.remove(playerId);
    }

    public void revokePlaceAccess(UUID playerId) {
        if (playerId == null) {
            return;
        }

        placeAccessPlayerIds.remove(playerId);
    }

    public void revokeBreakAccess(UUID playerId) {
        if (playerId == null) {
            return;
        }

        breakAccessPlayerIds.remove(playerId);
    }

    public void revokeTntAccess(UUID playerId) {
        if (playerId == null) {
            return;
        }

        tntAccessPlayerIds.remove(playerId);
    }

    public void revokeBadgeAccess(UUID playerId) {
        if (playerId == null) {
            return;
        }

        badgeAccessPlayerIds.remove(playerId);
    }

    public Set<UUID> getAccessPlayerIds() {
        return allAccessPlayerIds;
    }

    public Set<UUID> getAllAccessPlayerIds() {
        return allAccessPlayerIds;
    }

    public Set<UUID> getChestAccessPlayerIds() {
        return chestAccessPlayerIds;
    }

    public Set<UUID> getPlaceAccessPlayerIds() {
        return placeAccessPlayerIds;
    }

    public Set<UUID> getBreakAccessPlayerIds() {
        return breakAccessPlayerIds;
    }

    public Set<UUID> getTntAccessPlayerIds() {
        return tntAccessPlayerIds;
    }

    public Set<UUID> getBadgeAccessPlayerIds() {
        return badgeAccessPlayerIds;
    }

    public void addLoadedContribution(TerritoryContribution contribution) {
        addContribution(contribution);
    }

    public void addLoadedAccess(String type, UUID playerId) {
        switch (type) {
            case "all":
                grantAllAccess(playerId);
                break;
            case "chest":
                grantChestAccess(playerId);
                break;
            case "place":
                grantPlaceAccess(playerId);
                break;
            case "break":
                grantBreakAccess(playerId);
                break;
            case "tnt":
                grantTntAccess(playerId);
                break;
            case "badge":
                grantBadgeAccess(playerId);
                break;
            default:
                break;
        }
    }

    public TerritoryStatus getStatus() {
        return status;
    }

    public void setStatus(TerritoryStatus status) {
        this.status = status;
    }

    public int getValue() {
        return value;
    }

    public List<TerritoryContribution> getContributions() {
        return contributions;
    }

    public void addContribution(TerritoryContribution contribution) {
        if (contribution == null) {
            return;
        }

        contributions.add(contribution);
        value += contribution.getValue();
    }

    public boolean withdrawValue(int amount) {
        if (amount <= 0 || value < amount) {
            return false;
        }

        int remaining = amount;
        List<TerritoryContribution> reducedContributions = new ArrayList<>();
        Iterator<TerritoryContribution> iterator = contributions.iterator();

        while (iterator.hasNext() && remaining > 0) {
            TerritoryContribution contribution = iterator.next();
            int contributionValue = contribution.getValue();

            if (contributionValue <= remaining) {
                remaining -= contributionValue;
                iterator.remove();
                continue;
            }

            iterator.remove();
            reducedContributions.add(
                    new TerritoryContribution(
                            contribution.getActivatedPlayerId(),
                            contribution.getActivatedPlayerName(),
                            contribution.getActivatedTeamId(),
                            contributionValue - remaining,
                            contribution.getFlagOriginalTeamId(),
                            contribution.getActivatedTimeMillis()
                    )
            );
            remaining = 0;
        }

        contributions.addAll(reducedContributions);
        value -= amount;
        return true;
    }

    public int removeContributionsIf(Predicate<TerritoryContribution> predicate) {
        int removedValue = 0;
        Iterator<TerritoryContribution> iterator = contributions.iterator();

        while (iterator.hasNext()) {
            TerritoryContribution contribution = iterator.next();

            if (!predicate.test(contribution)) {
                continue;
            }

            removedValue += contribution.getValue();
            iterator.remove();
        }

        value = Math.max(0, value - removedValue);
        return removedValue;
    }

    public void setValue(int value) {
        this.value = Math.max(0, value);
    }

    public UUID getAttackerTeamId() {
        return attackerTeamId;
    }

    public UUID getAttackerPlayerId() {
        return attackerPlayerId;
    }

    public Location getInvasionFlagLocation() {
        return invasionFlagLocation;
    }

    public long getInvasionStartTimeMillis() {
        return invasionStartTimeMillis;
    }

    public String getKey() {
        return worldName + ":" + chunkX + ":" + chunkZ;
    }

    public void startInvasion(
            UUID attackerTeamId,
            UUID attackerPlayerId,
            Location flagLocation
    ) {
        this.attackerTeamId = attackerTeamId;
        this.attackerPlayerId = attackerPlayerId;
        this.invasionFlagLocation = flagLocation;
        this.invasionStartTimeMillis = System.currentTimeMillis();
        this.status = TerritoryStatus.CONTESTED;
    }

    // 既存コード互換用
    public void startInvasion(UUID attackerTeamId, Location flagLocation) {
        startInvasion(attackerTeamId, null, flagLocation);
    }

    public void cancelInvasion() {
        this.attackerTeamId = null;
        this.attackerPlayerId = null;
        this.invasionFlagLocation = null;
        this.invasionStartTimeMillis = 0L;
        this.status = TerritoryStatus.OWNED;
    }

    public void completeInvasion(
            UUID newOwnerTeamId,
            UUID newLandOwnerPlayerId,
            TerritoryContribution contribution
    ) {
        this.ownerTeamId = newOwnerTeamId;
        this.landOwnerPlayerId = newLandOwnerPlayerId;

        this.value = 0;
        this.contributions.clear();

        if (contribution != null) {
            addContribution(contribution);
        }

        this.attackerTeamId = null;
        this.attackerPlayerId = null;
        this.invasionFlagLocation = null;
        this.invasionStartTimeMillis = 0L;
        this.status = TerritoryStatus.OWNED;
    }

    // 既存コード互換用
    public void completeInvasion(UUID newOwnerTeamId, TerritoryContribution contribution) {
        completeInvasion(newOwnerTeamId, null, contribution);
    }
}
