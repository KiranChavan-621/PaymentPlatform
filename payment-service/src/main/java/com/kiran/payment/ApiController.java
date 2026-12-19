package com.kiran.payment;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final PaymentService payments;
    private final MerchantService merchants;
    public ApiController(PaymentService payments, MerchantService merchants) {
        this.payments = payments; this.merchants = merchants;
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public Payment pay(@Valid @RequestBody PaymentRequest req) { return payments.process(req); }

    @GetMapping("/payments/{id}")
    public Payment payment(@PathVariable String id) { return payments.find(id); }

    @GetMapping("/merchants/{id}")
    public Merchant merchant(@PathVariable String id) { return merchants.get(id); }

    @PostMapping("/merchants")
    @ResponseStatus(HttpStatus.CREATED)
    public Merchant create(@RequestBody Merchant m) { return merchants.create(m); }

    @PutMapping("/merchants/{id}")
    public Merchant update(@PathVariable String id, @RequestBody Merchant m) { return merchants.update(id, m); }

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<Map<String, String>> notFound(NoSuchElementException e) {
        return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest().body(e.getFieldErrors().stream()
                .collect(Collectors.toMap(f -> f.getField(), f -> String.valueOf(f.getDefaultMessage()), (a, b) -> a)));
    }
}
