package com.kiran.payment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Getter @Setter @NoArgsConstructor
public class Payment {
    @Id private String id;
    private String merchantId;
    private BigDecimal amount;
    private String currency;
    private String status;
    @Column(unique = true) private String idempotencyKey;
    private Instant createdAt = Instant.now();
}
