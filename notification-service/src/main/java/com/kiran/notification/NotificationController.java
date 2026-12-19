package com.kiran.notification;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository repo;
    public NotificationController(NotificationRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Notification> byMerchant(@RequestParam String merchantId) {
        return repo.findByMerchantIdOrderByCreatedAtDesc(merchantId);
    }
}
