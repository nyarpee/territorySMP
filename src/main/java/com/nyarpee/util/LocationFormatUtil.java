package com.nyarpee.util;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationFormatUtil {

    private LocationFormatUtil() {
    }

    public static String formatChunk(Chunk chunk) {
        return "Chunk[" + chunk.getX() + ", " + chunk.getZ() + "]";
    }

    public static String formatChunk(String worldName, int chunkX, int chunkZ) {
        return worldName + " Chunk[" + chunkX + ", " + chunkZ + "]";
    }

    public static String formatBlock(Location location) {
        if (location == null || location.getWorld() == null) {
            return "Unknown Location";
        }

        return location.getWorld().getName()
                + " X:" + location.getBlockX()
                + " Y:" + location.getBlockY()
                + " Z:" + location.getBlockZ();
    }

    public static String formatBlockShort(Location location) {
        if (location == null) {
            return "Unknown";
        }

        return "X:" + location.getBlockX()
                + " Y:" + location.getBlockY()
                + " Z:" + location.getBlockZ();
    }

    public static String formatChunkCenter(World world, int chunkX, int chunkZ) {
        int centerX = chunkX * 16 + 8;
        int centerZ = chunkZ * 16 + 8;

        return world.getName()
                + " X:" + centerX
                + " Z:" + centerZ;
    }
}