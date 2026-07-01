package com.nyarpee.storage;

import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnectionProvider {

    private final JavaPlugin plugin;
    private final DatabaseConfig config;
    private final String fixedSqliteFileName;

    public DatabaseConnectionProvider(
            JavaPlugin plugin,
            DatabaseConfig config
    ) {
        this.plugin = plugin;
        this.config = config;
        this.fixedSqliteFileName = null;
    }

    public DatabaseConnectionProvider(
            JavaPlugin plugin,
            String fixedSqliteFileName
    ) {
        this.plugin = plugin;
        this.config = null;
        this.fixedSqliteFileName = fixedSqliteFileName;
    }

    public Connection open() throws ClassNotFoundException, SQLException {
        if (fixedSqliteFileName != null) {
            return openSqliteConnection(fixedSqliteFileName);
        }

        if (config.isPostgres()) {
            return openPostgresConnection();
        }

        return openSqliteConnection(config.getSqliteFileName());
    }

    private Connection openSqliteConnection(String fileName) throws ClassNotFoundException, SQLException {
        Class.forName("org.sqlite.JDBC");

        return DriverManager.getConnection(
                "jdbc:sqlite:" + plugin.getDataFolder().toPath().resolve(fileName)
        );
    }

    private Connection openPostgresConnection() throws ClassNotFoundException, SQLException {
        Class.forName("org.postgresql.Driver");

        String url = "jdbc:postgresql://"
                + config.getPostgresHost()
                + ":"
                + config.getPostgresPort()
                + "/"
                + config.getPostgresDatabase()
                + "?ssl="
                + config.isPostgresSslEnabled();

        return DriverManager.getConnection(
                url,
                config.getPostgresUsername(),
                config.getPostgresPassword()
        );
    }
}
