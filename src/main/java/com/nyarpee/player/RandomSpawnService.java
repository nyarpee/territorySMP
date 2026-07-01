package com.nyarpee.player;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.concurrent.ThreadLocalRandom;

public class RandomSpawnService {

    private static final int SAFE_LOCATION_ATTEMPTS = 64;

    private final int range;
    private final int halfRange;

    public RandomSpawnService(int range) {
        this.range = Math.max(1, range);
        this.halfRange = this.range / 2;
    }

    public Location findRandomSafeLocation(World world) {
        Location center = world.getSpawnLocation();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int attempt = 0; attempt < SAFE_LOCATION_ATTEMPTS; attempt++) {
            int x = center.getBlockX() + random.nextInt(
                    -halfRange,
                    halfRange + 1
            );
            int z = center.getBlockZ() + random.nextInt(
                    -halfRange,
                    halfRange + 1
            );
            int y = world.getHighestBlockYAt(x, z);
            Location location = new Location(world, x + 0.5, y + 1.0, z + 0.5);

            if (isSafeSpawnLocation(location)) {
                return location;
            }
        }

        Location fallback = center.clone().add(0.5, 0.0, 0.5);
        fallback.setY(world.getHighestBlockYAt(fallback) + 1.0);
        return fallback;
    }

    private boolean isSafeSpawnLocation(Location location) {
        Block feet = location.getBlock();
        Block head = feet.getRelative(0, 1, 0);
        Block ground = feet.getRelative(0, -1, 0);
        Material groundType = ground.getType();

        return feet.isPassable()
                && head.isPassable()
                && groundType.isSolid()
                && groundType != Material.LAVA
                && groundType != Material.MAGMA_BLOCK
                && groundType != Material.CACTUS
                && groundType != Material.FIRE
                && groundType != Material.CAMPFIRE
                && groundType != Material.SOUL_CAMPFIRE;
    }
}
