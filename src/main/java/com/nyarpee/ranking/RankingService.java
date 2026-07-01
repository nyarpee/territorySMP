package com.nyarpee.ranking;

import com.nyarpee.player.PlayerProfile;
import com.nyarpee.player.PlayerProfileManager;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.territory.Territory;
import com.nyarpee.territory.TerritoryContribution;
import com.nyarpee.territory.TerritoryManager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class RankingService {

    private final JavaPlugin plugin;
    private final RankingRepository rankingRepository;
    private final TerritoryManager territoryManager;
    private final TeamManager teamManager;
    private final PlayerProfileManager playerProfileManager;

    public RankingService(
            JavaPlugin plugin,
            RankingRepository rankingRepository,
            TerritoryManager territoryManager,
            TeamManager teamManager,
            PlayerProfileManager playerProfileManager
    ) {
        this.plugin = plugin;
        this.rankingRepository = rankingRepository;
        this.territoryManager = territoryManager;
        this.teamManager = teamManager;
        this.playerProfileManager = playerProfileManager;
    }

    public void recordKill(Player player) {
        recordPlayerEvent("kill", player);
    }

    public void recordDeath(Player player) {
        recordPlayerEvent("death", player);
    }

    public void snapshotNow() {
        long now = System.currentTimeMillis();

        try {
            for (PlayerRankingSnapshot snapshot : buildPlayerSnapshots()) {
                rankingRepository.savePlayerSnapshot(now, snapshot);
            }

            for (TeamRankingSnapshot snapshot : buildTeamSnapshots()) {
                rankingRepository.saveTeamSnapshot(now, snapshot);
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Failed to save ranking snapshot.", e);
        }
    }

    public List<RankingEntry> getPlayerRanking(
            RankingPeriod period,
            RankingType type,
            int limit
    ) throws SQLException {
        if (type == RankingType.TERRITORY || type == RankingType.POWER) {
            snapshotNow();
        }

        return rankingRepository.getPlayerRanking(period, type, limit);
    }

    private void recordPlayerEvent(String eventType, Player player) {
        Team team = teamManager.getTeamByPlayer(player.getUniqueId());

        try {
            rankingRepository.recordEvent(
                    eventType,
                    System.currentTimeMillis(),
                    player.getUniqueId(),
                    player.getName(),
                    team == null ? null : team.getTeamId(),
                    team == null ? null : team.getName(),
                    1,
                    null
            );
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Failed to record ranking event: " + eventType, e);
        }
    }

    private Iterable<PlayerRankingSnapshot> buildPlayerSnapshots() {
        Map<UUID, PlayerRankingAccumulator> players = new HashMap<>();

        for (PlayerProfile profile : playerProfileManager.getProfiles()) {
            players.put(
                    profile.getPlayerId(),
                    new PlayerRankingAccumulator(
                            profile.getPlayerId(),
                            profile.getName()
                    )
            );
        }

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            players.computeIfAbsent(
                    onlinePlayer.getUniqueId(),
                    key -> new PlayerRankingAccumulator(key, onlinePlayer.getName())
            ).playerName = onlinePlayer.getName();
        }

        for (Territory territory : territoryManager.getTerritories()) {
            UUID landOwnerId = territory.getLandOwnerPlayerId();

            if (landOwnerId != null) {
                PlayerRankingAccumulator accumulator = players.computeIfAbsent(
                        landOwnerId,
                        key -> new PlayerRankingAccumulator(key, getPlayerName(key))
                );
                accumulator.territoryOwned++;
            }

            for (TerritoryContribution contribution : territory.getContributions()) {
                PlayerRankingAccumulator accumulator = players.computeIfAbsent(
                        contribution.getActivatedPlayerId(),
                        key -> new PlayerRankingAccumulator(key, contribution.getActivatedPlayerName())
                );
                accumulator.powerContributed += contribution.getValue();
            }
        }

        return players.values().stream()
                .map(accumulator -> {
                    Team team = teamManager.getTeamByPlayer(accumulator.playerId);
                    return new PlayerRankingSnapshot(
                            accumulator.playerId,
                            accumulator.playerName,
                            team == null ? null : team.getTeamId(),
                            team == null ? null : team.getName(),
                            accumulator.territoryOwned,
                            accumulator.powerContributed
                    );
                })
                .toList();
    }

    private Iterable<TeamRankingSnapshot> buildTeamSnapshots() {
        Map<UUID, TeamRankingAccumulator> teams = new HashMap<>();

        for (Team team : teamManager.getTeams().values()) {
            teams.put(
                    team.getTeamId(),
                    new TeamRankingAccumulator(
                            team.getTeamId(),
                            team.getName(),
                            team.getMembers().size()
                    )
            );
        }

        for (Territory territory : territoryManager.getTerritories()) {
            UUID ownerTeamId = territory.getOwnerTeamId();

            if (ownerTeamId != null) {
                Team team = teamManager.getTeam(ownerTeamId);
                TeamRankingAccumulator accumulator = teams.computeIfAbsent(
                        ownerTeamId,
                        key -> new TeamRankingAccumulator(
                                key,
                                team == null ? "Unknown Team" : team.getName(),
                                team == null ? 0 : team.getMembers().size()
                        )
                );
                accumulator.territoryOwned++;
            }

            for (TerritoryContribution contribution : territory.getContributions()) {
                Team contributionTeam = teamManager.getTeamByPlayer(contribution.getActivatedPlayerId());

                if (contributionTeam == null) {
                    continue;
                }

                TeamRankingAccumulator accumulator = teams.computeIfAbsent(
                        contributionTeam.getTeamId(),
                        key -> new TeamRankingAccumulator(
                                key,
                                contributionTeam.getName(),
                                contributionTeam.getMembers().size()
                        )
                );
                accumulator.powerContributed += contribution.getValue();
            }
        }

        return teams.values().stream()
                .map(accumulator -> new TeamRankingSnapshot(
                        accumulator.teamId,
                        accumulator.teamName,
                        accumulator.territoryOwned,
                        accumulator.powerContributed,
                        accumulator.memberCount
                ))
                .toList();
    }

    private String getPlayerName(UUID playerId) {
        PlayerProfile profile = playerProfileManager.getProfile(playerId);

        if (profile != null) {
            return profile.getName();
        }

        String name = Bukkit.getOfflinePlayer(playerId).getName();
        return name == null ? "Unknown Player" : name;
    }

    private static class PlayerRankingAccumulator {
        private final UUID playerId;
        private String playerName;
        private int territoryOwned;
        private int powerContributed;

        private PlayerRankingAccumulator(UUID playerId, String playerName) {
            this.playerId = playerId;
            this.playerName = playerName == null ? "Unknown Player" : playerName;
        }
    }

    private static class TeamRankingAccumulator {
        private final UUID teamId;
        private final String teamName;
        private final int memberCount;
        private int territoryOwned;
        private int powerContributed;

        private TeamRankingAccumulator(UUID teamId, String teamName, int memberCount) {
            this.teamId = teamId;
            this.teamName = teamName;
            this.memberCount = memberCount;
        }
    }
}
