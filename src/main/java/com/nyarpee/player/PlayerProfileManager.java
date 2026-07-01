package com.nyarpee.player;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerProfileManager {

    private final Map<UUID, PlayerProfile> profiles = new HashMap<>();
    private final Map<UUID, Long> sessionStartTimes = new HashMap<>();

    public PlayerProfile getOrCreate(Player player) {
        PlayerProfile profile = profiles.get(player.getUniqueId());

        if (profile == null) {
            profile = new PlayerProfile(player.getUniqueId(), player.getName());
            profiles.put(player.getUniqueId(), profile);
        }

        profile.updateName(player.getName());
        return profile;
    }

    public PlayerProfile getProfile(UUID playerId) {
        return profiles.get(playerId);
    }

    public Collection<PlayerProfile> getProfiles() {
        return profiles.values();
    }

    public void loadProfile(PlayerProfile profile) {
        profiles.put(profile.getPlayerId(), profile);
    }

    public void clearPersistentData() {
        profiles.clear();
        sessionStartTimes.clear();
    }

    public void handleJoin(Player player) {
        PlayerProfile profile = getOrCreate(player);

        long now = System.currentTimeMillis();
        profile.setLastJoinTimeMillis(now);

        sessionStartTimes.put(player.getUniqueId(), now);
    }

    public void handleQuit(Player player) {
        UUID playerId = player.getUniqueId();

        PlayerProfile profile = getOrCreate(player);
        Long sessionStart = sessionStartTimes.remove(playerId);

        if (sessionStart == null) {
            return;
        }

        long playedMillis = System.currentTimeMillis() - sessionStart;
        profile.addPlayTimeMillis(playedMillis);
    }

    public void addKill(Player killer) {
        PlayerProfile profile = getOrCreate(killer);
        profile.addKill();
    }

    public void addDeath(Player player) {
        PlayerProfile profile = getOrCreate(player);
        profile.addDeath();
    }

    public long getCurrentPlayTimeMillis(Player player) {
        PlayerProfile profile = getOrCreate(player);

        long total = profile.getPlayTimeMillis();
        Long sessionStart = sessionStartTimes.get(player.getUniqueId());

        if (sessionStart != null) {
            total += System.currentTimeMillis() - sessionStart;
        }

        return total;
    }

    public void flushSessions() {
        long now = System.currentTimeMillis();

        for (Map.Entry<UUID, Long> entry : new HashMap<>(sessionStartTimes).entrySet()) {
            PlayerProfile profile = profiles.get(entry.getKey());

            if (profile == null) {
                continue;
            }

            profile.addPlayTimeMillis(now - entry.getValue());
            sessionStartTimes.put(entry.getKey(), now);
        }
    }
}
