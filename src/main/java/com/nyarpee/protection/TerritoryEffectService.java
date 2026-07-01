package com.nyarpee.protection;

import com.nyarpee.player.stat.PlayerStatApplier;
import com.nyarpee.player.stat.PlayerStatCalculator;
import com.nyarpee.player.stat.PlayerStats;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;

public class TerritoryEffectService {

    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;

    private final PlayerStatCalculator playerStatCalculator;
    private final PlayerStatApplier playerStatApplier;

    public TerritoryEffectService(
            TerritoryManager territoryManager,
            TeamManager teamManager,
            PlayerStatCalculator playerStatCalculator,
            PlayerStatApplier playerStatApplier
    ) {
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
        this.playerStatCalculator = playerStatCalculator;
        this.playerStatApplier = playerStatApplier;
    }

    public void applyAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            apply(player);
        }
    }

    public void apply(Player player) {
        Chunk chunk = player.getLocation().getChunk();

        applyGlow(player, chunk);

        PlayerStats stats = playerStatCalculator.calculate(player);
        playerStatApplier.apply(player, stats);
    }

    private void applyGlow(Player player, Chunk chunk) {
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            player.setGlowing(false);
            return;
        }

        player.setGlowing(!territory.canAccess(player.getUniqueId()));
    }

    public void updateGlowingPlayers() {
        applyAll();
    }
}
