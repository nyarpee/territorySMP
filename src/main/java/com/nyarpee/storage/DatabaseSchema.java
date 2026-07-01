package com.nyarpee.storage;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSchema {

    private final Connection connection;

    public DatabaseSchema(Connection connection) {
        this.connection = connection;
    }

    public void createTables() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS teams (team_id TEXT PRIMARY KEY, owner_id TEXT NOT NULL, name TEXT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS team_members (team_id TEXT NOT NULL, player_id TEXT NOT NULL, role TEXT NOT NULL, PRIMARY KEY(team_id, player_id))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS gold_accounts (player_id TEXT PRIMARY KEY, balance DOUBLE PRECISION NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS player_profiles (player_id TEXT PRIMARY KEY, name TEXT NOT NULL, kills INTEGER NOT NULL, deaths INTEGER NOT NULL, first_join_ms BIGINT NOT NULL, last_join_ms BIGINT NOT NULL, play_time_ms BIGINT NOT NULL, tutorial_hidden INTEGER NOT NULL DEFAULT 0, starter_gold_claimed INTEGER NOT NULL DEFAULT 0, starter_shop_purchases INTEGER NOT NULL DEFAULT 0)");
            addColumnIfMissing(
                    statement,
                    "ALTER TABLE player_profiles ADD COLUMN tutorial_hidden INTEGER NOT NULL DEFAULT 0"
            );
            addColumnIfMissing(
                    statement,
                    "ALTER TABLE player_profiles ADD COLUMN starter_gold_claimed INTEGER NOT NULL DEFAULT 0"
            );
            addColumnIfMissing(
                    statement,
                    "ALTER TABLE player_profiles ADD COLUMN starter_shop_purchases INTEGER NOT NULL DEFAULT 0"
            );
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS badges (badge_id TEXT PRIMARY KEY, name TEXT NOT NULL, category TEXT NOT NULL, level INTEGER NOT NULL, state TEXT NOT NULL, remaining_ms BIGINT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS badge_effects (badge_id TEXT NOT NULL, idx INTEGER NOT NULL, type TEXT NOT NULL, value DOUBLE PRECISION NOT NULL, target_name TEXT, PRIMARY KEY(badge_id, idx))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS territories (territory_key TEXT PRIMARY KEY, world_name TEXT NOT NULL, chunk_x INTEGER NOT NULL, chunk_z INTEGER NOT NULL, owner_team_id TEXT, land_owner_player_id TEXT, status TEXT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS territory_contributions (territory_key TEXT NOT NULL, idx INTEGER NOT NULL, player_id TEXT NOT NULL, player_name TEXT NOT NULL, team_id TEXT, value INTEGER NOT NULL, original_team_id TEXT, activated_ms BIGINT NOT NULL, PRIMARY KEY(territory_key, idx))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS territory_access (territory_key TEXT NOT NULL, access_type TEXT NOT NULL, player_id TEXT NOT NULL, PRIMARY KEY(territory_key, access_type, player_id))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS territory_badge_slots (territory_key TEXT NOT NULL, slot INTEGER NOT NULL, badge_id TEXT NOT NULL, PRIMARY KEY(territory_key, slot))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS player_badge_slots (player_id TEXT NOT NULL, slot INTEGER NOT NULL, badge_id TEXT NOT NULL, PRIMARY KEY(player_id, slot))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS market_listings (listing_id TEXT PRIMARY KEY, seller_id TEXT NOT NULL, seller_name TEXT NOT NULL, item_data TEXT NOT NULL, price DOUBLE PRECISION NOT NULL, created_ms BIGINT NOT NULL, expires_ms BIGINT NOT NULL, status TEXT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS ranking_events (event_id TEXT PRIMARY KEY, event_type TEXT NOT NULL, occurred_ms BIGINT NOT NULL, player_id TEXT NOT NULL, player_name TEXT NOT NULL, team_id TEXT, team_name TEXT, amount INTEGER NOT NULL, territory_key TEXT)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS player_ranking_snapshots (snapshot_id TEXT PRIMARY KEY, snapshot_ms BIGINT NOT NULL, player_id TEXT NOT NULL, player_name TEXT NOT NULL, team_id TEXT, team_name TEXT, territory_owned INTEGER NOT NULL, power_contributed INTEGER NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS team_ranking_snapshots (snapshot_id TEXT PRIMARY KEY, snapshot_ms BIGINT NOT NULL, team_id TEXT NOT NULL, team_name TEXT NOT NULL, territory_owned INTEGER NOT NULL, power_contributed INTEGER NOT NULL, member_count INTEGER NOT NULL)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_ranking_events_type_time ON ranking_events(event_type, occurred_ms)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_player_ranking_snapshots_time ON player_ranking_snapshots(snapshot_ms)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_team_ranking_snapshots_time ON team_ranking_snapshots(snapshot_ms)");
        }
    }

    private void addColumnIfMissing(
            Statement statement,
            String sql
    ) throws SQLException {
        try {
            statement.executeUpdate(sql);
        } catch (SQLException e) {
            String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();

            if (!message.contains("duplicate column")
                    && !message.contains("already exists")) {
                throw e;
            }
        }
    }
}
