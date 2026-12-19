package com.kiran.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {
    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
    private final NotificationRepository repo;
    public NotificationListener(NotificationRepository repo) { this.repo = repo; }

    @KafkaListener(topics = "payment-events")
    public void onEvent(PaymentEvent e) {
        if (repo.existsByPaymentId(e.paymentId())) return; // ignore redelivery
        String msg = "SUCCESS".equals(e.status())
                ? "Payment of " + e.amount() + " " + e.currency() + " received (id " + e.paymentId() + ")"
                : "Payment of " + e.amount() + " " + e.currency() + " FAILED (id " + e.paymentId() + ")";
        Notification n = new Notification();
        n.setPaymentId(e.paymentId()); n.setMerchantId(e.merchantId()); n.setMessage(msg);
        repo.save(n);
        log.info("NOTIFY merchant {}: {}", e.merchantId(), msg); // replace with email/SMS/webhook sender
    }
}
