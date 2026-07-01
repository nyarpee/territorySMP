package com.nyarpee.ui.player;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeItemFactory;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.badge.BadgeState;
import com.nyarpee.player.badge.PlayerBadgeInventory;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.player.stat.PlayerStatApplier;
import com.nyarpee.player.stat.PlayerStatCalculator;
import com.nyarpee.player.stat.PlayerStats;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerBadgeMenuListener implements Listener {

    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final PlayerBadgeInventoryRepository repository;
    private final PlayerStatCalculator playerStatCalculator;
    private final PlayerStatApplier playerStatApplier;

    public PlayerBadgeMenuListener(
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            PlayerBadgeInventoryRepository repository,
            PlayerStatCalculator playerStatCalculator,
            PlayerStatApplier playerStatApplier
    ) {
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.repository = repository;
        this.playerStatCalculator = playerStatCalculator;
        this.playerStatApplier = playerStatApplier;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof PlayerBadgeMenu.PlayerBadgeMenuHolder holder)) {
            return;
        }

        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        Inventory inventory = event.getInventory();

        PlayerBadgeInventory badgeInventory =
                repository.getOrCreate(holder.getPlayerId());

        Map<Integer, UUID> newBadgeSlots = new HashMap<>();

        for (int slot = 0; slot < badgeInventory.getEquipSlots(); slot++) {
            ItemStack item = inventory.getItem(slot);

            if (!badgeItemFactory.isBadgeItem(item)) {
                continue;
            }

            UUID badgeId = badgeItemFactory.readBadgeId(item);

            if (badgeId == null) {
                continue;
            }

            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            newBadgeSlots.put(slot, badgeId);
            badge.setState(BadgeState.ACTIVE);
        }

        badgeInventory.clear();

        for (Map.Entry<Integer, UUID> entry : newBadgeSlots.entrySet()) {
            badgeInventory.setBadge(
                    entry.getKey(),
                    entry.getValue()
            );
        }

        repository.save(badgeInventory);

        PlayerStats stats = playerStatCalculator.calculate(player);
        playerStatApplier.apply(player, stats);

        player.sendMessage("§aPlayer badges updated.");
    }
}