package org.microservices.orderservice.dto;

public record ProductDto(Long id, String name, double price, int stock) {}