package com.nyarpee.protection;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class MiningFatigueService {

    public void apply(Player player, int attackValue, int defenseValue) {
        int amplifier = calculateAmplifier(attackValue, defenseValue);

        if (amplifier < 0) {
            player.removePotionEffect(PotionEffectType.MINING_FATIGUE);
            return;
        }

        player.addPotionEffect(
                new PotionEffect(
                        PotionEffectType.MINING_FATIGUE,
                        20,
                        amplifier,
                        true,
                        false,
                        false
                )
        );
    }

    private int calculateAmplifier(int attackValue, int defenseValue) {
        if (defenseValue <= 0) {
            return -1;
        }

        double ratio = attackValue / (double) defenseValue;

        if (ratio >= 0.80) return -1; // 80%以上: なし
        if (ratio >= 0.65) return 0;  // I
        if (ratio >= 0.50) return 1;  // II
        if (ratio >= 0.35) return 2;  // III
        if (ratio >= 0.20) return 3;  // IV

        return 4;                     // V
    }
}