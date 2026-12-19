package com.kiran.payment;

import java.util.NoSuchElementException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class MerchantService {
    private final MerchantRepository repo;
    public MerchantService(MerchantRepository repo) { this.repo = repo; }

    /** Cached in Redis (TTL set in application.properties). */
    @Cacheable(value = "merchants", key = "#id")
    public Merchant get(String id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Merchant not found: " + id));
    }

    public Merchant create(Merchant m) { return repo.save(m); }

    /** Invalidates the cached merchant so the next read sees fresh data. */
    @CacheEvict(value = "merchants", key = "#id")
    public Merchant update(String id, Merchant changes) {
        Merchant m = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Merchant not found: " + id));
        m.setName(changes.getName());
        m.setActive(changes.isActive());
        m.setTxnLimit(changes.getTxnLimit());
        return repo.save(m);
    }
}
