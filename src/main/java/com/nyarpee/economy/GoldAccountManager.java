package com.nyarpee.economy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GoldAccountManager {

    private final Map<UUID, GoldAccount> accounts = new HashMap<>();

    public GoldAccount getOrCreate(UUID playerId) {
        return accounts.computeIfAbsent(playerId, GoldAccount::new);
    }

    public double getBalance(UUID playerId) {
        return getOrCreate(playerId).getBalance();
    }

    public Map<UUID, GoldAccount> getAccounts() {
        return accounts;
    }

    public void loadAccount(GoldAccount account) {
        accounts.put(account.getPlayerId(), account);
    }

    public void clearPersistentData() {
        accounts.clear();
    }
}
