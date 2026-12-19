package com.kiran.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class HistoryListener {
    private static final Logger log = LoggerFactory.getLogger(HistoryListener.class);
    private final HistoryService service;
    public HistoryListener(HistoryService service) { this.service = service; }

    @KafkaListener(topics = "payment-events")
    public void onEvent(PaymentEvent e) {
        log.info("History received payment {} ({})", e.paymentId(), e.status());
        service.record(e);
    }
}
