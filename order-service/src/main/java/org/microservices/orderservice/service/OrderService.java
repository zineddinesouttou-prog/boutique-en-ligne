package org.microservices.orderservice.service;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.microservices.orderservice.client.CustomerClient;
import org.microservices.orderservice.client.ProductClient;
import org.microservices.orderservice.dto.OrderRequest;
import org.microservices.orderservice.dto.ProductDto;
import org.microservices.orderservice.entity.Order;
import org.microservices.orderservice.entity.OrderLine;
import org.microservices.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository repo;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    // Volontairement sans @Transactional : la commande ANNULEE doit rester en base
    public Order create(OrderRequest req) {
        // 1. Vérifier le client
        try {
            customerClient.getById(req.customerId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "customer-service indisponible");
        }

        // 2. Vérifier chaque produit et le stock
        Order order = new Order();
        order.setCustomerId(req.customerId());
        double total = 0;
        for (OrderRequest.Item item : req.items()) {
            ProductDto p;
            try {
                p = productClient.getById(item.productId());
            } catch (FeignException.NotFound e) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit " + item.productId() + " introuvable");
            } catch (FeignException e) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "product-service indisponible");
            }
            if (item.quantity() <= 0 || p.stock() < item.quantity())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant pour " + p.name());
            order.getLines().add(new OrderLine(p.id(), item.quantity(), p.price()));
            total += p.price() * item.quantity();
        }

        // 3. Créer la commande en attente
        order.setTotal(total);
        order.setStatus("EN_ATTENTE");
        order = repo.save(order);

        // 4. Décrémenter le stock, avec compensation en cas d'échec
        List<OrderLine> done = new ArrayList<>();
        try {
            for (OrderLine l : order.getLines()) {
                productClient.decrease(l.getProductId(), l.getQuantity());
                done.add(l);
            }
            order.setStatus("CONFIRMEE");
            return repo.save(order);
        } catch (Exception e) {
            for (OrderLine l : done) {
                try { productClient.increase(l.getProductId(), l.getQuantity()); }
                catch (Exception ignored) { /* à journaliser */ }
            }
            order.setStatus("ANNULEE");
            repo.save(order);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Commande annulée : mise à jour du stock échouée");
        }
    }

    public List<Order> all() { return repo.findAll(); }

    public Order one(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
    }
}