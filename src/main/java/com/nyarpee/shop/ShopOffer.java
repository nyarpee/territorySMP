package com.nyarpee.shop;

import com.nyarpee.badge.BadgeEffectType;
import com.nyarpee.badge.BadgeRarity;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.UUID;

public class ShopOffer {

    private final UUID offerId;
    private final ShopOfferType offerType;
    private final ShopBadgeKind badgeKind;
    private final String displayName;
    private final BadgeRarity rarity;
    private final EntityType entityType;
    private final Material cropType;
    private final BadgeEffectType statEffectType;
    private final int price;
    private int stock;

    private ShopOffer(
            ShopOfferType offerType,
            ShopBadgeKind badgeKind,
            String displayName,
            BadgeRarity rarity,
            EntityType entityType,
            Material cropType,
            BadgeEffectType statEffectType,
            int price,
            int stock
    ) {
        this.offerId = UUID.randomUUID();
        this.offerType = offerType;
        this.badgeKind = badgeKind;
        this.displayName = displayName;
        this.rarity = rarity;
        this.entityType = entityType;
        this.cropType = cropType;
        this.statEffectType = statEffectType;
        this.price = price;
        this.stock = stock;
    }

    public static ShopOffer limitedMob(
            EntityType entityType,
            String displayName,
            BadgeRarity rarity,
            int price,
            int stock
    ) {
        return new ShopOffer(
                ShopOfferType.LIMITED,
                ShopBadgeKind.MOB,
                displayName,
                rarity,
                entityType,
                null,
                null,
                price,
                stock
        );
    }

    public static ShopOffer limitedCrop(
            Material cropType,
            String displayName,
            BadgeRarity rarity,
            int price,
            int stock
    ) {
        return new ShopOffer(
                ShopOfferType.LIMITED,
                ShopBadgeKind.CROP,
                displayName,
                rarity,
                null,
                cropType,
                null,
                price,
                stock
        );
    }

    public static ShopOffer staticStat(
            String displayName,
            BadgeEffectType statEffectType
    ) {
        return new ShopOffer(
                ShopOfferType.STATIC,
                ShopBadgeKind.STAT,
                displayName,
                BadgeRarity.COMMON,
                null,
                null,
                statEffectType,
                100,
                -1
        );
    }

    public static ShopOffer staticTarget() {
        return new ShopOffer(
                ShopOfferType.STATIC,
                ShopBadgeKind.TARGET,
                "Target",
                BadgeRarity.COMMON,
                null,
                null,
                BadgeEffectType.TARGET_SCOPE,
                100,
                -1
        );
    }

    public UUID getOfferId() {
        return offerId;
    }

    public ShopOfferType getOfferType() {
        return offerType;
    }

    public ShopBadgeKind getBadgeKind() {
        return badgeKind;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BadgeRarity getRarity() {
        return rarity;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public Material getCropType() {
        return cropType;
    }

    public BadgeEffectType getStatEffectType() {
        return statEffectType;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public boolean hasStock() {
        return stock < 0 || stock > 0;
    }

    public void reduceStock() {
        if (stock > 0) {
            stock--;
        }
    }
}
