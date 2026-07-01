package com.nyarpee;


import com.nyarpee.flag.FlagListener;
import com.nyarpee.flag.FlagItemFactory;
import com.nyarpee.invasion.InvasionService;
import com.nyarpee.invasion.InvasionFlagManager;
import com.nyarpee.protection.TerritoryEffectService;
import com.nyarpee.protection.TerritoryProtectionListener;
import com.nyarpee.team.Team;
import com.nyarpee.team.TeamManager;
import com.nyarpee.team.TeamRole;
import com.nyarpee.territory.TerritoryManager;
import com.nyarpee.territory.TerritoryRenderer;
import com.nyarpee.command.TeamCommand;
import com.nyarpee.command.TerritoryCommand;
import com.nyarpee.command.GoldCommand;
import com.nyarpee.command.FlagCommand;
import com.nyarpee.command.RandomSpawnCommand;
import com.nyarpee.player.PlayerProfileManager;
import com.nyarpee.player.PlayerProfileListener;
import com.nyarpee.player.RandomSpawnService;
import com.nyarpee.economy.GoldAccountManager;
import com.nyarpee.economy.GoldTransactionService;
import com.nyarpee.ui.PlayerSidebarService;
import com.nyarpee.protection.MiningFatigueService;
import com.nyarpee.chat.TeamChatService;
import com.nyarpee.chat.LocalChatListener;
import com.nyarpee.command.TeamChatCommand;
import com.nyarpee.notification.TeamNotificationService;
import com.nyarpee.invasion.InvasionCleanupListener;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.badge.BadgeItemFactory;
import com.nyarpee.badge.BadgeCommand;
import com.nyarpee.badge.BadgeTickService;
import com.nyarpee.ui.TerritoryBadgeMenu;
import com.nyarpee.ui.TerritoryBadgeMenuListener;
import com.nyarpee.badge.BadgeExpirationService;
import com.nyarpee.territory.badge.TerritoryBadgeInventoryRepository;
import com.nyarpee.territory.badge.MemoryTerritoryBadgeInventoryRepository;
import com.nyarpee.territory.TerritoryEffectSummaryService;
import com.nyarpee.market.MarketRepository;
import com.nyarpee.market.MemoryMarketRepository;
import com.nyarpee.market.MarketService;
import com.nyarpee.command.MarketCommand;
import com.nyarpee.market.ui.MarketMenu;
import com.nyarpee.market.ui.listener.MarketMenuListener;
import com.nyarpee.market.ui.MyMarketMenu;
import com.nyarpee.market.ui.MarketListingCreateMenu;
import com.nyarpee.market.ui.listener.MyMarketMenuListener;
import com.nyarpee.market.PendingMarketListingManager;
import com.nyarpee.market.ui.listener.MarketListingCreateMenuListener;
import com.nyarpee.market.MarketInputService;
import com.nyarpee.input.VirtualSignInputService;
import com.nyarpee.badge.BadgeGenerator;
import com.nyarpee.badge.BadgeLossListener;
import com.nyarpee.badge.CropBadgeDropListener;
import com.nyarpee.badge.MobBadgeDropListener;
import com.nyarpee.protection.TerritoryBadgeEffectCalculator;
import com.nyarpee.protection.TerritoryActionEffectListener;
import com.nyarpee.protection.effect.SpeedEffect;
import com.nyarpee.protection.effect.MaxHealthEffect;
import com.nyarpee.player.stat.PlayerStatApplier;
import com.nyarpee.player.stat.PlayerStatCalculator;
import com.nyarpee.command.PlayerBadgeCommand;
import com.nyarpee.player.badge.MemoryPlayerBadgeInventoryRepository;
import com.nyarpee.player.badge.PlayerBadgeInventoryRepository;
import com.nyarpee.ui.player.PlayerBadgeMenu;
import com.nyarpee.ui.player.PlayerBadgeMenuListener;
import com.nyarpee.badge.BadgeItemRefreshListener;
import com.nyarpee.badge.BadgeDisplayService;
import com.nyarpee.protection.explosion.ExplosionOwnershipManager;
import com.nyarpee.protection.explosion.ExplosionPolicy;
import com.nyarpee.protection.explosion.ExplosionProtectionListener;
import com.nyarpee.storage.DatabaseService;
import com.nyarpee.storage.DatabaseMigrationService;
import com.nyarpee.ranking.RankingCommand;
import com.nyarpee.ranking.RankingRepository;
import com.nyarpee.ranking.RankingService;
import com.nyarpee.shop.ShopCommand;
import com.nyarpee.shop.ShopMenu;
import com.nyarpee.shop.ShopMenuListener;
import com.nyarpee.shop.ShopService;
import com.nyarpee.tutorial.TutorialCommand;
import com.nyarpee.tutorial.TutorialMessageService;


