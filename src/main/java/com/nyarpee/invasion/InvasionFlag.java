package com.nyarpee.invasion;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;

import java.util.UUID;

public class InvasionFlag {

    private final Location location;

    private final UUID originalTeamId;
    private final UUID attackerTeamId;
    private final UUID defenderTeamId;
    private final UUID activatorId;
    private final String activatorName;

    private final int value;
    private int hp;

    private final long startTimeMillis;
    private final long durationMillis;

    private TextDisplay textDisplay;

    public InvasionFlag(
            Location location,
            UUID attackerTeamId,
            UUID defenderTeamId,
            UUID activatorId,
            String activatorName,
            UUID originalTeamId,
            int value,
            long durationMillis
    ) {
        this.location = location;
        this.attackerTeamId = attackerTeamId;
        this.defenderTeamId = defenderTeamId;
        this.activatorId = activatorId;
        this.activatorName = activatorName;
        this.originalTeamId = originalTeamId;
        this.value = value;
        this.hp = 100;
        this.startTimeMillis = System.currentTimeMillis();
        this.durationMillis = durationMillis;

        createDisplay();
        updateDisplay();
    }

    public Location getLocation() {
        return location;
    }

    public UUID getOriginalTeamId() {
        return originalTeamId;
    }

    public UUID getAttackerTeamId() {
        return attackerTeamId;
    }

    public UUID getDefenderTeamId() {
        return defenderTeamId;
    }

    public UUID getActivatorId() {
        return activatorId;
    }

    public String getActivatorName() {
        return activatorName;
    }

    public int getValue() {
        return value;
    }

    public int getHp() {
        return hp;
    }

    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    public long getDurationMillis() {
        return durationMillis;
    }

    public long getRemainingMillis() {
        long elapsed = System.currentTimeMillis() - startTimeMillis;
        return Math.max(0L, durationMillis - elapsed);
    }

    public boolean isFinished() {
        return getRemainingMillis() <= 0;
    }

    public int damage(int amount) {
        hp = Math.max(0, hp - amount);
        updateDisplay();
        return hp;
    }

    public void resetHp() {
        hp = 100;
        updateDisplay();
    }

    public void updateDisplay() {
        if (textDisplay == null || textDisplay.isDead()) {
            return;
        }

        textDisplay.setText(makeDisplayText());
    }

    public void remove() {
        Block block = location.getBlock();

        if (block.getType().name().endsWith("_BANNER")) {
            block.setType(Material.AIR);
        }

        if (textDisplay != null && !textDisplay.isDead()) {
            textDisplay.remove();
        }
    }

    private void createDisplay() {
        if (location.getWorld() == null) {
            return;
        }

        Location displayLocation = location.clone().add(0.5, 1.8, 0.5);

        textDisplay = location.getWorld().spawn(displayLocation, TextDisplay.class);
        textDisplay.setBillboard(Display.Billboard.CENTER);
        textDisplay.setSeeThrough(true);
        textDisplay.setShadowed(true);

        textDisplay.addScoreboardTag("territory_invasion_flag_display");
        textDisplay.setGlowing(true);
    }

    private String makeDisplayText() {
        int bars = 10;
        int filled = (int) Math.ceil(hp / 10.0);
        int percent = hp;

        StringBuilder bar = new StringBuilder();

        for (int i = 1; i <= bars; i++) {
            if (i <= filled) {
                bar.append("|");
            } else {
                bar.append(".");
            }
        }

        long remainingSeconds = getRemainingMillis() / 1000;
        String timeText = formatTime(remainingSeconds);

        return "[" + bar + "] " + percent + "% | " + timeText;
    }

    private String formatTime(long seconds) {
        long minutes = seconds / 60;
        long restSeconds = seconds % 60;

        return minutes + ":" + String.format("%02d", restSeconds);
    }
}
