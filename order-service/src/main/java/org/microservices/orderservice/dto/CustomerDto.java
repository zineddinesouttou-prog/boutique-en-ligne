package org.microservices.orderservice.dto;

public record CustomerDto(Long id, String firstName, String lastName, String email) {}