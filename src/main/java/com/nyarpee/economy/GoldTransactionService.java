package com.nyarpee.economy;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class GoldTransactionService {

    private final GoldAccountManager goldAccountManager;

    public GoldTransactionService(GoldAccountManager goldAccountManager) {
        this.goldAccountManager = goldAccountManager;
    }

    public GoldTransactionResult depositHeldRawGold(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null) {
            return GoldTransactionResult.failure(ChatColor.RED + "Hold raw gold or raw gold block in your main hand.");
        }

        int value;

        if (item.getType() == Material.RAW_GOLD) {
            value = item.getAmount();
        } else if (item.getType() == Material.RAW_GOLD_BLOCK) {
            value = item.getAmount() * 9;
        } else {
            return GoldTransactionResult.failure(ChatColor.RED + "Hold raw gold or raw gold block in your main hand.");
        }

        if (value <= 0) {
            return GoldTransactionResult.failure(ChatColor.RED + "No raw gold to deposit.");
        }

        UUID playerId = player.getUniqueId();
        goldAccountManager.getOrCreate(playerId).addBalance(value);
        item.setAmount(0);

        return GoldTransactionResult.success(
                ChatColor.GREEN + "Deposited "
                        + ChatColor.WHITE + GoldFormat.format(value)
                        + ChatColor.GREEN + " gold."
        );
    }

    public GoldTransactionResult withdraw(Player player, int amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return GoldTransactionResult.failure(ChatColor.RED + "Amount must be greater than 0.");
        }

        UUID playerId = player.getUniqueId();

        boolean removed = goldAccountManager.getOrCreate(playerId).removeBalance(amount);

        if (!removed) {
            return GoldTransactionResult.failure(ChatColor.RED + "Not enough gold balance.");
        }

        ItemStack rawGold = new ItemStack(Material.RAW_GOLD, amount);
        player.getInventory().addItem(rawGold);

        return GoldTransactionResult.success(
                ChatColor.GREEN + "Withdrew "
                        + ChatColor.WHITE + GoldFormat.format(amount)
                        + ChatColor.GREEN + " raw gold."
        );
    }

    public GoldTransactionResult transfer(UUID fromPlayerId, UUID toPlayerId, double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return GoldTransactionResult.failure(ChatColor.RED + "Amount must be greater than 0.");
        }

        GoldAccount from = goldAccountManager.getOrCreate(fromPlayerId);
        GoldAccount to = goldAccountManager.getOrCreate(toPlayerId);

        if (!from.removeBalance(amount)) {
            return GoldTransactionResult.failure(ChatColor.RED + "Not enough gold balance.");
        }

        to.addBalance(amount);

        return GoldTransactionResult.success(
                ChatColor.GREEN + "Transferred "
                        + ChatColor.WHITE + GoldFormat.format(amount)
                        + ChatColor.GREEN + " gold."
        );
    }

    public GoldTransactionResult spend(UUID playerId, double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return GoldTransactionResult.failure(ChatColor.RED + "Amount must be greater than 0.");
        }

        GoldAccount account = goldAccountManager.getOrCreate(playerId);

        if (!account.removeBalance(amount)) {
            return GoldTransactionResult.failure(ChatColor.RED + "Not enough gold balance.");
        }

        return GoldTransactionResult.success(
                ChatColor.GREEN + "Spent "
                        + ChatColor.WHITE + GoldFormat.format(amount)
                        + ChatColor.GREEN + " gold."
        );
    }

    public void receive(UUID playerId, double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return;
        }

        goldAccountManager.getOrCreate(playerId).addBalance(amount);
    }

    public double getBalance(UUID playerId) {
        return goldAccountManager.getBalance(playerId);
    }
}
