package ma.enset.inventoryservice.query.handlers;

import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.command.events.*;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.repositories.ProductRepository;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ProductProjection {

    private final ProductRepository repository;

    @EventHandler
    @Transactional
    public void on(ProductCreatedEvent event) {

        Product product = new Product(
                event.getId(),
                event.getName(),
                event.getPrice(),
                event.getQuantity(),
                event.getStatus(),
                event.getCategoryId()
        );

        repository.save(product);
    }

    @EventHandler
    @Transactional
    public void on(ProductUpdatedEvent event) {

        Product product = repository.findById(event.getId())
                .orElseThrow(() ->
                        new IllegalStateException("Product not found in projection"));

        product.setName(event.getName());
        product.setPrice(event.getPrice());
        product.setQuantity(event.getQuantity());
        product.setStatus(event.getStatus());
        product.setCategoryId(event.getCategoryId());

        repository.save(product);
    }

    @EventHandler
    @Transactional
    public void on(ProductStatusUpdatedEvent event) {

        Product product = repository.findById(event.getId())
                .orElseThrow(() ->
                        new IllegalStateException("Product not found in projection"));

        product.setStatus(event.getStatus());

        repository.save(product);
    }

    @EventHandler
    @Transactional
    public void on(ProductDeletedEvent event) {
        repository.deleteById(event.getId());
    }
}