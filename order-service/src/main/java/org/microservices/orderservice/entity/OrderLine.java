package org.microservices.orderservice.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class OrderLine {
    private Long productId;
    private int quantity;
    private double unitPrice;
}