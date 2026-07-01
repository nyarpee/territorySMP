package com.nyarpee.input;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class VirtualSignInputResult {

    private final UUID playerId;
    private final String[] lines;
    private final boolean timedOut;

    public VirtualSignInputResult(UUID playerId, String[] lines) {
        this(playerId, lines, false);
    }

    public VirtualSignInputResult(UUID playerId, String[] lines, boolean timedOut) {
        this.playerId = playerId;
        this.lines = lines == null ? new String[0] : lines.clone();
        this.timedOut = timedOut;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String[] getLines() {
        return lines.clone();
    }

    public List<String> getLineList() {
        return Arrays.asList(getLines());
    }

    public String getFirstNonEmptyLine() {
        for (String line : lines) {
            if (line == null) {
                continue;
            }

            String text = line.trim();

            if (!text.isEmpty()) {
                return text;
            }
        }

        return "";
    }

    public boolean isTimedOut() {
        return timedOut;
    }
}
