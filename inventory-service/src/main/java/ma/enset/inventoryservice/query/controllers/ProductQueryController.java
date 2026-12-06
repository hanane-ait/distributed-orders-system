
package ma.enset.inventoryservice.query.controllers;

import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.queries.GetAllProductsQuery;
import ma.enset.inventoryservice.query.queries.GetProductByIdQuery;
import ma.enset.inventoryservice.query.queries.GetProductsByCategoryQuery;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductQueryController {

    private final QueryGateway queryGateway;

    // GET ALL PRODUCTS
    @GetMapping
    public CompletableFuture<List<Product>> getAllProducts() {
        return queryGateway.query(
                new GetAllProductsQuery(),
                ResponseTypes.multipleInstancesOf(Product.class)
        );
    }

    // GET PRODUCT BY ID
    @GetMapping("/{id}")
    public CompletableFuture<Product> getProductById(
            @PathVariable String id) {

        return queryGateway.query(
                new GetProductByIdQuery(id),
                Product.class
        );
    }

    // GET PRODUCTS BY CATEGORY
    @GetMapping("/category/{categoryId}")
    public CompletableFuture<List<Product>> getProductsByCategory(
            @PathVariable String categoryId) {

        return queryGateway.query(
                new GetProductsByCategoryQuery(categoryId),
                ResponseTypes.multipleInstancesOf(Product.class)
        );
    }
}
