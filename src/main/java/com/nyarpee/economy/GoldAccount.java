package com.nyarpee.economy;

import java.util.UUID;

public class GoldAccount {

    private final UUID playerId;
    private double balance;

    public GoldAccount(UUID playerId) {
        this.playerId = playerId;
        this.balance = 0;
    }

    public GoldAccount(UUID playerId, double balance) {
        this.playerId = playerId;
        this.balance = Double.isFinite(balance) ? Math.max(0, balance) : 0;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public double getBalance() {
        return balance;
    }

    public void addBalance(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return;
        }

        this.balance += amount;
    }

    public boolean removeBalance(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) return false;
        if (balance < amount) return false;

        this.balance -= amount;
        return true;
    }

    public void setBalance(double balance) {
        if (!Double.isFinite(balance)) {
            this.balance = 0;
            return;
        }

        this.balance = Math.max(0, balance);
    }
}
