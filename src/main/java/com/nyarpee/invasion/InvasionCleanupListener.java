package com.nyarpee.invasion;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;

public class InvasionCleanupListener implements Listener {

    private final InvasionFlagManager invasionFlagManager;

    public InvasionCleanupListener(InvasionFlagManager invasionFlagManager) {
        this.invasionFlagManager = invasionFlagManager;
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        invasionFlagManager.removeOrphanDisplaysInChunk(event.getChunk());
    }
}