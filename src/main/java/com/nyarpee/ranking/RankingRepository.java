package com.nyarpee.ranking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RankingRepository {

    private final Connection connection;

    public RankingRepository(Connection connection) {
        this.connection = connection;
    }

    public void recordEvent(
            String eventType,
            long occurredMillis,
            UUID playerId,
            String playerName,
            UUID teamId,
            String teamName,
            int amount,
            String territoryKey
    ) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO ranking_events VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
        )) {
            statement.setString(1, UUID.randomUUID().toString());
            statement.setString(2, eventType);
            statement.setLong(3, occurredMillis);
            statement.setString(4, playerId.toString());
            statement.setString(5, playerName);
            statement.setString(6, uuidToString(teamId));
            statement.setString(7, teamName);
            statement.setInt(8, amount);
            statement.setString(9, territoryKey);
            statement.executeUpdate();
        }
    }

    public void savePlayerSnapshot(
            long snapshotMillis,
            PlayerRankingSnapshot snapshot
    ) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO player_ranking_snapshots VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        )) {
            statement.setString(1, UUID.randomUUID().toString());
            statement.setLong(2, snapshotMillis);
            statement.setString(3, snapshot.getPlayerId().toString());
            statement.setString(4, snapshot.getPlayerName());
            statement.setString(5, uuidToString(snapshot.getTeamId()));
            statement.setString(6, snapshot.getTeamName());
            statement.setInt(7, snapshot.getTerritoryOwned());
            statement.setInt(8, snapshot.getPowerContributed());
            statement.executeUpdate();
        }
    }

    public void saveTeamSnapshot(
            long snapshotMillis,
            TeamRankingSnapshot snapshot
    ) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO team_ranking_snapshots VALUES (?, ?, ?, ?, ?, ?, ?)"
        )) {
            statement.setString(1, UUID.randomUUID().toString());
            statement.setLong(2, snapshotMillis);
            statement.setString(3, snapshot.getTeamId().toString());
            statement.setString(4, snapshot.getTeamName());
            statement.setInt(5, snapshot.getTerritoryOwned());
            statement.setInt(6, snapshot.getPowerContributed());
            statement.setInt(7, snapshot.getMemberCount());
            statement.executeUpdate();
        }
    }

    public List<RankingEntry> getPlayerRanking(
            RankingPeriod period,
            RankingType type,
            int limit
    ) throws SQLException {
        long startMillis = period.getStartMillis(System.currentTimeMillis());

        if (type == RankingType.KILL || type == RankingType.DEATH) {
            return getPlayerEventRanking(type.getCommandName(), startMillis, limit);
        }

        return getPlayerSnapshotRanking(type, startMillis, limit);
    }

    private List<RankingEntry> getPlayerEventRanking(
            String eventType,
            long startMillis,
            int limit
    ) throws SQLException {
        String sql = "SELECT player_id, MAX(player_name) AS player_name, SUM(amount) AS score "
                + "FROM ranking_events "
                + "WHERE event_type = ? AND occurred_ms >= ? "
                + "GROUP BY player_id "
                + "ORDER BY score DESC "
                + "LIMIT ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, eventType);
            statement.setLong(2, startMillis);
            statement.setInt(3, limit);
            return readEntries(statement);
        }
    }

    private List<RankingEntry> getPlayerSnapshotRanking(
            RankingType type,
            long startMillis,
            int limit
    ) throws SQLException {
        String scoreColumn = type == RankingType.TERRITORY
                ? "territory_owned"
                : "power_contributed";

        String sql = "SELECT player_id, MAX(player_name) AS player_name, MAX(" + scoreColumn + ") AS score "
                + "FROM player_ranking_snapshots "
                + "WHERE snapshot_ms >= ? AND " + scoreColumn + " > 0 "
                + "GROUP BY player_id "
                + "ORDER BY score DESC "
                + "LIMIT ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, startMillis);
            statement.setInt(2, limit);
            return readEntries(statement);
        }
    }

    private List<RankingEntry> readEntries(PreparedStatement statement) throws SQLException {
        List<RankingEntry> entries = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                entries.add(new RankingEntry(
                        UUID.fromString(resultSet.getString("player_id")),
                        resultSet.getString("player_name"),
                        resultSet.getInt("score")
                ));
            }
        }

        return entries;
    }

    private String uuidToString(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }
}
