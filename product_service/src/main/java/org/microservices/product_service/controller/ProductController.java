package org.microservices.product_service.controller;

import lombok.RequiredArgsConstructor;
import org.microservices.product_service.entity.Product;
import org.microservices.product_service.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductRepository repo;

    @Value("${server.port}")
    private String port;

    @GetMapping
    public List<Product> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public Product one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody Product p) { return repo.save(p); }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product p) {
        one(id);
        p.setId(id);
        return repo.save(p);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { repo.deleteById(id); }

    @PutMapping("/{id}/stock/decrease")
    @Transactional
    public Product decrease(@PathVariable Long id, @RequestParam int qty) {
        Product p = one(id);
        if (qty <= 0 || p.getStock() < qty)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant");
        p.setStock(p.getStock() - qty);
        return repo.save(p);
    }

    @PutMapping("/{id}/stock/increase")
    @Transactional
    public Product increase(@PathVariable Long id, @RequestParam int qty) {
        Product p = one(id);
        p.setStock(p.getStock() + qty);
        return repo.save(p);
    }

    @GetMapping("/info")
    public String info() { return "Réponse de product-service, port " + port; }
}