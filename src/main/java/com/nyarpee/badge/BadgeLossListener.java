package com.nyarpee.badge;

import com.nyarpee.player.badge.PlayerBadgeInventory;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.UUID;

public class BadgeLossListener implements Listener {

    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final PlayerBadgeInventoryRepository playerBadgeInventoryRepository;

    public BadgeLossListener(
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            PlayerBadgeInventoryRepository playerBadgeInventoryRepository
    ) {
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.playerBadgeInventoryRepository = playerBadgeInventoryRepository;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        if (player.getKiller() == null) {
            return;
        }

        PlayerBadgeInventory inventory =
                playerBadgeInventoryRepository.getOrCreate(player.getUniqueId());

        if (inventory.getBadgeSlots().isEmpty()) {
            return;
        }

        Location location = player.getLocation();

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
        playerBadgeInventoryRepository.save(inventory);
    }
}
