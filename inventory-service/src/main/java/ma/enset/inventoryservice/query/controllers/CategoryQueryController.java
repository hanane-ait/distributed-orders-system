
package ma.enset.inventoryservice.query.controllers;

import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.queries.GetAllCategoriesQuery;
import ma.enset.inventoryservice.query.queries.GetCategoryByIdQuery;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryQueryController {

    private final QueryGateway queryGateway;

    // GET ALL CATEGORIES
    @GetMapping
    public CompletableFuture<List<Category>> getAllCategories() {

        return queryGateway.query(
                new GetAllCategoriesQuery(),
                ResponseTypes.multipleInstancesOf(Category.class)
        );
    }

    // GET CATEGORY BY ID
    @GetMapping("/{id}")
    public CompletableFuture<Category> getCategoryById(
            @PathVariable String id) {

        return queryGateway.query(
                new GetCategoryByIdQuery(id),
                Category.class
        );
    }
}
