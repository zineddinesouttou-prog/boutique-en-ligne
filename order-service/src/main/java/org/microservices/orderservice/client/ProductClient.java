package org.microservices.orderservice.client;

import org.microservices.orderservice.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "product-service")
public interface ProductClient {
    @GetMapping("/products/{id}")
    ProductDto getById(@PathVariable("id") Long id);

    @PutMapping("/products/{id}/stock/decrease")
    ProductDto decrease(@PathVariable("id") Long id, @RequestParam("qty") int qty);

    @PutMapping("/products/{id}/stock/increase")
    ProductDto increase(@PathVariable("id") Long id, @RequestParam("qty") int qty);
}