package com.nyarpee.player.stat;

import com.nyarpee.protection.effect.MaxHealthEffect;
import com.nyarpee.protection.effect.SpeedEffect;

import org.bukkit.entity.Player;

public class PlayerStatApplier {

    private final SpeedEffect speedEffect;
    private final MaxHealthEffect maxHealthEffect;

    public PlayerStatApplier(
            SpeedEffect speedEffect,
            MaxHealthEffect maxHealthEffect
    ) {
        this.speedEffect = speedEffect;
        this.maxHealthEffect = maxHealthEffect;
    }

    public void apply(Player player, PlayerStats stats) {
        if (stats == null) {
            clear(player);
            return;
        }

        speedEffect.apply(player, stats.getSpeedPercent());
        maxHealthEffect.apply(player, stats.getMaxHealthPercent());
    }

    public void clear(Player player) {
        speedEffect.remove(player);
        maxHealthEffect.remove(player);
    }
}