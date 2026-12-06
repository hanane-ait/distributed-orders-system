package ma.enset.inventoryservice.query.handlers;

import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.queries.*;
import ma.enset.inventoryservice.query.repositories.ProductRepository;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductQueryHandler {

    private final ProductRepository repository;

    @QueryHandler
    public List<Product> handle(GetAllProductsQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Product handle(GetProductByIdQuery query) {
        return repository.findById(query.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));
    }

    @QueryHandler
    public List<Product> handle(GetProductsByCategoryQuery query) {
        return repository.findByCategoryId(query.getCategoryId());
    }
}