package com.nyarpee.badge;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

public class CropBadgeDropListener implements Listener {

    private static final double BADGE_DROP_CHANCE = 0.01;

    private static final Set<Material> TARGET_CROPS = EnumSet.of(
            Material.WHEAT,
            Material.CARROTS,
            Material.POTATOES,
            Material.BEETROOTS,
            Material.NETHER_WART,
            Material.COCOA
    );

    private final BadgeGenerator badgeGenerator;
    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final Random random = new Random();

    public CropBadgeDropListener(
            BadgeGenerator badgeGenerator,
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory
    ) {
        this.badgeGenerator = badgeGenerator;
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (!TARGET_CROPS.contains(block.getType())) {
            return;
        }

        if (!(block.getBlockData() instanceof Ageable ageable)) {
            return;
        }

        if (ageable.getAge() < ageable.getMaximumAge()) {
            return;
        }

        if (random.nextDouble() >= BADGE_DROP_CHANCE) {
            return;
        }

        Badge badge = badgeGenerator.generateCropBadge(block.getType());
        badgeManager.register(badge);

        ItemStack badgeItem = badgeItemFactory.createBadgeItem(badge);

        Location dropLocation = block.getLocation().add(0.5, 0.5, 0.5);
        dropLocation.getWorld().dropItemNaturally(dropLocation, badgeItem);

        event.getPlayer().sendMessage(
                ChatColor.LIGHT_PURPLE + "Rare Drop! "
                        + ChatColor.WHITE + badge.getName()
        );
    }
}
