package com.nyarpee.invasion;

import org.bukkit.Location;



import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;

public class InvasionFlagManager {

    private final Map<String, InvasionFlag> flags = new HashMap<>();

    public void register(InvasionFlag flag) {
        flags.put(locationKey(flag.getLocation()), flag);
    }

    public InvasionFlag get(Location location) {
        return flags.get(locationKey(location));
    }

    public boolean hasFlag(Location location) {
        return flags.containsKey(locationKey(location));
    }

    public void remove(Location location) {
        InvasionFlag flag = flags.remove(locationKey(location));

        if (flag != null) {
            flag.remove();
        }
    }


    public void removeOrphanDisplays() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (!(entity instanceof TextDisplay)) {
                    continue;
                }

                if (!entity.getScoreboardTags().contains("territory_invasion_flag_display")) {
                    continue;
                }

                boolean stillManaged = false;

                for (InvasionFlag flag : flags.values()) {
                    if (flag.getLocation().getWorld().equals(world)
                            && flag.getLocation().distanceSquared(entity.getLocation()) < 9.0) {
                        stillManaged = true;
                        break;
                    }
                }

                if (!stillManaged) {
                    entity.remove();
                }
            }
        }
    }

    public void removeOrphanDisplaysInChunk(org.bukkit.Chunk chunk) {
        for (org.bukkit.entity.Entity entity : chunk.getEntities()) {
            if (!(entity instanceof org.bukkit.entity.TextDisplay)) {
                continue;
            }

            boolean isTagged = entity.getScoreboardTags().contains("territory_invasion_flag_display");

            // 古いタグなし残骸も消したい場合
            boolean looksLikeFlagDisplay = false;

            if (entity instanceof org.bukkit.entity.TextDisplay textDisplay) {
                String text = textDisplay.getText();

                if (text != null && (text.contains("█") || text.contains("░"))) {
                    looksLikeFlagDisplay = true;
                }
            }

            if (!isTagged && !looksLikeFlagDisplay) {
                continue;
            }

            boolean stillManaged = false;

            for (InvasionFlag flag : flags.values()) {
                if (flag.getLocation().getWorld().equals(chunk.getWorld())
                        && flag.getLocation().getChunk().equals(chunk)
                        && flag.getLocation().distanceSquared(entity.getLocation()) < 16.0) {
                    stillManaged = true;
                    break;
                }
            }

            if (!stillManaged) {
                entity.remove();
            }
        }
    }



    public Collection<InvasionFlag> getFlags() {
        return flags.values();
    }

    public void removeAll() {
        for (InvasionFlag flag : flags.values()) {
            flag.remove();
        }

        flags.clear();
    }

    private String locationKey(Location location) {
        return location.getWorld().getName()
                + ":"
                + location.getBlockX()
                + ":"
                + location.getBlockY()
                + ":"
                + location.getBlockZ();
    }
}