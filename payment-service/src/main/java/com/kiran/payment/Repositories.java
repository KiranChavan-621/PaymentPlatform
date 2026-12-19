package com.kiran.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByIdempotencyKey(String key);
}
