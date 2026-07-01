package com.nyarpee.invasion;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeItemFactory;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.badge.BadgeState;
import com.nyarpee.notification.TeamNotificationService;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryManager;
import com.nyarpee.territory.TerritoryStatus;
import com.nyarpee.territory.badge.TerritoryBadgeInventory;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;

public class InvasionService {

    private final TerritoryManager territoryManager;
    private final InvasionFlagManager invasionFlagManager;
    private final TeamNotificationService teamNotificationService;
    private final TeamManager teamManager;
    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository;

    public InvasionService(
            TerritoryManager territoryManager,
            InvasionFlagManager invasionFlagManager,
            TeamNotificationService teamNotificationService,
            TeamManager teamManager,
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository
    ) {
        this.territoryManager = territoryManager;
        this.invasionFlagManager = invasionFlagManager;
        this.teamNotificationService = teamNotificationService;
        this.teamManager = teamManager;
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.territoryBadgeInventoryRepository = territoryBadgeInventoryRepository;
    }

    public void tick() {
        for (Territory territory : new ArrayList<>(territoryManager.getTerritories())) {
            if (territory.getStatus() != TerritoryStatus.CONTESTED) {
                continue;
            }

            if (territory.getInvasionFlagLocation() == null) {
                continue;
            }

            InvasionFlag invasionFlag = invasionFlagManager.get(
                    territory.getInvasionFlagLocation()
            );

            if (invasionFlag == null) {
                continue;
            }

            invasionFlag.updateDisplay();

            if (!invasionFlag.isFinished()) {
                continue;
            }

            finishContest(territory, invasionFlag);
        }
    }

    private void finishContest(Territory territory, InvasionFlag invasionFlag) {
        World world = Bukkit.getWorld(territory.getWorldName());

        if (world == null) {
            return;
        }

        Chunk chunk = world.getChunkAt(
                territory.getChunkX(),
                territory.getChunkZ()
        );

        int attackerPower = territoryManager.calculatePowerForSide(
                territory,
                invasionFlag.getActivatorId(),
                invasionFlag.getAttackerTeamId(),
                teamManager
        );

        int defenderPower = territoryManager.calculatePowerForSide(
                territory,
                territory.getLandOwnerPlayerId(),
                territory.getOwnerTeamId(),
                teamManager
        );

        if (attackerPower > defenderPower) {
            completeContestAttackWin(territory, invasionFlag, chunk);
            return;
        }

        completeContestDefenseWin(territory, invasionFlag, chunk);
    }

    private void completeContestAttackWin(
            Territory territory,
            InvasionFlag invasionFlag,
            Chunk chunk
    ) {
        dropTerritoryBadges(territory, invasionFlag.getLocation());

        territoryManager.completeContestInvasion(
                chunk,
                invasionFlag.getAttackerTeamId(),
                invasionFlag.getActivatorId(),
                territory.getLandOwnerPlayerId(),
                territory.getOwnerTeamId(),
                teamManager
        );

        invasionFlagManager.remove(invasionFlag.getLocation());

        Bukkit.broadcastMessage("A territory has been captured by contest!");

        alertTeamIfPresent(
                invasionFlag.getDefenderTeamId(),
                "Territory lost at ["
                        + territory.getChunkX()
                        + ", "
                        + territory.getChunkZ()
                        + "]"
        );

        notifyTeamIfPresent(
                invasionFlag.getAttackerTeamId(),
                "Territory captured at ["
                        + territory.getChunkX()
                        + ", "
                        + territory.getChunkZ()
                        + "] Land owner: "
                        + invasionFlag.getActivatorName()
        );
    }

    private void dropTerritoryBadges(
            Territory territory,
            Location location
    ) {
        TerritoryBadgeInventory inventory =
                territoryBadgeInventoryRepository.getOrCreate(territory.getKey());

        if (inventory.getBadgeSlots().isEmpty()) {
            return;
        }

        for (UUID badgeId : new HashSet<>(inventory.getBadgeSlots().values())) {
            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null || badge.getState() == BadgeState.EXPIRED) {
                continue;
            }

            badge.setState(BadgeState.ITEM);
            ItemStack item = badgeItemFactory.createBadgeItem(badge);
            location.getWorld().dropItemNaturally(location, item);
        }

        inventory.clear();
        territoryBadgeInventoryRepository.save(inventory);
    }

    private void completeContestDefenseWin(
            Territory territory,
            InvasionFlag invasionFlag,
            Chunk chunk
    ) {
        territoryManager.removePowerForSide(
                territory,
                invasionFlag.getActivatorId(),
                invasionFlag.getAttackerTeamId(),
                teamManager
        );

        territory.cancelInvasion();
        invasionFlagManager.remove(invasionFlag.getLocation());

        Bukkit.broadcastMessage("A territory contest was defended!");

        notifyTeamIfPresent(
                invasionFlag.getDefenderTeamId(),
                "Defense succeeded at ["
                        + territory.getChunkX()
                        + ", "
                        + territory.getChunkZ()
                        + "]"
        );

        alertTeamIfPresent(
                invasionFlag.getAttackerTeamId(),
                "Contest failed at ["
                        + chunk.getX()
                        + ", "
                        + chunk.getZ()
                        + "]"
        );
    }

    private void notifyTeamIfPresent(java.util.UUID teamId, String message) {
        if (teamId == null) {
            return;
        }

        teamNotificationService.notifyTeam(teamId, message);
    }

    private void alertTeamIfPresent(java.util.UUID teamId, String message) {
        if (teamId == null) {
            return;
        }

        teamNotificationService.alertTeam(teamId, message);
    }
}
