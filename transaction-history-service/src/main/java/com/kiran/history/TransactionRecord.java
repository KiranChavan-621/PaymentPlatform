package com.kiran.history;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Getter @Setter @NoArgsConstructor
public class TransactionRecord implements Serializable {
    @Id private String paymentId;
    private String merchantId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private Instant eventTime;
}
