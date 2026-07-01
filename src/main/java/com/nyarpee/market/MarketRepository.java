package com.nyarpee.market;

import java.util.List;
import java.util.UUID;

public interface MarketRepository {

    void save(MarketListing listing);

    MarketListing findById(UUID listingId);

    List<MarketListing> findAll();

    List<MarketListing> findBySeller(UUID sellerId);

    void delete(UUID listingId);
}