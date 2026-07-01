package com.nyarpee.ranking;

public enum RankingPeriod {
    DAY("day", 24L * 60L * 60L * 1000L),
    WEEK("week", 7L * 24L * 60L * 60L * 1000L),
    MONTH("month", 30L * 24L * 60L * 60L * 1000L),
    ALL("all", 0L);

    private final String commandName;
    private final long durationMillis;

    RankingPeriod(String commandName, long durationMillis) {
        this.commandName = commandName;
        this.durationMillis = durationMillis;
    }

    public long getStartMillis(long now) {
        if (durationMillis <= 0L) {
            return 0L;
        }

        return Math.max(0L, now - durationMillis);
    }

    public String getCommandName() {
        return commandName;
    }

    public static RankingPeriod fromCommand(String raw) {
        for (RankingPeriod period : values()) {
            if (period.commandName.equalsIgnoreCase(raw)) {
                return period;
            }
        }

        return null;
    }
}
