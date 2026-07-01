package com.nyarpee.badge;

import org.bukkit.Location;
import org.bukkit.ChatColor;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class MobBadgeDropListener implements Listener {

    private static final double BADGE_DROP_CHANCE = 0.01;

    private final BadgeGenerator badgeGenerator;
    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;

    private final Random random = new Random();

    public MobBadgeDropListener(
            BadgeGenerator badgeGenerator,
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory
    ) {
        this.badgeGenerator = badgeGenerator;
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();

        if (entity.getKiller() == null) {
            return;
        }

        if (entity.getType() == EntityType.PLAYER) {
            return;
        }

        if (!isValidMob(entity.getType())) {
            return;
        }

        if (random.nextDouble() >= BADGE_DROP_CHANCE) {
            return;
        }

        Badge badge = badgeGenerator.generateMobBadge(entity.getType());

        badgeManager.register(badge);

        ItemStack badgeItem = badgeItemFactory.createBadgeItem(badge);

        Location dropLocation = entity.getLocation();
        dropLocation.getWorld().dropItemNaturally(dropLocation, badgeItem);

        Player killer = entity.getKiller();
        killer.sendMessage(
                ChatColor.LIGHT_PURPLE + "Rare Drop! "
                        + ChatColor.WHITE + badge.getName()
        );
    }

    private boolean isValidMob(EntityType type) {
        return type.isAlive()
                && type.isSpawnable()
                && type != EntityType.ARMOR_STAND;
    }
}
