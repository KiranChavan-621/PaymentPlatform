package com.kiran.notification;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByPaymentId(String paymentId);
    List<Notification> findByMerchantIdOrderByCreatedAtDesc(String merchantId);
}
