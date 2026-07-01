package com.nyarpee.market;

import org.bukkit.inventory.ItemStack;
import com.nyarpee.market.MarketListingStatus;

import java.util.UUID;

public class MarketListing {

    private final UUID listingId;

    private final UUID sellerId;
    private final String sellerName;

    private final ItemStack item;

    private final double price;

    private final long createdAtMillis;
    private final long expiresAtMillis;

    private MarketListingStatus status;

    public MarketListing(
            UUID sellerId,
            String sellerName,
            ItemStack item,
            double price,
            long durationMillis

    ) {
        this.listingId = UUID.randomUUID();
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.item = item.clone();
        this.price = price;
        this.createdAtMillis = System.currentTimeMillis();
        this.expiresAtMillis = this.createdAtMillis + durationMillis;
        this.status = MarketListingStatus.ACTIVE;
    }

    public MarketListing(
            UUID listingId,
            UUID sellerId,
            String sellerName,
            ItemStack item,
            double price,
            long createdAtMillis,
            long expiresAtMillis,
            MarketListingStatus status
    ) {
        this.listingId = listingId;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.item = item.clone();
        this.price = price;
        this.createdAtMillis = createdAtMillis;
        this.expiresAtMillis = expiresAtMillis;
        this.status = status;
    }

    public UUID getListingId() {
        return listingId;
    }

    public MarketListingStatus getStatus() {
        return status;
    }

    public UUID getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    public double getPrice() {
        return price;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public long getExpiresAtMillis() {
        return expiresAtMillis;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAtMillis;
    }


    public void markSold() {
        this.status = MarketListingStatus.SOLD;
    }

    public void markExpired() {
        this.status = MarketListingStatus.EXPIRED;
    }

    public void markCancelled() {
        this.status = MarketListingStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == MarketListingStatus.ACTIVE;
    }

    
}
