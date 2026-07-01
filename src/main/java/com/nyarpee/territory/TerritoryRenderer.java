package com.nyarpee.territory;

import com.nyarpee.invasion.InvasionFlag;
import com.nyarpee.invasion.InvasionFlagManager;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class TerritoryRenderer {

    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;
    private final InvasionFlagManager invasionFlagManager;

    public TerritoryRenderer(
            TerritoryManager territoryManager,
            TeamManager teamManager,
            InvasionFlagManager invasionFlagManager
    ) {
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
        this.invasionFlagManager = invasionFlagManager;
    }

    public void showTerritoryBorders(Player player) {
        Chunk center = player.getLocation().getChunk();
        World world = player.getWorld();

        int range = 5;

        for (int cx = center.getX() - range; cx <= center.getX() + range; cx++) {
            for (int cz = center.getZ() - range; cz <= center.getZ() + range; cz++) {
                Territory territory = territoryManager.getTerritory(world.getName(), cx, cz);

                if (territory == null) {
                    continue;
                }

                drawOuterBorders(player, world, cx, cz, territory);
            }
        }
    }

    public void showCurrentChunkBorder(Player player) {
        Chunk chunk = player.getLocation().getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory != null) {
            return;
        }

        World world = player.getWorld();
        Particle.DustOptions white = new Particle.DustOptions(Color.WHITE, 1.4f);

        int minX = chunk.getX() * 16;
        int minZ = chunk.getZ() * 16;
        int maxX = minX + 16;
        int maxZ = minZ + 16;

        double baseY = player.getLocation().getY() + 0.6;

        double[] yLevels = {
                baseY - 6,
                baseY - 3,
                baseY,
                baseY + 3,
                baseY + 6
        };

        for (double y : yLevels) {
            drawLine(player, world, minX, y, minZ, maxX, y, minZ, white);
            drawLine(player, world, minX, y, maxZ, maxX, y, maxZ, white);
            drawLine(player, world, minX, y, minZ, minX, y, maxZ, white);
            drawLine(player, world, maxX, y, minZ, maxX, y, maxZ, white);
        }
    }

    public void showCurrentChunkInfo(Player player) {
        Chunk chunk = player.getLocation().getChunk();
        Territory territory = territoryManager.getTerritory(chunk);

        if (territory == null) {
            player.sendActionBar(ChatColor.GRAY + "Unclaimed land"
                    + ChatColor.DARK_GRAY + " | "
                    + ChatColor.YELLOW + "Place a Territory Flag to claim this chunk");
            return;
        }

        String landOwnerName = getPlayerName(territory.getLandOwnerPlayerId());
        String teamName = getTeamName(territory.getOwnerTeamId());
        String relation = getRelationText(player, territory);

        if (territory.getStatus() == TerritoryStatus.CONTESTED) {
            InvasionFlag invasionFlag = invasionFlagManager.get(
                    territory.getInvasionFlagLocation()
            );

            String attackerName = invasionFlag == null
                    ? getPlayerName(territory.getAttackerPlayerId())
                    : invasionFlag.getActivatorName();

            player.sendActionBar(
                    ChatColor.YELLOW + "Contested land"
                            + ChatColor.DARK_GRAY + " | "
                            + ChatColor.GREEN + "Defender " + ChatColor.WHITE + landOwnerName
                            + ChatColor.GRAY + " (" + teamName + ")"
                            + ChatColor.DARK_GRAY + " | "
                            + ChatColor.RED + "Attacker " + ChatColor.WHITE + attackerName
                            + ChatColor.DARK_GRAY + " | "
                            + ChatColor.GOLD + "Value " + ChatColor.WHITE + territory.getValue()
            );
            return;
        }

        player.sendActionBar(
                getRelationColor(player, territory) + relation
                        + ChatColor.DARK_GRAY + " | "
                        + ChatColor.YELLOW + "LandOwner " + ChatColor.WHITE + landOwnerName
                        + ChatColor.DARK_GRAY + " | "
                        + ChatColor.AQUA + "Team " + ChatColor.WHITE + teamName
                        + ChatColor.DARK_GRAY + " | "
                        + ChatColor.GOLD + "Value " + ChatColor.WHITE + territory.getValue()
        );
    }

    private void drawOuterBorders(
            Player player,
            World world,
            int chunkX,
            int chunkZ,
            Territory territory
    ) {
        double offset = 0.35;

        double minX = chunkX * 16 + offset;
        double minZ = chunkZ * 16 + offset;
        double maxX = chunkX * 16 + 16 - offset;
        double maxZ = chunkZ * 16 + 16 - offset;

        double baseY = player.getLocation().getY() + 0.2;
        Particle.DustOptions color = getTerritoryColor(player, territory);

        double[] yLevels = {
                baseY - 6,
                baseY - 3,
                baseY,
                baseY + 3,
                baseY + 6
        };

        for (double y : yLevels) {
            drawLine(player, world, minX, y, minZ, maxX, y, minZ, color);
            drawLine(player, world, minX, y, maxZ, maxX, y, maxZ, color);
            drawLine(player, world, minX, y, minZ, minX, y, maxZ, color);
            drawLine(player, world, maxX, y, minZ, maxX, y, maxZ, color);
        }
    }

    private Particle.DustOptions getTerritoryColor(Player player, Territory territory) {
        if (territory.getStatus() == TerritoryStatus.CONTESTED) {
            return new Particle.DustOptions(Color.YELLOW, 1.8f);
        }

        if (territory.isLandOwner(player.getUniqueId())) {
            return new Particle.DustOptions(Color.fromRGB(65, 105, 225), 1.6f);
        }

        if (territory.canAccess(player.getUniqueId())) {
            return new Particle.DustOptions(Color.LIME, 1.5f);
        }

        Team playerTeam = teamManager.getTeamByPlayer(player.getUniqueId());

        if (playerTeam != null && playerTeam.getTeamId().equals(territory.getOwnerTeamId())) {
            return new Particle.DustOptions(Color.AQUA, 1.4f);
        }

        return new Particle.DustOptions(Color.RED, 1.4f);
    }

    private String getRelationText(Player player, Territory territory) {
        if (territory.isLandOwner(player.getUniqueId())) {
            return "YOUR LAND";
        }

        if (territory.canAccess(player.getUniqueId())) {
            return "ACCESS GRANTED";
        }

        Team playerTeam = teamManager.getTeamByPlayer(player.getUniqueId());

        if (playerTeam != null && playerTeam.getTeamId().equals(territory.getOwnerTeamId())) {
            return "ALLY LAND";
        }

        return "NO ACCESS";
    }

    private ChatColor getRelationColor(Player player, Territory territory) {
        if (territory.isLandOwner(player.getUniqueId())) {
            return ChatColor.BLUE;
        }

        if (territory.canAccess(player.getUniqueId())) {
            return ChatColor.GREEN;
        }

        Team playerTeam = teamManager.getTeamByPlayer(player.getUniqueId());

        if (playerTeam != null && playerTeam.getTeamId().equals(territory.getOwnerTeamId())) {
            return ChatColor.AQUA;
        }

        return ChatColor.RED;
    }

    private String getPlayerName(java.util.UUID playerId) {
        if (playerId == null) {
            return "Unknown";
        }

        String name = Bukkit.getOfflinePlayer(playerId).getName();
        return name == null ? "Unknown" : name;
    }

    private String getTeamName(java.util.UUID teamId) {
        Team team = teamManager.getTeamById(teamId);
        return team == null ? "None" : team.getName();
    }

    private void drawLine(
            Player player,
            World world,
            double x1,
            double y1,
            double z1,
            double x2,
            double y2,
            double z2,
            Particle.DustOptions color
    ) {
        double distance = Math.sqrt(
                Math.pow(x2 - x1, 2)
                        + Math.pow(y2 - y1, 2)
                        + Math.pow(z2 - z1, 2)
        );

        double step = 0.8;

        for (double i = 0; i <= distance; i += step) {
            double t = i / distance;

            double x = x1 + (x2 - x1) * t;
            double y = y1 + (y2 - y1) * t;
            double z = z1 + (z2 - z1) * t;

            player.spawnParticle(
                    Particle.DUST,
                    new Location(world, x, y, z),
                    1,
                    color
            );
        }
    }
}
