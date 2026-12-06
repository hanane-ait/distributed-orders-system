
package ma.enset.inventoryservice.query.handlers;

import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.queries.*;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CategoryQueryHandler {

    private final CategoryRepository repository;

    @QueryHandler
    public List<Category> handle(GetAllCategoriesQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Category handle(GetCategoryByIdQuery query) {
        return repository.findById(query.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));
    }
}
