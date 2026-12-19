package com.kiran.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Getter @Setter @NoArgsConstructor
public class Merchant implements Serializable {
    @Id private String id;
    private String name;
    private boolean active;
    private BigDecimal txnLimit;
}
