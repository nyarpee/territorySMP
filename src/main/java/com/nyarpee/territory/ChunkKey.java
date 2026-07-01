package com.nyarpee.territory;

import org.bukkit.Chunk;

public class ChunkKey {

    public static String fromChunk(Chunk chunk) {
        return from(chunk.getWorld().getName(), chunk.getX(), chunk.getZ());
    }

    public static String from(String worldName, int chunkX, int chunkZ) {
        return worldName + ":" + chunkX + ":" + chunkZ;
    }
}