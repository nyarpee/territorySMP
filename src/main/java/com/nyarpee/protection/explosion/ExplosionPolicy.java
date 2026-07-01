package com.nyarpee.protection.explosion;

import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.block.Block;

import java.util.UUID;

public class ExplosionPolicy {

    private final TerritoryManager territoryManager;

    public ExplosionPolicy(TerritoryManager territoryManager) {
        this.territoryManager = territoryManager;
    }

    public boolean canBreakBlock(ExplosionOwner owner, Block block) {
        Territory territory = territoryManager.getTerritory(block.getChunk());

        if (territory == null) {
            return true;
        }

        if (owner == null) {
            return false;
        }

        return territory.canAccessTnt(owner.getPlayerId());
    }

    public boolean canBreakBlock(UUID tntOwnerTeamId, Block block) {
        Territory territory = territoryManager.getTerritory(block.getChunk());

        if (territory == null) {
            return true;
        }

        return false;
    }
}
