package com.nyarpee.market;

public enum MarketSortMode {
    LATEST("Latest"),
    OLDEST("Oldest"),
    MIN_PRICE("Min Price"),
    MAX_PRICE("Max Price");

    private final String label;

    MarketSortMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public MarketSortMode next() {
        MarketSortMode[] allModes = values();
        return allModes[(ordinal() + 1) % allModes.length];
    }
}
