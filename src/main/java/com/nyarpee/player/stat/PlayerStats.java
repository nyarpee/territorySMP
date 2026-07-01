package com.nyarpee.player.stat;

public class PlayerStats {

    private double speedPercent;
    private double maxHealthPercent;
    private double attackPercent;

    public double getSpeedPercent() {
        return speedPercent;
    }

    public void addSpeedPercent(double value) {
        this.speedPercent += value;
    }

    public double getMaxHealthPercent() {
        return maxHealthPercent;
    }

    public void addMaxHealthPercent(double value) {
        this.maxHealthPercent += value;
    }

    public double getAttackPercent() {
        return attackPercent;
    }

    public void addAttackPercent(double value) {
        this.attackPercent += value;
    }

    public boolean isEmpty() {
        return speedPercent == 0
                && maxHealthPercent == 0
                && attackPercent == 0;
    }
}