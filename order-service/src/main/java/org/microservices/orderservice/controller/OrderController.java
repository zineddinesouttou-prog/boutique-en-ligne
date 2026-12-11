package org.microservices.orderservice.controller;

import lombok.RequiredArgsConstructor;
import org.microservices.orderservice.dto.OrderRequest;
import org.microservices.orderservice.entity.Order;
import org.microservices.orderservice.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@RequestBody OrderRequest req) { return service.create(req); }

    @GetMapping
    public List<Order> all() { return service.all(); }

    @GetMapping("/{id}")
    public Order one(@PathVariable Long id) { return service.one(id); }

    @RestControllerAdvice
    static class ApiExceptionHandler {
        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<Map<String, Object>> handle(ResponseStatusException e) {
            String reason = e.getReason() == null ? "" : e.getReason();
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("message", reason);
            if (reason.startsWith("Commande introuvable")) {
                // GET /orders/{id} : pas d'état de commande à afficher
            } else if (reason.startsWith("Commande annulée")) {
                body.put("orderStatus", "ANNULEE");
            } else {
                body.put("orderStatus", "REJETEE");
            }
            return ResponseEntity.status(e.getStatusCode()).body(body);
        }
    }
}