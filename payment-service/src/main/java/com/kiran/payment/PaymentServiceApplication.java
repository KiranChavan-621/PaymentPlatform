package com.kiran.payment;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableCaching
public class PaymentServiceApplication {
    public static void main(String[] args) { SpringApplication.run(PaymentServiceApplication.class, args); }

    @Bean
    CommandLineRunner seed(MerchantRepository repo) {
        return args -> {
            if (!repo.existsById("M001")) {
                Merchant m = new Merchant();
                m.setId("M001"); m.setName("Demo Store"); m.setActive(true); m.setTxnLimit(new BigDecimal("100000"));
                repo.save(m);
            }
        };
    }
}
