package com.nyarpee.shop;

import com.nyarpee.badge.Badge;
import com.nyarpee.badge.BadgeEffectType;
import com.nyarpee.badge.BadgeGenerator;
import com.nyarpee.badge.BadgeItemFactory;
import com.nyarpee.badge.BadgeManager;
import com.nyarpee.badge.BadgeRarity;
import com.nyarpee.economy.GoldFormat;
import com.nyarpee.economy.GoldTransactionResult;
import com.nyarpee.economy.GoldTransactionService;
import com.nyarpee.player.PlayerProfile;
import com.nyarpee.player.PlayerProfileManager;
import com.nyarpee.tutorial.TutorialMessageService;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class ShopService {

    public static final long LIMITED_REFRESH_MILLIS = 2L * 60L * 60L * 1000L;
    public static final int STARTER_SHOP_LIMIT = 3;
    public static final double STARTER_SHOP_PRICE = 10.0;

    private static final List<Material> CROP_TARGETS = List.of(
            Material.WHEAT,
            Material.CARROTS,
            Material.POTATOES,
            Material.BEETROOTS,
            Material.NETHER_WART,
            Material.COCOA
    );

    private final BadgeGenerator badgeGenerator;
    private final BadgeManager badgeManager;
    private final BadgeItemFactory badgeItemFactory;
    private final GoldTransactionService goldTransactionService;
    private final TutorialMessageService tutorialMessageService;
    private final PlayerProfileManager playerProfileManager;
    private final Random random = new Random();

    private final List<ShopOffer> staticOffers = new ArrayList<>();
    private final List<ShopOffer> limitedOffers = new ArrayList<>();
    private long nextLimitedRefreshAtMillis;

    public ShopService(
            BadgeGenerator badgeGenerator,
            BadgeManager badgeManager,
            BadgeItemFactory badgeItemFactory,
            GoldTransactionService goldTransactionService,
            TutorialMessageService tutorialMessageService,
            PlayerProfileManager playerProfileManager
    ) {
        this.badgeGenerator = badgeGenerator;
        this.badgeManager = badgeManager;
        this.badgeItemFactory = badgeItemFactory;
        this.goldTransactionService = goldTransactionService;
        this.tutorialMessageService = tutorialMessageService;
        this.playerProfileManager = playerProfileManager;

        createStaticOffers();
        refreshLimitedOffers();
    }

    public List<ShopOffer> getStaticOffers() {
        return Collections.unmodifiableList(staticOffers);
    }

    public List<ShopOffer> getLimitedOffers() {
        return Collections.unmodifiableList(limitedOffers);
    }

    public long getRemainingRefreshMillis() {
        return Math.max(0L, nextLimitedRefreshAtMillis - System.currentTimeMillis());
    }

    public void tickLimitedOffers() {
        if (System.currentTimeMillis() < nextLimitedRefreshAtMillis) {
            return;
        }

        refreshLimitedOffers();
    }

    public ShopOffer getOffer(UUID offerId) {
        for (ShopOffer offer : limitedOffers) {
            if (offer.getOfferId().equals(offerId)) {
                return offer;
            }
        }

        for (ShopOffer offer : staticOffers) {
            if (offer.getOfferId().equals(offerId)) {
                return offer;
            }
        }

        return null;
    }

    public double getPriceFor(Player player, ShopOffer offer) {
        if (player == null || offer == null) {
            return 0.0;
        }

        if (offer.getOfferType() != ShopOfferType.STATIC) {
            return offer.getPrice();
        }

        PlayerProfile profile = playerProfileManager.getOrCreate(player);

        if (!profile.hasStarterShopDiscount()) {
            return offer.getPrice();
        }

        return STARTER_SHOP_PRICE;
    }

    public int getRemainingStarterShopDiscounts(Player player) {
        if (player == null) {
            return 0;
        }

        return playerProfileManager.getOrCreate(player).getRemainingStarterShopPurchases();
    }

    public boolean buyOffer(Player player, UUID offerId) {
        ShopOffer offer = getOffer(offerId);

        if (offer == null) {
            player.sendMessage(ChatColor.RED + "This shop item is no longer available.");
            return false;
        }

        if (!offer.hasStock()) {
            player.sendMessage(ChatColor.RED + "This limited item is sold out.");
            return false;
        }

        if (player.getInventory().firstEmpty() < 0) {
            player.sendMessage(ChatColor.RED + "Your inventory is full.");
            return false;
        }

        double price = getPriceFor(player, offer);

        GoldTransactionResult result =
                goldTransactionService.spend(player.getUniqueId(), price);

        if (!result.isSuccess()) {
            player.sendMessage(ChatColor.RED + "Not enough gold.");
            return false;
        }

        Badge badge = createPurchasedBadge(offer);
        badgeManager.register(badge);

        ItemStack item = badgeItemFactory.createBadgeItem(badge);
        player.getInventory().addItem(item);

        offer.reduceStock();

        if (offer.getOfferType() == ShopOfferType.STATIC && price == STARTER_SHOP_PRICE) {
            playerProfileManager.getOrCreate(player).addStarterShopPurchase();
        }

        player.sendMessage(
                ChatColor.GREEN + "Purchased "
                        + ChatColor.WHITE + badge.getName()
                        + ChatColor.GREEN + " for "
                        + ChatColor.YELLOW + GoldFormat.format(price)
                        + ChatColor.GREEN + " gold."
        );

        if (offer.getOfferType() == ShopOfferType.STATIC) {
            int remaining = getRemainingStarterShopDiscounts(player);

            if (remaining > 0) {
                player.sendMessage(ChatColor.AQUA + "Starter gacha discount remaining: "
                        + ChatColor.WHITE + remaining
                        + ChatColor.AQUA + "/" + STARTER_SHOP_LIMIT);
            }
        }

        tutorialMessageService.sendBadgeGuide(player);

        return true;
    }

    private Badge createPurchasedBadge(ShopOffer offer) {
        switch (offer.getBadgeKind()) {
            case MOB:
                return badgeGenerator.generateMobBadge(
                        offer.getEntityType(),
                        offer.getRarity()
                );
            case CROP:
                return badgeGenerator.generateCropBadge(
                        offer.getCropType(),
                        offer.getRarity()
                );
            case TARGET:
                return badgeGenerator.generateTargetBadge();
            case STAT:
            default:
                return badgeGenerator.generateStatBadge(
                        offer.getDisplayName(),
                        offer.getStatEffectType(),
                        BadgeRarity.COMMON
                );
        }
    }

    private void createStaticOffers() {
        staticOffers.clear();

        staticOffers.add(ShopOffer.staticStat(
                "Attack",
                BadgeEffectType.ATTACK_PERCENT
        ));

        staticOffers.add(ShopOffer.staticStat(
                "Max HP",
                BadgeEffectType.MAX_HEALTH_PERCENT
        ));

        staticOffers.add(ShopOffer.staticStat(
                "Speed",
                BadgeEffectType.SPEED_PERCENT
        ));

        staticOffers.add(ShopOffer.staticStat(
                "Experience",
                BadgeEffectType.EXPERIENCE_PERCENT
        ));

        staticOffers.add(ShopOffer.staticTarget());
    }

    private void refreshLimitedOffers() {
        limitedOffers.clear();

        for (int i = 0; i < 3; i++) {
            BadgeRarity rarity = rollLimitedRarity();
            int price = rollLimitedPrice(rarity);
            int stock = getLimitedStock(rarity);

            if (random.nextBoolean()) {
                EntityType entityType = rollMobTarget();
                limitedOffers.add(ShopOffer.limitedMob(
                        entityType,
                        formatEnumName(entityType.name()),
                        rarity,
                        price,
                        stock
                ));
            } else {
                Material cropType = CROP_TARGETS.get(random.nextInt(CROP_TARGETS.size()));
                limitedOffers.add(ShopOffer.limitedCrop(
                        cropType,
                        formatEnumName(cropType.name()),
                        rarity,
                        price,
                        stock
                ));
            }
        }

        nextLimitedRefreshAtMillis =
                System.currentTimeMillis() + LIMITED_REFRESH_MILLIS;
    }

    private BadgeRarity rollLimitedRarity() {
        int roll = random.nextInt(100);

        if (roll < 70) {
            return BadgeRarity.UNCOMMON;
        }

        if (roll < 95) {
            return BadgeRarity.RARE;
        }

        if (roll < 98) {
            return BadgeRarity.EPIC;
        }

        return BadgeRarity.LEGENDARY;
    }

    private int rollLimitedPrice(BadgeRarity rarity) {
        switch (rarity) {
            case RARE:
                return rollPrice(500, 50);
            case EPIC:
                return rollPrice(1000, 50);
            case LEGENDARY:
                return rollPrice(2000, 80);
            case UNCOMMON:
            default:
                return rollPrice(300, 20);
        }
    }

    private int getLimitedStock(BadgeRarity rarity) {
        switch (rarity) {
            case RARE:
                return 7;
            case EPIC:
                return 3;
            case LEGENDARY:
                return 1;
            case UNCOMMON:
            default:
                return 10;
        }
    }

    private int rollPrice(int mean, int standardDeviation) {
        double value = mean + random.nextGaussian() * standardDeviation;

        return Math.max(1, (int) Math.round(value));
    }

    private EntityType rollMobTarget() {
        List<EntityType> candidates = new ArrayList<>();

        for (EntityType type : EntityType.values()) {
            if (!type.isAlive()) {
                continue;
            }

            if (!type.isSpawnable()) {
                continue;
            }

            if (type == EntityType.PLAYER || type == EntityType.ARMOR_STAND) {
                continue;
            }

            candidates.add(type);
        }

        return candidates.get(random.nextInt(candidates.size()));
    }

    private String formatEnumName(String enumName) {
        String[] parts = enumName.toLowerCase().split("_");

        StringBuilder builder = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            builder.append(Character.toUpperCase(part.charAt(0)));
            builder.append(part.substring(1));
            builder.append(" ");
        }

        return builder.toString().trim();
    }
}
