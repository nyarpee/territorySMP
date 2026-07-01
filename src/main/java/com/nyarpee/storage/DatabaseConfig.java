package com.nyarpee.storage;

import org.bukkit.plugin.java.JavaPlugin;

public class DatabaseConfig {

    private final JavaPlugin plugin;

    public DatabaseConfig(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public String getType() {
        return plugin.getConfig()
                .getString("database.type", "sqlite")
                .trim()
                .toLowerCase();
    }

    public boolean isPostgres() {
        String type = getType();
        return type.equals("postgresql")
                || type.equals("postgres")
                || type.equals("postgre");
    }

    public String getSqliteFileName() {
        return plugin.getConfig().getString(
                "database.sqlite.file",
                "territory.db"
        );
    }

    public String getPostgresHost() {
        return plugin.getConfig().getString("database.postgresql.host", "localhost");
    }

    public int getPostgresPort() {
        return plugin.getConfig().getInt("database.postgresql.port", 5432);
    }

    public String getPostgresDatabase() {
        return plugin.getConfig().getString("database.postgresql.database", "territory");
    }

    public String getPostgresUsername() {
        return plugin.getConfig().getString("database.postgresql.username", "territory_user");
    }

    public String getPostgresPassword() {
        return plugin.getConfig().getString("database.postgresql.password", "change_me");
    }

    public boolean isPostgresSslEnabled() {
        return plugin.getConfig().getBoolean("database.postgresql.ssl", false);
    }
}
