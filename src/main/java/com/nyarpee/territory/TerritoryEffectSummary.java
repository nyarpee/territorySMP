package com.nyarpee.territory;

public class TerritoryEffectSummary {

    private double attackPercent;
    private double defensePercent;

    private int mobBadges;
    private int cropBadges;
    private int miningBadges;
    private int utilityBadges;

    public double getAttackPercent() {
        return attackPercent;
    }

    public void addAttackPercent(double value) {
        attackPercent += value;
    }

    public double getDefensePercent() {
        return defensePercent;
    }

    public void addDefensePercent(double value) {
        defensePercent += value;
    }

    public int getMobBadges() {
        return mobBadges;
    }

    public void addMobBadge() {
        mobBadges++;
    }

    public int getCropBadges() {
        return cropBadges;
    }

    public void addCropBadge() {
        cropBadges++;
    }

    public int getMiningBadges() {
        return miningBadges;
    }

    public void addMiningBadge() {
        miningBadges++;
    }

    public int getUtilityBadges() {
        return utilityBadges;
    }

    public void addUtilityBadge() {
        utilityBadges++;
    }

    public int getTotalBadges() {
        return mobBadges
                + cropBadges
                + miningBadges
                + utilityBadges;
    }
}