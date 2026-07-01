package com.nyarpee.storage;

import com.nyarpee.badge.BadgeManager;
import com.nyarpee.economy.GoldAccountManager;
import com.nyarpee.market.MarketRepository;
import com.nyarpee.market.MemoryMarketRepository;
import com.nyarpee.player.PlayerProfileManager;
import com.nyarpee.player.badge.MemoryPlayerBadgeInventoryRepository;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.TerritoryManager;
import com.nyarpee.territory.badge.MemoryTerritoryBadgeInventoryRepository;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;

import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;

public class DatabaseMigrationService {

    private final JavaPlugin plugin;

    public DatabaseMigrationService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean importSqliteToTarget(
            DatabaseService targetDatabaseService,
            String sqliteFileName
    ) {
        Path sqlitePath = plugin.getDataFolder().toPath().resolve(sqliteFileName);

        if (!Files.exists(sqlitePath)) {
            plugin.getLogger().warning("SQLite migration source not found: " + sqlitePath);
            return false;
        }

        TeamManager teamManager = new TeamManager();
        TerritoryManager territoryManager = new TerritoryManager();
        GoldAccountManager goldAccountManager = new GoldAccountManager();
        PlayerProfileManager playerProfileManager = new PlayerProfileManager();
        BadgeManager badgeManager = new BadgeManager();
        TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository =
                new MemoryTerritoryBadgeInventoryRepository();
        PlayerBadgeInventoryRepository playerBadgeInventoryRepository =
                new MemoryPlayerBadgeInventoryRepository();
        MarketRepository marketRepository =
                new MemoryMarketRepository();

        DatabaseService sourceDatabaseService = new DatabaseService(
                plugin,
                new DatabaseConnectionProvider(plugin, sqliteFileName),
                "sqlite-migration:" + sqliteFileName
        );

        try {
            plugin.getLogger().info("Starting SQLite -> target database migration from " + sqlitePath);

            sourceDatabaseService.open();

            if (!sourceDatabaseService.isOpen()) {
                plugin.getLogger().severe("SQLite migration source could not be opened.");
                return false;
            }

            if (!targetDatabaseService.isOpen()) {
                plugin.getLogger().severe("Migration target database is not open.");
                return false;
            }

            boolean loaded = sourceDatabaseService.loadAll(
                    teamManager,
                    territoryManager,
                    goldAccountManager,
                    playerProfileManager,
                    badgeManager,
                    territoryBadgeInventoryRepository,
                    playerBadgeInventoryRepository,
                    marketRepository
            );

            if (!loaded) {
                plugin.getLogger().severe("SQLite migration source could not be loaded.");
                return false;
            }

            boolean saved = targetDatabaseService.saveAll(
                    teamManager,
                    territoryManager,
                    goldAccountManager,
                    playerProfileManager,
                    badgeManager,
                    territoryBadgeInventoryRepository,
                    playerBadgeInventoryRepository,
                    marketRepository
            );

            if (!saved) {
                plugin.getLogger().severe("SQLite migration data could not be saved to target database.");
                return false;
            }

            plugin.getLogger().info("SQLite -> target database migration completed.");
            return true;
        } catch (RuntimeException e) {
            plugin.getLogger().log(Level.SEVERE, "SQLite -> target database migration failed.", e);
            return false;
        } finally {
            sourceDatabaseService.close();
        }
    }
}
