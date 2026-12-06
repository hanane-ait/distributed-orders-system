package ma.enset.inventoryservice.query.handlers;

import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.command.events.*;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CategoryProjection {

    private final CategoryRepository repository;

    @EventHandler
    @Transactional
    public void on(CategoryCreatedEvent event) {

        Category category = new Category(
                event.getId(),
                event.getName(),
                event.getDescription()
        );

        repository.save(category);
    }

    @EventHandler
    @Transactional
    public void on(CategoryUpdatedEvent event) {

        Category category = repository.findById(event.getId())
                .orElseThrow(() ->
                        new IllegalStateException("Category not found in projection"));

        category.setName(event.getName());
        category.setDescription(event.getDescription());

        repository.save(category);
    }

    @EventHandler
    @Transactional
    public void on(CategoryDeletedEvent event) {
        repository.deleteById(event.getId());
    }
}