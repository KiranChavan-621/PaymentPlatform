package com.kiran.history;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class HistoryService {
    private final TransactionRepository repo;
    public HistoryService(TransactionRepository repo) { this.repo = repo; }

    /** Idempotent: Kafka can redeliver, so a payment is stored only once. */
    @CacheEvict(value = "transactions", key = "#e.paymentId()")
    public void record(PaymentEvent e) {
        if (repo.existsById(e.paymentId())) return;
        TransactionRecord r = new TransactionRecord();
        r.setPaymentId(e.paymentId()); r.setMerchantId(e.merchantId()); r.setAmount(e.amount());
        r.setCurrency(e.currency()); r.setStatus(e.status()); r.setEventTime(e.timestamp());
        repo.save(r);
    }

    @Cacheable(value = "transactions", key = "#paymentId")
    public TransactionRecord find(String paymentId) {
        return repo.findById(paymentId).orElseThrow(() -> new NoSuchElementException("Not found: " + paymentId));
    }

    public List<TransactionRecord> byMerchant(String merchantId) {
        return repo.findByMerchantIdOrderByEventTimeDesc(merchantId);
    }
}
