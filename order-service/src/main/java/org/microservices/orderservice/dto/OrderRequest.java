package org.microservices.orderservice.dto;

import java.util.List;

public record OrderRequest(Long customerId, List<Item> items) {
    public record Item(Long productId, int quantity) {}
}