package com.kiran.history;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(String paymentId, String merchantId, BigDecimal amount,
                           String currency, String status, Instant timestamp) {}
