package com.nyarpee.command;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeEffect;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.flag.FlagItemFactory;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryContribution;
import com.nyarpee.territory.TerritoryEffectSummary;
import com.nyarpee.territory.TerritoryEffectSummaryService;
import com.nyarpee.territory.TerritoryManager;
import com.nyarpee.territory.badge.TerritoryBadgeInventory;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;
import com.nyarpee.ui.TerritoryBadgeMenu;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TerritoryCommand implements CommandExecutor {

    private final Set<UUID> territoryModePlayers;
    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;
    private final TerritoryBadgeMenu territoryBadgeMenu;
    private final TerritoryEffectSummaryService territoryEffectSummaryService;
    private final BadgeManager badgeManager;
    private final TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository;
    private final FlagItemFactory flagItemFactory;

    public TerritoryCommand(
            Set<UUID> territoryModePlayers,
            TerritoryManager territoryManager,
            TeamManager teamManager,
            TerritoryBadgeMenu territoryBadgeMenu,
            TerritoryEffectSummaryService territoryEffectSummaryService,
            BadgeManager badgeManager,
            TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository,
            FlagItemFactory flagItemFactory
    ) {
        this.territoryModePlayers = territoryModePlayers;
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
        this.territoryBadgeMenu = territoryBadgeMenu;
        this.territoryEffectSummaryService = territoryEffectSummaryService;
        this.badgeManager = badgeManager;
        this.territoryBadgeInventoryRepository = territoryBadgeInventoryRepository;
        this.flagItemFactory = flagItemFactory;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("mode")) {
            return handleMode(player);
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("cleardisplays")) {
            return handleClearDisplays(player);
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("badges")) {
            return handleBadges(player);
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("info")) {
            return handleInfo(player);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("access")) {
            return handleAccess(player, args[1], args[2], true);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("unaccess")) {
            return handleAccess(player, args[1], args[2], false);
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("accesslist")) {
            return handleAccessList(player);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("transfer")) {
            return handleTransfer(player, args[1]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("withdraw")) {
            return handleWithdraw(player, args[1]);
        }

        sendUsage(player);
        return true;
    }

    private boolean handleMode(Player player) {
        UUID uuid = player.getUniqueId();

        if (territoryModePlayers.contains(uuid)) {
            territoryModePlayers.remove(uuid);
            player.sendMessage(ChatColor.RED + "Territory mode OFF");
        } else {
            territoryModePlayers.add(uuid);
            player.sendMessage(ChatColor.GREEN + "Territory mode ON");
        }

        return true;
    }

    private boolean handleClearDisplays(Player player) {
        int removed = 0;

        for (org.bukkit.entity.Entity entity : player.getWorld().getNearbyEntities(
                player.getLocation(),
                50,
                50,
                50
        )) {
            if (entity instanceof org.bukkit.entity.TextDisplay) {
                entity.remove();
                removed++;
            }
        }

        player.sendMessage(ChatColor.GREEN + "Removed TextDisplays: " + ChatColor.WHITE + removed);
        return true;
    }

    private boolean handleTransfer(Player player, String targetName) {
        Territory territory = getCurrentOwnedTerritory(player);

        if (territory == null) {
            return true;
        }

        if (territory.getStatus() == com.nyarpee.territory.TerritoryStatus.CONTESTED) {
            player.sendMessage(ChatColor.RED + "You cannot transfer land while it is contested.");
            return true;
        }

        UUID targetId = Bukkit.getOfflinePlayer(targetName).getUniqueId();

        if (targetId.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "You already own this territory.");
            return true;
        }

        Team targetTeam = teamManager.getTeamByPlayer(targetId);
        UUID targetTeamId = targetTeam == null ? null : targetTeam.getTeamId();

        territory.setLandOwnerPlayerId(targetId);
        territory.setOwnerTeamId(targetTeamId);
        territory.revokeAccess(targetId);

        player.sendMessage(ChatColor.GREEN + "Transferred LandOwner to "
                + ChatColor.WHITE + targetName
                + ChatColor.GREEN + ".");

        Player target = Bukkit.getPlayer(targetId);

        if (target != null && target.isOnline()) {
            target.sendMessage(ChatColor.GREEN + player.getName()
                    + " transferred a territory to you.");
            target.sendMessage(ChatColor.GRAY + "Chunk: "
                    + player.getLocation().getChunk().getX()
                    + ", "
                    + player.getLocation().getChunk().getZ());
        }

        return true;
    }

    private boolean handleWithdraw(Player player, String rawValue) {
        Territory territory = getCurrentOwnedTerritory(player);

        if (territory == null) {
            return true;
        }

        if (territory.getStatus() == com.nyarpee.territory.TerritoryStatus.CONTESTED) {
            player.sendMessage(ChatColor.RED + "You cannot withdraw power while this land is contested.");
            return true;
        }

        int value;

        try {
            value = Integer.parseInt(rawValue);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Value must be a whole number.");
            return true;
        }

        if (value <= 0) {
            player.sendMessage(ChatColor.RED + "Value must be greater than 0.");
            return true;
        }

        if (territory.getValue() < value) {
            player.sendMessage(ChatColor.RED + "This territory only has "
                    + ChatColor.WHITE + territory.getValue()
                    + ChatColor.RED + " power.");
            return true;
        }

        if (player.getInventory().firstEmpty() < 0) {
            player.sendMessage(ChatColor.RED + "Your inventory is full.");
            return true;
        }

        if (!territory.withdrawValue(value)) {
            player.sendMessage(ChatColor.RED + "Failed to withdraw territory power.");
            return true;
        }

        Team team = teamManager.getTeamByPlayer(player.getUniqueId());
        ItemStack flag = flagItemFactory.createFlag(team, player, value);
        player.getInventory().addItem(flag);

        player.sendMessage(ChatColor.GREEN + "Withdrew "
                + ChatColor.WHITE + value
                + ChatColor.GREEN + " power as a Territory Flag.");
        player.sendMessage(ChatColor.GRAY + "Remaining territory power: "
                + ChatColor.WHITE + territory.getValue());
        return true;
    }

    private boolean handleBadges(Player player) {
        Chunk chunk = player.getLocation().getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            player.sendMessage(ChatColor.RED + "This chunk is not claimed.");
            return true;
        }

        if (!territory.canAccessBadge(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You need badge access here.");
            player.sendMessage(ChatColor.YELLOW + "Ask LandOwner "
                    + ChatColor.WHITE + getPlayerName(territory.getLandOwnerPlayerId())
                    + ChatColor.YELLOW + " for: "
                    + ChatColor.AQUA + "/territory access badge " + player.getName());
            return true;
        }

        player.openInventory(
                territoryBadgeMenu.createInventory(territory, player.getUniqueId())
        );

        return true;
    }

    private boolean handleInfo(Player player) {
        Chunk chunk = player.getLocation().getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            player.sendMessage(ChatColor.GRAY + "This chunk is unclaimed.");
            return true;
        }

        Team ownerTeam = teamManager.getTeamById(
                territory.getOwnerTeamId()
        );

        TerritoryEffectSummary summary =
                territoryEffectSummaryService.summarize(
                        territory
                );

        TerritoryBadgeInventory inventory =
                territoryBadgeInventoryRepository.getOrCreate(territory.getKey());

        player.sendMessage(ChatColor.GOLD + "========== Territory ==========");
        player.sendMessage(ChatColor.YELLOW + "LandOwner: " + ChatColor.WHITE + getPlayerName(territory.getLandOwnerPlayerId()));
        player.sendMessage(ChatColor.YELLOW + "Team: " + ChatColor.WHITE + (ownerTeam == null ? "None" : ownerTeam.getName()));
        player.sendMessage(ChatColor.YELLOW + "Status: " + ChatColor.WHITE + territory.getStatus());
        player.sendMessage(ChatColor.YELLOW + "Value: " + ChatColor.WHITE + territory.getValue());
        player.sendMessage(ChatColor.RED + "Attack: " + ChatColor.WHITE + "+" + Math.round(summary.getAttackPercent()) + "%");
        player.sendMessage(ChatColor.BLUE + "Defense: " + ChatColor.WHITE + "+" + Math.round(summary.getDefensePercent()) + "%");

        sendContributorPower(player, territory);

        player.sendMessage(ChatColor.LIGHT_PURPLE + "========== Badges ==========");

        if (inventory.getBadgeSlots().isEmpty()) {
            player.sendMessage(ChatColor.GRAY + "No badges equipped.");
            return true;
        }

        for (Map.Entry<Integer, UUID> entry : inventory.getBadgeSlots().entrySet()) {
            int slot = entry.getKey();
            UUID badgeId = entry.getValue();

            Badge badge = badgeManager.getBadge(badgeId);

            if (badge == null) {
                player.sendMessage(ChatColor.DARK_GRAY + "Slot " + slot + ": " + ChatColor.RED + "Missing badge data");
                continue;
            }

            player.sendMessage(ChatColor.AQUA + "[" + slot + "] "
                    + ChatColor.WHITE + badge.getName()
                    + ChatColor.GRAY + " Lv." + badge.getLevel());

            for (BadgeEffect effect : badge.getEffects()) {
                player.sendMessage(ChatColor.GRAY + " - " + formatBadgeEffect(effect));
            }

            player.sendMessage(ChatColor.GRAY + " - Remaining: "
                    + ChatColor.WHITE + formatRemainingTime(badge.getRemainingMillis()));
        }

        return true;
    }

    private void sendContributorPower(Player player, Territory territory) {
        Map<UUID, Integer> powerByPlayer = new LinkedHashMap<>();

        for (TerritoryContribution contribution : territory.getContributions()) {
            UUID playerId = contribution.getActivatedPlayerId();
            powerByPlayer.put(
                    playerId,
                    powerByPlayer.getOrDefault(playerId, 0) + contribution.getValue()
            );
        }

        player.sendMessage(ChatColor.GREEN + "========== Contributors ==========");

        if (powerByPlayer.isEmpty()) {
            player.sendMessage(ChatColor.GRAY + "No contribution power.");
            return;
        }

        for (Map.Entry<UUID, Integer> entry : powerByPlayer.entrySet()) {
            player.sendMessage(ChatColor.WHITE + getPlayerName(entry.getKey())
                    + ChatColor.GRAY + ": "
                    + ChatColor.YELLOW + entry.getValue());
        }
    }

    private boolean handleAccess(
            Player player,
            String accessType,
            String targetName,
            boolean grant
    ) {
        Territory territory = getCurrentOwnedTerritory(player);

        if (territory == null) {
            return true;
        }

        String normalizedType = normalizeAccessType(accessType);

        if (normalizedType == null) {
            player.sendMessage(ChatColor.RED + "Access type must be chest, place, break, tnt, badge, or all.");
            return true;
        }

        UUID targetId = Bukkit.getOfflinePlayer(targetName).getUniqueId();

        if (targetId.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "You already own this territory.");
            return true;
        }

        if (grant) {
            grantAccess(territory, normalizedType, targetId);
            player.sendMessage(ChatColor.GREEN + "Granted "
                    + ChatColor.AQUA + normalizedType
                    + ChatColor.GREEN + " access to "
                    + ChatColor.WHITE + targetName + ChatColor.GREEN + ".");
        } else {
            revokeAccess(territory, normalizedType, targetId);
            player.sendMessage(ChatColor.YELLOW + "Revoked "
                    + ChatColor.AQUA + normalizedType
                    + ChatColor.YELLOW + " access from "
                    + ChatColor.WHITE + targetName + ChatColor.YELLOW + ".");
        }

        notifyAccessTarget(targetId, player, normalizedType, grant);
        return true;
    }

    private void grantAccess(Territory territory, String type, UUID targetId) {
        switch (type) {
            case "all":
                territory.grantAllAccess(targetId);
                break;
            case "chest":
                territory.grantChestAccess(targetId);
                break;
            case "place":
                territory.grantPlaceAccess(targetId);
                break;
            case "break":
                territory.grantBreakAccess(targetId);
                break;
            case "tnt":
                territory.grantTntAccess(targetId);
                break;
            case "badge":
                territory.grantBadgeAccess(targetId);
                break;
            default:
                break;
        }
    }

    private void revokeAccess(Territory territory, String type, UUID targetId) {
        switch (type) {
            case "all":
                territory.revokeAllAccess(targetId);
                break;
            case "chest":
                territory.revokeChestAccess(targetId);
                break;
            case "place":
                territory.revokePlaceAccess(targetId);
                break;
            case "break":
                territory.revokeBreakAccess(targetId);
                break;
            case "tnt":
                territory.revokeTntAccess(targetId);
                break;
            case "badge":
                territory.revokeBadgeAccess(targetId);
                break;
            default:
                break;
        }
    }

    private boolean handleAccessList(Player player) {
        Territory territory = getCurrentOwnedTerritory(player);

        if (territory == null) {
            return true;
        }

        player.sendMessage(ChatColor.GOLD + "========== Territory Access ==========");
        sendAccessSet(player, "All", territory.getAllAccessPlayerIds());
        sendAccessSet(player, "Chest", territory.getChestAccessPlayerIds());
        sendAccessSet(player, "Place", territory.getPlaceAccessPlayerIds());
        sendAccessSet(player, "Break", territory.getBreakAccessPlayerIds());
        sendAccessSet(player, "TNT", territory.getTntAccessPlayerIds());
        sendAccessSet(player, "Badge", territory.getBadgeAccessPlayerIds());
        return true;
    }

    private void sendAccessSet(Player player, String label, Set<UUID> playerIds) {
        if (playerIds.isEmpty()) {
            player.sendMessage(ChatColor.GRAY + label + ": none");
            return;
        }

        player.sendMessage(ChatColor.YELLOW + label + ":");

        for (UUID playerId : playerIds) {
            player.sendMessage(ChatColor.GRAY + "- " + ChatColor.WHITE + getPlayerName(playerId));
        }
    }

    private String normalizeAccessType(String raw) {
        if (raw.equalsIgnoreCase("all")) {
            return "all";
        }

        if (raw.equalsIgnoreCase("chest")) {
            return "chest";
        }

        if (raw.equalsIgnoreCase("place")) {
            return "place";
        }

        if (raw.equalsIgnoreCase("break")) {
            return "break";
        }

        if (raw.equalsIgnoreCase("tnt")) {
            return "tnt";
        }

        if (raw.equalsIgnoreCase("badge")) {
            return "badge";
        }

        return null;
    }

    private void notifyAccessTarget(
            UUID targetId,
            Player landOwner,
            String accessType,
            boolean granted
    ) {
        Player target = Bukkit.getPlayer(targetId);

        if (target == null || !target.isOnline()) {
            return;
        }

        if (granted) {
            target.sendMessage(ChatColor.GREEN + landOwner.getName()
                    + " granted you "
                    + ChatColor.AQUA + accessType
                    + ChatColor.GREEN + " access on their land.");
        } else {
            target.sendMessage(ChatColor.YELLOW + landOwner.getName()
                    + " revoked your "
                    + ChatColor.AQUA + accessType
                    + ChatColor.YELLOW + " access on their land.");
        }
    }

    private Territory getCurrentOwnedTerritory(Player player) {
        Territory territory = territoryManager.getTerritory(
                player.getLocation().getChunk()
        );

        if (territory == null) {
            player.sendMessage(ChatColor.RED + "This chunk is not claimed.");
            return null;
        }

        if (!territory.isLandOwner(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Only the LandOwner can change access.");
            return null;
        }

        return territory;
    }

    private String getPlayerName(UUID playerId) {
        if (playerId == null) {
            return "Unknown";
        }

        String name = Bukkit.getOfflinePlayer(playerId).getName();
        return name == null ? "Unknown" : name;
    }

    private String formatBadgeEffect(BadgeEffect effect) {
        String valueText = "+" + (int) Math.round(effect.getValue()) + "%";

        switch (effect.getType()) {
            case ATTACK_PERCENT:
                return ChatColor.RED + "Attack " + valueText;

            case DEFENSE_PERCENT:
                return ChatColor.BLUE + "Defense " + valueText;

            case MOB_DROP_PERCENT:
                return ChatColor.GOLD + "Mob Drop " + valueText;

            case MOB_EXP_PERCENT:
                return ChatColor.GREEN + "Mob EXP " + valueText;

            case CROP_GROWTH_PERCENT:
                return ChatColor.DARK_GREEN + "Crop Growth " + valueText;

            case CROP_DROP_PERCENT:
                return ChatColor.YELLOW + "Crop Drop " + valueText;

            case MINING_DROP_PERCENT:
                return ChatColor.GRAY + "Mining Drop " + valueText;

            case TARGET_SCOPE:
                return ChatColor.LIGHT_PURPLE + "Target "
                        + (effect.hasTargetName() ? effect.getTargetName() : "all");

            default:
                return ChatColor.WHITE + "Unknown Effect " + valueText;
        }
    }

    private String formatRemainingTime(long millis) {
        long totalSeconds = millis / 1000;
        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;

        if (days > 0) {
            return days + "d " + hours + "h";
        }

        return hours + "h";
    }

    private void sendUsage(Player player) {
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory mode");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory badges");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory info");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory transfer <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory withdraw <value>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory access chest <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory access place <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory access break <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory access tnt <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory access badge <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory access all <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory unaccess <type> <player>");
        player.sendMessage(ChatColor.YELLOW + "Usage: /territory accesslist");
    }
}
