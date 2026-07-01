package com.nyarpee.protection.explosion;

import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;

import java.util.Iterator;
import java.util.UUID;

public class ExplosionProtectionListener implements Listener {

    private final ExplosionOwnershipManager ownershipManager;
    private final ExplosionPolicy explosionPolicy;
    private final TeamManager teamManager;
    private final TerritoryManager territoryManager;

    public ExplosionProtectionListener(
            ExplosionOwnershipManager ownershipManager,
            ExplosionPolicy explosionPolicy,
            TeamManager teamManager,
            TerritoryManager territoryManager
    ) {
        this.ownershipManager = ownershipManager;
        this.explosionPolicy = explosionPolicy;
        this.teamManager = teamManager;
        this.territoryManager = territoryManager;
    }

    @EventHandler
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        if (!(event.getEntity() instanceof TNTPrimed tnt)) {
            return;
        }

        if (!(tnt.getSource() instanceof Player player)) {
            return;
        }

        Team team = teamManager.getTeamByPlayer(player.getUniqueId());

        ownershipManager.register(
                tnt.getUniqueId(),
                player.getUniqueId(),
                team == null ? null : team.getTeamId()
        );
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        Entity entity = event.getEntity();

        if (entity instanceof TNTPrimed tnt) {
            handleTntExplosion(event, tnt);
            return;
        }

        if (entity instanceof EnderCrystal) {
            removeTerritoryBlocks(event);
        }
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        if (event.getBlock().getType() != Material.RESPAWN_ANCHOR) {
            return;
        }

        event.blockList().removeIf(block ->
                territoryManager.getTerritory(block.getChunk()) != null
        );
    }

    private void handleTntExplosion(EntityExplodeEvent event, TNTPrimed tnt) {
        ExplosionOwner owner =
                ownershipManager.getOwner(tnt.getUniqueId());

        Iterator<Block> iterator = event.blockList().iterator();

        while (iterator.hasNext()) {
            Block block = iterator.next();

            if (!explosionPolicy.canBreakBlock(owner, block)) {
                iterator.remove();
            }
        }

        ownershipManager.remove(tnt.getUniqueId());
    }

    private void removeTerritoryBlocks(EntityExplodeEvent event) {
        event.blockList().removeIf(block ->
                territoryManager.getTerritory(block.getChunk()) != null
        );
    }
}
