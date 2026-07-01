package com.nyarpee.input;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.BlockPosition;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;

public class VirtualSignInputService implements Listener {

    private static final long INPUT_TIMEOUT_TICKS = 20L * 60L * 2L;

    private final JavaPlugin plugin;
    private final ProtocolManager protocolManager;
    private final Map<UUID, VirtualSignInputSession> sessions = new ConcurrentHashMap<>();

    public VirtualSignInputService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.protocolManager = ProtocolLibrary.getProtocolManager();
        registerPacketListener();
    }

    public boolean open(
            Player player,
            String[] lines,
            Consumer<VirtualSignInputResult> callback
    ) {
        if (player == null || !player.isOnline() || callback == null) {
            return false;
        }

        cancel(player);

        Location location = getVirtualSignLocation(player);
        BlockData originalBlockData = location.getBlock().getBlockData();
        BlockData signBlockData = Material.OAK_SIGN.createBlockData();

        VirtualSignInputSession session = new VirtualSignInputSession(
                player,
                location,
                originalBlockData,
                callback
        );

        sessions.put(player.getUniqueId(), session);

        try {
            player.sendBlockChange(location, signBlockData);
        } catch (RuntimeException e) {
            sessions.remove(player.getUniqueId());
            plugin.getLogger().log(Level.WARNING, "Failed to send virtual sign block.", e);
            return false;
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> sendSignTextAndOpenEditor(player, session, normalizeLines(lines)), 1L);
        Bukkit.getScheduler().runTaskLater(plugin, () -> timeout(player, session), INPUT_TIMEOUT_TICKS);
        return true;
    }

    public void cancel(Player player) {
        if (player == null) {
            return;
        }

        VirtualSignInputSession session = sessions.remove(player.getUniqueId());

        if (session != null && player.isOnline()) {
            restoreBlock(player, session);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        sessions.remove(event.getPlayer().getUniqueId());
    }

    private void registerPacketListener() {
        protocolManager.addPacketListener(new PacketAdapter(
                plugin,
                ListenerPriority.NORMAL,
                PacketType.Play.Client.UPDATE_SIGN
        ) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                handleUpdateSignPacket(event);
            }
        });
    }

    private void sendSignTextAndOpenEditor(
            Player player,
            VirtualSignInputSession session,
            String[] lines
    ) {
        VirtualSignInputSession current = sessions.get(player.getUniqueId());

        if (current != session || !player.isOnline()) {
            return;
        }

        Location location = session.getLocation();

        try {
            player.sendSignChange(location, lines);
            sendOpenSignEditorPacket(player, location);
        } catch (RuntimeException | InvocationTargetException e) {
            sessions.remove(player.getUniqueId());
            restoreBlock(player, session);
            plugin.getLogger().log(Level.WARNING, "Failed to open virtual sign input.", e);
            player.sendMessage("§cCould not open sign input.");
        }
    }

    private void sendOpenSignEditorPacket(Player player, Location location)
            throws InvocationTargetException {
        PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.OPEN_SIGN_EDITOR);
        packet.getBlockPositionModifier().write(
                0,
                new BlockPosition(
                        location.getBlockX(),
                        location.getBlockY(),
                        location.getBlockZ()
                )
        );
        packet.getBooleans().writeSafely(0, true);
        protocolManager.sendServerPacket(player, packet);
    }

    private void handleUpdateSignPacket(PacketEvent event) {
        Player player = event.getPlayer();
        VirtualSignInputSession session = sessions.get(player.getUniqueId());

        if (session == null) {
            return;
        }

        Location packetLocation = readLocation(player, event.getPacket());

        if (!session.isSameBlock(packetLocation)) {
            return;
        }

        String[] lines = readLines(event.getPacket());
        event.setCancelled(true);
        sessions.remove(player.getUniqueId());

        Bukkit.getScheduler().runTask(plugin, () -> {
            restoreBlock(player, session);
            session.getCallback().accept(new VirtualSignInputResult(player.getUniqueId(), lines));
        });
    }

    private Location readLocation(Player player, PacketContainer packet) {
        BlockPosition position = packet.getBlockPositionModifier().read(0);
        return new Location(
                player.getWorld(),
                position.getX(),
                position.getY(),
                position.getZ()
        );
    }

    private String[] readLines(PacketContainer packet) {
        try {
            String[] lines = packet.getStringArrays().read(0);
            return normalizeLines(lines);
        } catch (RuntimeException e) {
            return new String[]{"", "", "", ""};
        }
    }

    private void timeout(Player player, VirtualSignInputSession session) {
        VirtualSignInputSession current = sessions.get(player.getUniqueId());

        if (current != session) {
            return;
        }

        sessions.remove(player.getUniqueId());

        if (player.isOnline()) {
            restoreBlock(player, session);
            player.sendMessage("§cInput timed out.");
            session.getCallback().accept(new VirtualSignInputResult(
                    player.getUniqueId(),
                    new String[]{"", "", "", ""},
                    true
            ));
        }
    }

    private void restoreBlock(Player player, VirtualSignInputSession session) {
        try {
            player.sendBlockChange(session.getLocation(), session.getOriginalBlockData());
        } catch (RuntimeException ignored) {
        }
    }

    private Location getVirtualSignLocation(Player player) {
        Location location = player.getLocation();
        BlockFace facing = getCardinalFacing(location.getYaw());
        BlockFace behind = facing.getOppositeFace();

        return location
                .getBlock()
                .getRelative(behind)
                .getRelative(BlockFace.UP)
                .getLocation();
    }

    private BlockFace getCardinalFacing(float yaw) {
        float normalizedYaw = (yaw % 360.0F + 360.0F) % 360.0F;

        if (normalizedYaw >= 45.0F && normalizedYaw < 135.0F) {
            return BlockFace.WEST;
        }

        if (normalizedYaw >= 135.0F && normalizedYaw < 225.0F) {
            return BlockFace.NORTH;
        }

        if (normalizedYaw >= 225.0F && normalizedYaw < 315.0F) {
            return BlockFace.EAST;
        }

        return BlockFace.SOUTH;
    }

    private String[] normalizeLines(String[] input) {
        String[] lines = new String[]{"", "", "", ""};

        if (input == null) {
            return lines;
        }

        for (int i = 0; i < lines.length && i < input.length; i++) {
            lines[i] = input[i] == null ? "" : input[i];
        }

        return lines;
    }
}
