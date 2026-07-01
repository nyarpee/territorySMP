package com.nyarpee.ranking;

public enum RankingType {
    TERRITORY("territory", "Territory Owned"),
    POWER("power", "Power Contributed"),
    KILL("kill", "Kills"),
    DEATH("death", "Deaths");

    private final String commandName;
    private final String displayName;

    RankingType(String commandName, String displayName) {
        this.commandName = commandName;
        this.displayName = displayName;
    }

    public String getCommandName() {
        return commandName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RankingType fromCommand(String raw) {
        for (RankingType type : values()) {
            if (type.commandName.equalsIgnoreCase(raw)) {
                return type;
            }
        }

        return null;
    }
}
