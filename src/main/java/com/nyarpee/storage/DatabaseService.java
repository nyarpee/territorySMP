package com.nyarpee.storage;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeCategory;
import com.nyarpee.badge.BadgeEffect;
import com.nyarpee.badge.BadgeEffectType;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.badge.BadgeState;
import com.nyarpee.economy.GoldAccount;
import com.nyarpee.economy.GoldAccountManager;
import com.nyarpee.market.MarketListing;
import com.nyarpee.market.MarketListingStatus;
import com.nyarpee.market.MarketRepository;
import com.nyarpee.player.PlayerProfile;
import com.nyarpee.player.PlayerProfileManager;
import com.nyarpee.player.badge.PlayerBadgeInventory;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.team.TeamRole;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryContribution;
import com.nyarpee.territory.TerritoryManager;
import com.nyarpee.territory.badge.TerritoryBadgeInventory;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;

import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class DatabaseService {

    private final JavaPlugin plugin;
    private final DatabaseConfig config;
    private final DatabaseConnectionProvider connectionProvider;
    private final String databaseLabel;
    private Connection connection;

    public DatabaseService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.config = new DatabaseConfig(plugin);
        this.connectionProvider = new DatabaseConnectionProvider(plugin, config);
        this.databaseLabel = config.getType();
    }

    public DatabaseService(
            JavaPlugin plugin,
            DatabaseConnectionProvider connectionProvider,
            String databaseLabel
    ) {
        this.plugin = plugin;
        this.config = null;
        this.connectionProvider = connectionProvider;
        this.databaseLabel = databaseLabel;
    }

    public void open() {
        try {
            plugin.getDataFolder().mkdirs();
            connection = connectionProvider.open();
            new DatabaseSchema(connection).createTables();
            plugin.getLogger().info("Database connected: " + databaseLabel);
        } catch (ClassNotFoundException | SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to open database.", e);
        }
    }

    public void close() {
        if (connection == null) {
            return;
        }

        try {
            connection.close();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Failed to close database.", e);
        }
    }

    public boolean isOpen() {
        return connection != null;
    }

    public Connection getConnection() {
        return connection;
    }

    public boolean loadAll(
            TeamManager teamManager,
            TerritoryManager territoryManager,
            GoldAccountManager goldAccountManager,
            PlayerProfileManager playerProfileManager,
            BadgeManager badgeManager,
            TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository,
            PlayerBadgeInventoryRepository playerBadgeInventoryRepository,
            MarketRepository marketRepository
    ) {
        if (connection == null) {
            return false;
        }

        try {
            loadTeams(teamManager);
            loadGold(goldAccountManager);
            loadProfiles(playerProfileManager);
            loadBadges(badgeManager);
            loadTerritories(territoryManager);
            loadTerritoryBadgeInventories(territoryBadgeInventoryRepository);
            loadPlayerBadgeInventories(playerBadgeInventoryRepository);
            loadMarket(marketRepository);
            return true;
        } catch (SQLException | IOException | ClassNotFoundException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load database data.", e);
            return false;
        }
    }

    public boolean saveAll(
            TeamManager teamManager,
            TerritoryManager territoryManager,
            GoldAccountManager goldAccountManager,
            PlayerProfileManager playerProfileManager,
            BadgeManager badgeManager,
            TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository,
            PlayerBadgeInventoryRepository playerBadgeInventoryRepository,
            MarketRepository marketRepository
    ) {
        if (connection == null) {
            return false;
        }

        try {
            connection.setAutoCommit(false);
            clearTables();
            saveTeams(teamManager);
            saveGold(goldAccountManager);
            saveProfiles(playerProfileManager);
            saveBadges(badgeManager);
            saveTerritories(territoryManager);
            saveTerritoryBadgeInventories(territoryBadgeInventoryRepository);
            savePlayerBadgeInventories(playerBadgeInventoryRepository);
            saveMarket(marketRepository);
            connection.commit();
            return true;
        } catch (SQLException | IOException e) {
            rollbackQuietly();
            plugin.getLogger().log(Level.SEVERE, "Failed to save database data.", e);
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    private void clearTables() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM team_members");
            statement.executeUpdate("DELETE FROM teams");
            statement.executeUpdate("DELETE FROM gold_accounts");
            statement.executeUpdate("DELETE FROM player_profiles");
            statement.executeUpdate("DELETE FROM badge_effects");
            statement.executeUpdate("DELETE FROM badges");
            statement.executeUpdate("DELETE FROM territory_contributions");
            statement.executeUpdate("DELETE FROM territory_access");
            statement.executeUpdate("DELETE FROM territories");
            statement.executeUpdate("DELETE FROM territory_badge_slots");
            statement.executeUpdate("DELETE FROM player_badge_slots");
            statement.executeUpdate("DELETE FROM market_listings");
        }
    }

    private void saveTeams(TeamManager teamManager) throws SQLException {
        try (PreparedStatement teamStatement = connection.prepareStatement("INSERT INTO teams VALUES (?, ?, ?)");
             PreparedStatement memberStatement = connection.prepareStatement("INSERT INTO team_members VALUES (?, ?, ?)")) {
            for (Team team : teamManager.getTeams().values()) {
                teamStatement.setString(1, team.getTeamId().toString());
                teamStatement.setString(2, team.getOwner().toString());
                teamStatement.setString(3, team.getName());
                teamStatement.addBatch();

                for (Map.Entry<UUID, TeamRole> entry : team.getMemberRoles().entrySet()) {
                    memberStatement.setString(1, team.getTeamId().toString());
                    memberStatement.setString(2, entry.getKey().toString());
                    memberStatement.setString(3, entry.getValue().name());
                    memberStatement.addBatch();
                }
            }
            teamStatement.executeBatch();
            memberStatement.executeBatch();
        }
    }

    private void loadTeams(TeamManager teamManager) throws SQLException {
        teamManager.clearPersistentData();
        try (Statement statement = connection.createStatement();
             ResultSet teams = statement.executeQuery("SELECT * FROM teams")) {
            while (teams.next()) {
                Team team = new Team(
                        UUID.fromString(teams.getString("team_id")),
                        UUID.fromString(teams.getString("owner_id")),
                        teams.getString("name")
                );

                try (PreparedStatement memberStatement = connection.prepareStatement("SELECT * FROM team_members WHERE team_id = ?")) {
                    memberStatement.setString(1, team.getTeamId().toString());
                    try (ResultSet members = memberStatement.executeQuery()) {
                        while (members.next()) {
                            team.addMember(
                                    UUID.fromString(members.getString("player_id")),
                                    TeamRole.valueOf(members.getString("role"))
                            );
                        }
                    }
                }

                teamManager.loadTeam(team);
            }
        }
    }

    private void saveGold(GoldAccountManager manager) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO gold_accounts VALUES (?, ?)")) {
            for (GoldAccount account : manager.getAccounts().values()) {
                statement.setString(1, account.getPlayerId().toString());
                statement.setDouble(2, account.getBalance());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void loadGold(GoldAccountManager manager) throws SQLException {
        manager.clearPersistentData();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM gold_accounts")) {
            while (resultSet.next()) {
                manager.loadAccount(new GoldAccount(
                        UUID.fromString(resultSet.getString("player_id")),
                        resultSet.getDouble("balance")
                ));
            }
        }
    }

    private void saveProfiles(PlayerProfileManager manager) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO player_profiles (player_id, name, kills, deaths, first_join_ms, last_join_ms, play_time_ms, tutorial_hidden, starter_gold_claimed, starter_shop_purchases) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
        )) {
            for (PlayerProfile profile : manager.getProfiles()) {
                statement.setString(1, profile.getPlayerId().toString());
                statement.setString(2, profile.getName());
                statement.setInt(3, profile.getKills());
                statement.setInt(4, profile.getDeaths());
                statement.setLong(5, profile.getFirstJoinTimeMillis());
                statement.setLong(6, profile.getLastJoinTimeMillis());
                statement.setLong(7, profile.getPlayTimeMillis());
                statement.setInt(8, profile.isTutorialMessagesHidden() ? 1 : 0);
                statement.setInt(9, profile.isStarterGoldClaimed() ? 1 : 0);
                statement.setInt(10, profile.getStarterShopPurchases());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void loadProfiles(PlayerProfileManager manager) throws SQLException {
        manager.clearPersistentData();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM player_profiles")) {
            while (resultSet.next()) {
                manager.loadProfile(new PlayerProfile(
                        UUID.fromString(resultSet.getString("player_id")),
                        resultSet.getString("name"),
                        resultSet.getInt("kills"),
                        resultSet.getInt("deaths"),
                        resultSet.getLong("first_join_ms"),
                        resultSet.getLong("last_join_ms"),
                        resultSet.getLong("play_time_ms"),
                        resultSet.getInt("tutorial_hidden") != 0,
                        resultSet.getInt("starter_gold_claimed") != 0,
                        resultSet.getInt("starter_shop_purchases")
                ));
            }
        }
    }

    private void saveBadges(BadgeManager manager) throws SQLException {
        try (PreparedStatement badgeStatement = connection.prepareStatement("INSERT INTO badges VALUES (?, ?, ?, ?, ?, ?)");
             PreparedStatement effectStatement = connection.prepareStatement("INSERT INTO badge_effects VALUES (?, ?, ?, ?, ?)")) {
            for (Badge badge : manager.getBadges()) {
                badgeStatement.setString(1, badge.getBadgeId().toString());
                badgeStatement.setString(2, badge.getName());
                badgeStatement.setString(3, badge.getCategory().name());
                badgeStatement.setInt(4, badge.getLevel());
                badgeStatement.setString(5, badge.getState().name());
                badgeStatement.setLong(6, badge.getRemainingMillis());
                badgeStatement.addBatch();

                for (int i = 0; i < badge.getEffects().size(); i++) {
                    BadgeEffect effect = badge.getEffects().get(i);
                    effectStatement.setString(1, badge.getBadgeId().toString());
                    effectStatement.setInt(2, i);
                    effectStatement.setString(3, effect.getType().name());
                    effectStatement.setDouble(4, effect.getValue());
                    effectStatement.setString(5, effect.getTargetName());
                    effectStatement.addBatch();
                }
            }
            badgeStatement.executeBatch();
            effectStatement.executeBatch();
        }
    }

    private void loadBadges(BadgeManager manager) throws SQLException {
        manager.clearPersistentData();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM badges")) {
            while (resultSet.next()) {
                UUID badgeId = UUID.fromString(resultSet.getString("badge_id"));
                Badge badge = new Badge(
                        badgeId,
                        resultSet.getString("name"),
                        BadgeCategory.valueOf(resultSet.getString("category")),
                        resultSet.getInt("level"),
                        resultSet.getLong("remaining_ms"),
                        BadgeState.valueOf(resultSet.getString("state"))
                );

                try (PreparedStatement effectStatement = connection.prepareStatement("SELECT * FROM badge_effects WHERE badge_id = ? ORDER BY idx")) {
                    effectStatement.setString(1, badgeId.toString());
                    try (ResultSet effects = effectStatement.executeQuery()) {
                        while (effects.next()) {
                            badge.addEffect(new BadgeEffect(
                                    BadgeEffectType.valueOf(effects.getString("type")),
                                    effects.getDouble("value"),
                                    effects.getString("target_name")
                            ));
                        }
                    }
                }

                manager.register(badge);
            }
        }
    }

    private void saveTerritories(TerritoryManager manager) throws SQLException {
        try (PreparedStatement territoryStatement = connection.prepareStatement("INSERT INTO territories VALUES (?, ?, ?, ?, ?, ?, ?)");
             PreparedStatement contributionStatement = connection.prepareStatement("INSERT INTO territory_contributions VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
             PreparedStatement accessStatement = connection.prepareStatement("INSERT INTO territory_access VALUES (?, ?, ?)")) {
            for (Territory territory : manager.getTerritories()) {
                territoryStatement.setString(1, territory.getKey());
                territoryStatement.setString(2, territory.getWorldName());
                territoryStatement.setInt(3, territory.getChunkX());
                territoryStatement.setInt(4, territory.getChunkZ());
                territoryStatement.setString(5, uuidToString(territory.getOwnerTeamId()));
                territoryStatement.setString(6, uuidToString(territory.getLandOwnerPlayerId()));
                territoryStatement.setString(7, territory.getStatus().name());
                territoryStatement.addBatch();

                for (int i = 0; i < territory.getContributions().size(); i++) {
                    TerritoryContribution contribution = territory.getContributions().get(i);
                    contributionStatement.setString(1, territory.getKey());
                    contributionStatement.setInt(2, i);
                    contributionStatement.setString(3, contribution.getActivatedPlayerId().toString());
                    contributionStatement.setString(4, contribution.getActivatedPlayerName());
                    contributionStatement.setString(5, uuidToString(contribution.getActivatedTeamId()));
                    contributionStatement.setInt(6, contribution.getValue());
                    contributionStatement.setString(7, uuidToString(contribution.getFlagOriginalTeamId()));
                    contributionStatement.setLong(8, contribution.getActivatedTimeMillis());
                    contributionStatement.addBatch();
                }

                addAccessBatch(accessStatement, territory.getKey(), "all", territory.getAllAccessPlayerIds());
                addAccessBatch(accessStatement, territory.getKey(), "chest", territory.getChestAccessPlayerIds());
                addAccessBatch(accessStatement, territory.getKey(), "place", territory.getPlaceAccessPlayerIds());
                addAccessBatch(accessStatement, territory.getKey(), "break", territory.getBreakAccessPlayerIds());
                addAccessBatch(accessStatement, territory.getKey(), "tnt", territory.getTntAccessPlayerIds());
                addAccessBatch(accessStatement, territory.getKey(), "badge", territory.getBadgeAccessPlayerIds());
            }
            territoryStatement.executeBatch();
            contributionStatement.executeBatch();
            accessStatement.executeBatch();
        }
    }

    private void loadTerritories(TerritoryManager manager) throws SQLException {
        manager.clearPersistentData();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM territories")) {
            while (resultSet.next()) {
                Territory territory = new Territory(
                        resultSet.getString("world_name"),
                        resultSet.getInt("chunk_x"),
                        resultSet.getInt("chunk_z"),
                        stringToUuid(resultSet.getString("owner_team_id")),
                        stringToUuid(resultSet.getString("land_owner_player_id"))
                );
                territory.setStatus(com.nyarpee.territory.TerritoryStatus.OWNED);
                loadTerritoryChildren(territory);
                manager.loadTerritory(territory);
            }
        }
    }

    private void loadTerritoryChildren(Territory territory) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM territory_contributions WHERE territory_key = ? ORDER BY idx")) {
            statement.setString(1, territory.getKey());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    territory.addLoadedContribution(new TerritoryContribution(
                            UUID.fromString(resultSet.getString("player_id")),
                            resultSet.getString("player_name"),
                            stringToUuid(resultSet.getString("team_id")),
                            resultSet.getInt("value"),
                            stringToUuid(resultSet.getString("original_team_id")),
                            resultSet.getLong("activated_ms")
                    ));
                }
            }
        }

        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM territory_access WHERE territory_key = ?")) {
            statement.setString(1, territory.getKey());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    territory.addLoadedAccess(
                            resultSet.getString("access_type"),
                            UUID.fromString(resultSet.getString("player_id"))
                    );
                }
            }
        }
    }

    private void saveTerritoryBadgeInventories(TerritoryBadgeInventoryRepository repository) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO territory_badge_slots VALUES (?, ?, ?)")) {
            for (TerritoryBadgeInventory inventory : repository.findAll()) {
                for (Map.Entry<Integer, UUID> entry : inventory.getBadgeSlots().entrySet()) {
                    statement.setString(1, inventory.getTerritoryKey());
                    statement.setInt(2, entry.getKey());
                    statement.setString(3, entry.getValue().toString());
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }
    }

    private void loadTerritoryBadgeInventories(TerritoryBadgeInventoryRepository repository) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM territory_badge_slots")) {
            while (resultSet.next()) {
                TerritoryBadgeInventory inventory = repository.getOrCreate(resultSet.getString("territory_key"));
                inventory.setBadge(resultSet.getInt("slot"), UUID.fromString(resultSet.getString("badge_id")));
                repository.save(inventory);
            }
        }
    }

    private void savePlayerBadgeInventories(PlayerBadgeInventoryRepository repository) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO player_badge_slots VALUES (?, ?, ?)")) {
            for (PlayerBadgeInventory inventory : repository.findAll()) {
                for (Map.Entry<Integer, UUID> entry : inventory.getBadgeSlots().entrySet()) {
                    statement.setString(1, inventory.getPlayerId().toString());
                    statement.setInt(2, entry.getKey());
                    statement.setString(3, entry.getValue().toString());
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }
    }

    private void loadPlayerBadgeInventories(PlayerBadgeInventoryRepository repository) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM player_badge_slots")) {
            while (resultSet.next()) {
                PlayerBadgeInventory inventory = repository.getOrCreate(UUID.fromString(resultSet.getString("player_id")));
                inventory.setBadge(resultSet.getInt("slot"), UUID.fromString(resultSet.getString("badge_id")));
                repository.save(inventory);
            }
        }
    }

    private void saveMarket(MarketRepository repository) throws SQLException, IOException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO market_listings VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (MarketListing listing : repository.findAll()) {
                statement.setString(1, listing.getListingId().toString());
                statement.setString(2, listing.getSellerId().toString());
                statement.setString(3, listing.getSellerName());
                statement.setString(4, itemToBase64(listing.getItem()));
                statement.setDouble(5, listing.getPrice());
                statement.setLong(6, listing.getCreatedAtMillis());
                statement.setLong(7, listing.getExpiresAtMillis());
                statement.setString(8, listing.getStatus().name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void loadMarket(MarketRepository repository) throws SQLException, IOException, ClassNotFoundException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM market_listings")) {
            while (resultSet.next()) {
                repository.save(new MarketListing(
                        UUID.fromString(resultSet.getString("listing_id")),
                        UUID.fromString(resultSet.getString("seller_id")),
                        resultSet.getString("seller_name"),
                        itemFromBase64(resultSet.getString("item_data")),
                        resultSet.getDouble("price"),
                        resultSet.getLong("created_ms"),
                        resultSet.getLong("expires_ms"),
                        MarketListingStatus.valueOf(resultSet.getString("status"))
                ));
            }
        }
    }

    private void addAccessBatch(
            PreparedStatement statement,
            String territoryKey,
            String type,
            Iterable<UUID> playerIds
    ) throws SQLException {
        for (UUID playerId : playerIds) {
            statement.setString(1, territoryKey);
            statement.setString(2, type);
            statement.setString(3, playerId.toString());
            statement.addBatch();
        }
    }

    private String itemToBase64(ItemStack item) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try (BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {
            dataOutput.writeObject(item);
        }
        return Base64.getEncoder().encodeToString(outputStream.toByteArray());
    }

    private ItemStack itemFromBase64(String data) throws IOException, ClassNotFoundException {
        byte[] bytes = Base64.getDecoder().decode(data);
        try (BukkitObjectInputStream dataInput = new BukkitObjectInputStream(new ByteArrayInputStream(bytes))) {
            return (ItemStack) dataInput.readObject();
        }
    }

    private String uuidToString(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }

    private UUID stringToUuid(String raw) {
        return raw == null ? null : UUID.fromString(raw);
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }
}
