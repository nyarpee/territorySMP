package com.nyarpee.protection;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeEffect;
import com.nyarpee.badge.BadgeEffectType;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.player.badge.PlayerBadgeInventory;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class TerritoryActionEffectListener implements Listener {

    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;
    private final TerritoryBadgeEffectCalculator badgeEffectCalculator;
    private final BadgeManager badgeManager;
    private final PlayerBadgeInventoryRepository playerBadgeInventoryRepository;
    private final Random random = new Random();

    public TerritoryActionEffectListener(
            TerritoryManager territoryManager,
            TeamManager teamManager,
            TerritoryBadgeEffectCalculator badgeEffectCalculator,
            BadgeManager badgeManager,
            PlayerBadgeInventoryRepository playerBadgeInventoryRepository
    ) {
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
        this.badgeEffectCalculator = badgeEffectCalculator;
        this.badgeManager = badgeManager;
        this.playerBadgeInventoryRepository = playerBadgeInventoryRepository;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        Player attacker = getAttacker(event.getDamager());

        if (attacker == null) {
            return;
        }

        Chunk chunk = attacker.getLocation().getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            return;
        }

        double attackPercent =
                badgeEffectCalculator.getTotalEffectPercent(
                        territory,
                        BadgeEffectType.ATTACK_PERCENT,
                        attacker,
                        teamManager
                );

        if (attackPercent <= 0) {
            return;
        }

        double multiplier = 1.0 + (attackPercent / 100.0);

        event.setDamage(event.getDamage() * multiplier);
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();

        if (killer == null) {
            return;
        }

        String mobName = formatEnumName(entity.getType().name());
        Territory territory = territoryManager.getTerritory(entity.getLocation().getChunk());

        double dropPercent = getTerritoryEffect(
                territory,
                BadgeEffectType.MOB_DROP_PERCENT,
                killer,
                mobName
        );
        dropPercent += getTerritoryEffect(
                territory,
                BadgeEffectType.DROP_RATE_PERCENT,
                killer,
                null
        );
        dropPercent += getPlayerBadgeEffect(
                killer,
                BadgeEffectType.MOB_DROP_PERCENT,
                mobName
        );
        dropPercent += getPlayerBadgeEffect(
                killer,
                BadgeEffectType.DROP_RATE_PERCENT,
                null
        );

        increaseDrops(event.getDrops(), dropPercent);

        double expPercent = getTerritoryEffect(
                territory,
                BadgeEffectType.MOB_EXP_PERCENT,
                killer,
                mobName
        );
        expPercent += getTerritoryEffect(
                territory,
                BadgeEffectType.EXPERIENCE_PERCENT,
                killer,
                null
        );
        expPercent += getPlayerBadgeEffect(
                killer,
                BadgeEffectType.MOB_EXP_PERCENT,
                mobName
        );
        expPercent += getPlayerBadgeEffect(
                killer,
                BadgeEffectType.EXPERIENCE_PERCENT,
                null
        );

        if (expPercent > 0) {
            event.setDroppedExp(increaseAmount(event.getDroppedExp(), expPercent));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCropBreak(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (!(block.getBlockData() instanceof Ageable ageable)) {
            return;
        }

        if (ageable.getAge() < ageable.getMaximumAge()) {
            return;
        }

        String cropName = formatEnumName(block.getType().name());
        Player player = event.getPlayer();
        Territory territory = territoryManager.getTerritory(block.getChunk());

        double dropPercent = getTerritoryEffect(
                territory,
                BadgeEffectType.CROP_DROP_PERCENT,
                player,
                cropName
        );
        dropPercent += getTerritoryEffect(
                territory,
                BadgeEffectType.DROP_RATE_PERCENT,
                player,
                null
        );
        dropPercent += getPlayerBadgeEffect(
                player,
                BadgeEffectType.CROP_DROP_PERCENT,
                cropName
        );
        dropPercent += getPlayerBadgeEffect(
                player,
                BadgeEffectType.DROP_RATE_PERCENT,
                null
        );

        if (dropPercent <= 0) {
            return;
        }

        Collection<ItemStack> rawDrops =
                block.getDrops(player.getInventory().getItemInMainHand());

        List<ItemStack> drops = new ArrayList<>(rawDrops);

        if (drops.isEmpty()) {
            return;
        }

        event.setDropItems(false);

        for (ItemStack drop : drops) {
            ItemStack increased = drop.clone();
            increased.setAmount(increaseAmount(drop.getAmount(), dropPercent));
            block.getWorld().dropItemNaturally(block.getLocation(), increased);
        }
    }

    private double getTerritoryEffect(
            Territory territory,
            BadgeEffectType type,
            Player player,
            String targetName
    ) {
        if (territory == null) {
            return 0.0;
        }

        return badgeEffectCalculator.getTotalEffectPercent(
                territory,
                type,
                player,
                teamManager,
                targetName
        );
    }

    private double getPlayerBadgeEffect(
            Player player,
            BadgeEffectType type,
            String targetName
    ) {
        PlayerBadgeInventory inventory =
                playerBadgeInventoryRepository.getOrCreate(player.getUniqueId());

        double total = 0.0;

        for (UUID badgeId : inventory.getBadgeSlots().values()) {
            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                continue;
            }

            for (BadgeEffect effect : badge.getEffects()) {
                if (effect.getType() != type) {
                    continue;
                }

                if (!matchesTargetName(effect, targetName)) {
                    continue;
                }

                total += effect.getValue();
            }
        }

        return total;
    }

    private void increaseDrops(List<ItemStack> drops, double percent) {
        if (percent <= 0) {
            return;
        }

        for (ItemStack drop : drops) {
            drop.setAmount(increaseAmount(drop.getAmount(), percent));
        }
    }

    private int increaseAmount(int baseAmount, double percent) {
        double raw = baseAmount * (1.0 + percent / 100.0);
        int whole = (int) Math.floor(raw);
        double fractional = raw - whole;

        if (random.nextDouble() < fractional) {
            whole++;
        }

        return Math.max(baseAmount, whole);
    }

    private boolean matchesTargetName(BadgeEffect effect, String targetName) {
        if (targetName == null || targetName.isBlank()) {
            return true;
        }

        if (!effect.hasTargetName()) {
            return true;
        }

        return effect.getTargetName().equalsIgnoreCase(targetName);
    }

    private String formatEnumName(String enumName) {
        String[] parts = enumName.toLowerCase().split("_");

        StringBuilder builder = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            builder.append(Character.toUpperCase(part.charAt(0)));
            builder.append(part.substring(1));
            builder.append(" ");
        }

        return builder.toString().trim();
    }

    private Player getAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }

        return null;
    }
}
