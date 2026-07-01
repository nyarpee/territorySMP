package com.nyarpee.input;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.function.Consumer;

public class VirtualSignInputSession {

    private final UUID playerId;
    private final Location location;
    private final BlockData originalBlockData;
    private final Consumer<VirtualSignInputResult> callback;

    public VirtualSignInputSession(
            Player player,
            Location location,
            BlockData originalBlockData,
            Consumer<VirtualSignInputResult> callback
    ) {
        this.playerId = player.getUniqueId();
        this.location = location.clone();
        this.originalBlockData = originalBlockData;
        this.callback = callback;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Location getLocation() {
        return location.clone();
    }

    public BlockData getOriginalBlockData() {
        return originalBlockData;
    }

    public Consumer<VirtualSignInputResult> getCallback() {
        return callback;
    }

    public boolean isSameBlock(Location otherLocation) {
        return otherLocation != null
                && location.getWorld() != null
                && otherLocation.getWorld() != null
                && location.getWorld().equals(otherLocation.getWorld())
                && location.getBlockX() == otherLocation.getBlockX()
                && location.getBlockY() == otherLocation.getBlockY()
                && location.getBlockZ() == otherLocation.getBlockZ();
    }
}
