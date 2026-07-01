package com.nyarpee.market;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MemoryMarketRepository implements MarketRepository {

    private final Map<UUID, MarketListing> listings = new HashMap<>();

    @Override
    public void save(MarketListing listing) {
        listings.put(listing.getListingId(), listing);
    }

    @Override
    public MarketListing findById(UUID listingId) {
        return listings.get(listingId);
    }

    @Override
    public List<MarketListing> findAll() {
        return new ArrayList<>(listings.values());
    }

    @Override
    public List<MarketListing> findBySeller(UUID sellerId) {
        List<MarketListing> result = new ArrayList<>();

        for (MarketListing listing : listings.values()) {
            if (listing.getSellerId().equals(sellerId)) {
                result.add(listing);
            }
        }

        return result;
    }

    @Override
    public void delete(UUID listingId) {
        listings.remove(listingId);
    }
}