import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class TerritoryPlugin extends JavaPlugin {

    private final Set<UUID> territoryModePlayers = new HashSet<>();

    private TerritoryManager territoryManager;
    private TerritoryRenderer territoryRenderer;
    private TeamManager teamManager;
    private TerritoryEffectService territoryEffectService;
    private InvasionService invasionService;
    private PlayerProfileManager playerProfileManager;
    private GoldAccountManager goldAccountManager;
    private GoldTransactionService goldTransactionService;
    private PlayerSidebarService playerSidebarService;
    private FlagItemFactory flagItemFactory;
    private InvasionFlagManager invasionFlagManager;
    private MiningFatigueService miningFatigueService;
    private TeamChatService teamChatService;
    private TeamNotificationService teamNotificationService;
    private BadgeManager badgeManager;
    private BadgeItemFactory badgeItemFactory;
    private TerritoryBadgeMenu territoryBadgeMenu;
    private BadgeTickService badgeTickService;
    private BadgeExpirationService badgeExpirationService;
    private TerritoryBadgeInventoryRepository territoryBadgeInventoryRepository;
    private TerritoryEffectSummaryService territoryEffectSummaryService;
    private MarketRepository marketRepository;
    private MarketService marketService;
    private MarketMenu marketMenu;
    private MyMarketMenu myMarketMenu;
    private MarketListingCreateMenu marketListingCreateMenu;
    private PendingMarketListingManager pendingMarketListingManager;
    private VirtualSignInputService virtualSignInputService;
    private MarketInputService marketInputService;
    private BadgeGenerator badgeGenerator;
    private TerritoryBadgeEffectCalculator territoryBadgeEffectCalculator;
    private SpeedEffect speedEffect;
    private MaxHealthEffect maxHealthEffect;
    private PlayerStatCalculator playerStatCalculator;
    private PlayerStatApplier playerStatApplier;
    private PlayerBadgeInventoryRepository playerBadgeInventoryRepository;
    private PlayerBadgeMenu playerBadgeMenu;
    private BadgeDisplayService badgeDisplayService;
    private ExplosionOwnershipManager explosionOwnershipManager;
    private ExplosionPolicy explosionPolicy;
    private DatabaseService databaseService;
    private ShopService shopService;
    private ShopMenu shopMenu;
    private TutorialMessageService tutorialMessageService;
    private RankingService rankingService;
    private RandomSpawnService initialSpawnService;
    private RandomSpawnService deathSpawnService;
    private RandomSpawnService commandRandomSpawnService;
    private boolean databaseLoaded;
    
    
    @Override
    public void onEnable() {
        saveDefaultConfig();

        territoryManager = new TerritoryManager();
        teamManager = new TeamManager();
        playerProfileManager = new PlayerProfileManager();
        goldAccountManager = new GoldAccountManager();
        goldTransactionService = new GoldTransactionService(goldAccountManager);
        initialSpawnService = new RandomSpawnService(1000);
        deathSpawnService = new RandomSpawnService(1000);
        commandRandomSpawnService = new RandomSpawnService(5000);
        flagItemFactory = new FlagItemFactory(this);
        invasionFlagManager = new InvasionFlagManager();
        miningFatigueService = new MiningFatigueService();
        teamChatService = new TeamChatService(teamManager);
        teamNotificationService = new TeamNotificationService(teamManager);
        badgeManager = new BadgeManager();
        badgeItemFactory = new BadgeItemFactory(this);
        territoryBadgeInventoryRepository =
        new MemoryTerritoryBadgeInventoryRepository();
        marketRepository = new MemoryMarketRepository();

        explosionOwnershipManager = new ExplosionOwnershipManager();

        explosionPolicy =
                new ExplosionPolicy(territoryManager);

        marketService = new MarketService(
                marketRepository,
                goldAccountManager
        );

        badgeDisplayService =
        new BadgeDisplayService(
                badgeManager,
                badgeItemFactory
        );
        marketMenu = new MarketMenu(badgeDisplayService);
        myMarketMenu = new MyMarketMenu(
                marketService,
                badgeDisplayService
        );
        marketListingCreateMenu = new MarketListingCreateMenu();
        pendingMarketListingManager = new PendingMarketListingManager();

        badgeExpirationService = new BadgeExpirationService(badgeManager);

        virtualSignInputService = new VirtualSignInputService(this);
        marketInputService = new MarketInputService(
                this,
                virtualSignInputService,
                pendingMarketListingManager,
                marketService,
                marketListingCreateMenu,
                marketMenu
        );

        Bukkit.getPluginManager().registerEvents(
                virtualSignInputService,
                this
        );

        Bukkit.getPluginManager().registerEvents(
                marketInputService,
                this
        );

        territoryBadgeEffectCalculator =
        new TerritoryBadgeEffectCalculator(
                badgeManager,
                territoryBadgeInventoryRepository
        );

        territoryEffectSummaryService =
        new TerritoryEffectSummaryService(
                badgeManager,
                territoryBadgeInventoryRepository
        );


        territoryBadgeMenu = new TerritoryBadgeMenu(
                badgeManager,
                badgeItemFactory,
                territoryBadgeInventoryRepository,
                badgeDisplayService
        );

        
        
        Bukkit.getPluginManager().registerEvents(
                new BadgeItemRefreshListener(
                        badgeDisplayService
                ),
                this
        );
        
        playerBadgeInventoryRepository =
        new MemoryPlayerBadgeInventoryRepository();

        databaseService = new DatabaseService(this);
        databaseService.open();

        if (!runStartupDatabaseMigrationIfEnabled()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        databaseLoaded = databaseService.loadAll(
                teamManager,
                territoryManager,
                goldAccountManager,
                playerProfileManager,
                badgeManager,
                territoryBadgeInventoryRepository,
                playerBadgeInventoryRepository,
                marketRepository
        );

        if (!databaseLoaded) {
            getLogger().severe("Database load failed. TerritoryPlugin will be disabled to avoid overwriting data.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        rankingService = new RankingService(
                this,
                new RankingRepository(databaseService.getConnection()),
                territoryManager,
                teamManager,
                playerProfileManager
        );

        Bukkit.getPluginManager().registerEvents(
                new TerritoryActionEffectListener(
                        territoryManager,
                        teamManager,
                        territoryBadgeEffectCalculator,
                        badgeManager,
                        playerBadgeInventoryRepository
                ),
                this
        );

        playerBadgeMenu = new PlayerBadgeMenu(
                badgeManager,
                badgeItemFactory,
                playerBadgeInventoryRepository,
                badgeDisplayService
        );

        badgeTickService = new BadgeTickService(
                badgeManager
        );

       

        badgeGenerator = new BadgeGenerator();
        tutorialMessageService =
        new TutorialMessageService(
                this,
                playerProfileManager
        );
        shopService = new ShopService(
                badgeGenerator,
                badgeManager,
                badgeItemFactory,
                goldTransactionService,
                tutorialMessageService,
                playerProfileManager
        );
        shopMenu = new ShopMenu();

        speedEffect = new SpeedEffect(this);
        maxHealthEffect = new MaxHealthEffect(this);

        playerStatCalculator = new PlayerStatCalculator(
                territoryManager,
                territoryBadgeEffectCalculator,
                teamManager,
                badgeManager,
                playerBadgeInventoryRepository
        );

        playerStatApplier = new PlayerStatApplier(
                speedEffect,
                maxHealthEffect
        );

        territoryEffectService =
        new TerritoryEffectService(
                territoryManager,
                teamManager,
                playerStatCalculator,
                playerStatApplier
        );


        Bukkit.getPluginManager().registerEvents(
                new PlayerBadgeMenuListener(
                        badgeManager,
                        badgeItemFactory,
                        playerBadgeInventoryRepository,
                        playerStatCalculator,
                        playerStatApplier
                ),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new BadgeLossListener(
                        badgeManager,
                        badgeItemFactory,
                        playerBadgeInventoryRepository
                ),
                this
        );

        getCommand("badges").setExecutor(
                new PlayerBadgeCommand(playerBadgeMenu)
        );

        

        Bukkit.getPluginManager().registerEvents(
                new MobBadgeDropListener(
                        badgeGenerator,
                        badgeManager,
                        badgeItemFactory
                ),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new CropBadgeDropListener(
                        badgeGenerator,
                        badgeManager,
                        badgeItemFactory
                ),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new ShopMenuListener(
                        shopService,
                        shopMenu
                ),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new LocalChatListener(),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new InvasionCleanupListener(invasionFlagManager),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new ExplosionProtectionListener(
                        explosionOwnershipManager,
                        explosionPolicy,
                        teamManager,
                        territoryManager
                ),
                this
        );

        invasionService = new InvasionService(
                territoryManager,
                invasionFlagManager,
                teamNotificationService,
                teamManager,
                badgeManager,
                badgeItemFactory,
                territoryBadgeInventoryRepository
        );

        territoryRenderer = new TerritoryRenderer(
                territoryManager,
                teamManager,
                invasionFlagManager
        );
       
        
        playerSidebarService = new PlayerSidebarService(
                playerProfileManager,
                goldAccountManager,
                teamManager,
                territoryManager,
                playerStatCalculator,
                playerBadgeInventoryRepository,
                territoryBadgeInventoryRepository
        );



        Bukkit.getPluginManager().registerEvents(
                new MyMarketMenuListener(
                        marketService,
                        myMarketMenu,
                        marketMenu,
                        marketListingCreateMenu
                ),
                this
        );



        Bukkit.getPluginManager().registerEvents(
                new MarketListingCreateMenuListener(
                        pendingMarketListingManager,
                        marketInputService,
                        myMarketMenu
                ),
                this
        );


        Bukkit.getPluginManager().registerEvents(
                new MarketMenuListener(
                        marketService,
                        marketMenu,
                        myMarketMenu,
                        marketInputService
                ),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new PlayerProfileListener(
                        this,
                        playerProfileManager,
                        tutorialMessageService,
                        rankingService,
                        initialSpawnService,
                        deathSpawnService,
                        goldTransactionService
                ),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new TerritoryProtectionListener(
                        territoryManager,
                        teamManager,
                        invasionFlagManager,
                        miningFatigueService
                ),
                this
        );


        

        Bukkit.getPluginManager().registerEvents(
                new FlagListener(
                        this,
                        territoryManager,
                        teamManager,
                        flagItemFactory,
                        invasionFlagManager,
                        teamNotificationService
                ),
                this
        );

        Bukkit.getPluginManager().registerEvents(
                new TerritoryBadgeMenuListener(
                        badgeManager,
                        badgeItemFactory,
                        territoryBadgeInventoryRepository
                ),
                this
        );

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (UUID uuid : territoryModePlayers) {
                Player player = Bukkit.getPlayer(uuid);

                if (player != null && player.isOnline()) {
                        territoryRenderer.showTerritoryBorders(player);
                        territoryRenderer.showCurrentChunkBorder(player);
                        territoryRenderer.showCurrentChunkInfo(player);
                        
                }
            }
        }, 0L, 20L);

        Bukkit.getScheduler().runTaskTimer(
                this,
                () -> territoryEffectService.applyAll(),
                20L,
                20L * 5L
        );

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            playerSidebarService.updateAll();
        }, 0L, 20L);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            invasionFlagManager.removeOrphanDisplays();
        }, 20L, 20L * 60L * 1L);

        Bukkit.getScheduler().runTaskTimer(
                this,
                () -> invasionService.tick(),
                20L,
                20L
        );

        Bukkit.getScheduler().runTaskTimer(
                this,
                () -> badgeExpirationService.tick(60_000L),
                20L * 60L,
                20L * 60L
        );

        Bukkit.getScheduler().runTaskTimer(
                this,
                () -> saveDatabase(),
                20L * 60L * 5L,
                20L * 60L * 5L
        );

        Bukkit.getScheduler().runTaskTimer(
                this,
                () -> shopService.tickLimitedOffers(),
                20L * 60L,
                20L * 60L
        );

        Bukkit.getScheduler().runTaskTimer(
                this,
                () -> rankingService.snapshotNow(),
                20L * 60L * 10L,
                20L * 60L * 10L
        );
        

        getCommand("territory").setExecutor(
                new TerritoryCommand(
                        territoryModePlayers,
                        territoryManager,
                        teamManager,
                        territoryBadgeMenu,
                        territoryEffectSummaryService,
                        badgeManager,
                        territoryBadgeInventoryRepository,
                        flagItemFactory
                )
        );

        getCommand("team").setExecutor(
                new TeamCommand(teamManager, territoryManager)
        );

        getCommand("gold").setExecutor(
                new GoldCommand(goldTransactionService)
        );

        getCommand("flag").setExecutor(
                new FlagCommand(teamManager, goldTransactionService, flagItemFactory)
        );

        getCommand("teamchat").setExecutor(
                new TeamChatCommand(teamChatService, goldTransactionService)
        );

        getCommand("badge").setExecutor(
                new BadgeCommand(
                        badgeManager,
                        badgeItemFactory,
                        badgeGenerator
                )
        );

        getCommand("market").setExecutor(
                new MarketCommand(
                        marketService,
                        marketMenu,
                        myMarketMenu
                )
        );

        getCommand("shop").setExecutor(
                new ShopCommand(
                        shopService,
                        shopMenu
                )
        );

        getCommand("tutorial").setExecutor(
                new TutorialCommand(
                        tutorialMessageService
                )
        );

        getCommand("ranking").setExecutor(
                new RankingCommand(
                        rankingService
                )
        );

        getCommand("randomspawn").setExecutor(
                new RandomSpawnCommand(
                        commandRandomSpawnService
                )
        );

        getLogger().info("TerritoryPlugin enabled!");
    }

    @Override
    public void onDisable() {
        saveDatabase();

        if (invasionFlagManager != null) {
            invasionFlagManager.removeAll();
        }

        if (databaseService != null) {
            databaseService.close();
        }

        getLogger().info("TerritoryPlugin disabled!");
    }

    private void saveDatabase() {
        if (databaseService == null) {
            return;
        }

        if (!databaseLoaded) {
            return;
        }

        playerProfileManager.flushSessions();

        if (rankingService != null) {
            rankingService.snapshotNow();
        }

        databaseService.saveAll(
                teamManager,
                territoryManager,
                goldAccountManager,
                playerProfileManager,
                badgeManager,
                territoryBadgeInventoryRepository,
                playerBadgeInventoryRepository,
                marketRepository
        );
    }

    private boolean runStartupDatabaseMigrationIfEnabled() {
        if (!getConfig().getBoolean("database.migration.import_sqlite_on_start", false)) {
            return true;
        }

        String databaseType = getConfig()
                .getString("database.type", "sqlite")
                .trim()
                .toLowerCase();

        if (!databaseType.equals("postgresql")
                && !databaseType.equals("postgres")
                && !databaseType.equals("postgre")) {
            getLogger().warning("SQLite import was requested, but database.type is not postgresql. Migration skipped.");
            return false;
        }

        String sqliteFileName = getConfig().getString(
                "database.migration.source_sqlite_file",
                "territory.db"
        );

        boolean migrated = new DatabaseMigrationService(this)
                .importSqliteToTarget(databaseService, sqliteFileName);

        if (!migrated) {
            getLogger().severe("SQLite import failed. database.migration.import_sqlite_on_start remains true.");
            return false;
        }

        getConfig().set("database.migration.import_sqlite_on_start", false);
        saveConfig();
        getLogger().info("Disabled database.migration.import_sqlite_on_start after successful migration.");
        return true;
    }




    
}
