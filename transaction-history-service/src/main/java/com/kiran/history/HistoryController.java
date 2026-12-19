package com.kiran.history;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class HistoryController {
    private final HistoryService service;
    public HistoryController(HistoryService service) { this.service = service; }

    @GetMapping("/{paymentId}")
    public TransactionRecord one(@PathVariable String paymentId) { return service.find(paymentId); }

    @GetMapping
    public List<TransactionRecord> byMerchant(@RequestParam String merchantId) { return service.byMerchant(merchantId); }

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<Map<String, String>> notFound(NoSuchElementException e) {
        return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
    }
}
