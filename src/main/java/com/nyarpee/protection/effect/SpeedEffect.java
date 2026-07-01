package com.nyarpee.protection.effect;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SpeedEffect {

    private final NamespacedKey speedKey;
    private final Map<UUID, Double> appliedPercents = new HashMap<>();

    public SpeedEffect(JavaPlugin plugin) {
        this.speedKey = new NamespacedKey(plugin, "territory_speed_bonus");
    }

    public void apply(Player player, double percent) {
        UUID playerId = player.getUniqueId();

        if (percent <= 0) {
            remove(player);
            return;
        }

        Double current = appliedPercents.get(playerId);

        if (current != null && Math.abs(current - percent) < 0.001) {
            return;
        }

        AttributeInstance attribute = player.getAttribute(Attribute.MOVEMENT_SPEED);

        if (attribute == null) {
            return;
        }

        removeModifier(attribute);

        double amount = percent / 100.0;

        AttributeModifier modifier = new AttributeModifier(
                speedKey,
                amount,
                AttributeModifier.Operation.ADD_SCALAR
        );

        attribute.addModifier(modifier);
        appliedPercents.put(playerId, percent);
    }

    public void remove(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.MOVEMENT_SPEED);

        if (attribute != null) {
            removeModifier(attribute);
        }

        appliedPercents.remove(player.getUniqueId());
    }

    private void removeModifier(AttributeInstance attribute) {
        for (AttributeModifier modifier : attribute.getModifiers()) {
            if (modifier.getKey().equals(speedKey)) {
                attribute.removeModifier(modifier);
            }
        }
    }
}