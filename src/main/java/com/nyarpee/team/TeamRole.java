package com.nyarpee.team;

public enum TeamRole {
    OWNER(4),
    LEADER(3),
    SUB_LEADER(2),
    MEMBER(1);

    private final int power;

    TeamRole(int power) {
        this.power = power;
    }

    public boolean isAtLeast(TeamRole required) {
        return this.power >= required.power;
    }
}