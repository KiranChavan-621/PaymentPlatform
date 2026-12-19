package com.kiran.payment;

import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    static final String TOPIC = "payment-events";
    private final PaymentRepository repo;
    private final MerchantService merchants;
    private final KafkaTemplate<String, PaymentEvent> kafka;

    public PaymentService(PaymentRepository repo, MerchantService merchants, KafkaTemplate<String, PaymentEvent> kafka) {
        this.repo = repo; this.merchants = merchants; this.kafka = kafka;
    }

    /** Idempotent: the same idempotencyKey always returns the same payment. */
    public Payment process(PaymentRequest req) {
        return repo.findByIdempotencyKey(req.idempotencyKey()).orElseGet(() -> {
            try {
                return create(req);
            } catch (DataIntegrityViolationException duplicate) {
                return repo.findByIdempotencyKey(req.idempotencyKey()).orElseThrow();
            }
        });
    }

    private Payment create(PaymentRequest req) {
        Merchant m = merchants.get(req.merchantId());
        boolean ok = m.isActive() && req.amount().compareTo(m.getTxnLimit()) <= 0;

        Payment p = new Payment();
        p.setId(UUID.randomUUID().toString());
        p.setMerchantId(req.merchantId());
        p.setAmount(req.amount());
        p.setCurrency(req.currency());
        p.setIdempotencyKey(req.idempotencyKey());
        p.setStatus(ok ? "SUCCESS" : "FAILED");
        repo.save(p);

        // key = merchantId keeps one merchant's events ordered within a partition
        kafka.send(TOPIC, p.getMerchantId(),
                new PaymentEvent(p.getId(), p.getMerchantId(), p.getAmount(), p.getCurrency(), p.getStatus(), Instant.now()));
        return p;
    }

    public Payment find(String id) {
        return repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Payment not found: " + id));
    }
}
