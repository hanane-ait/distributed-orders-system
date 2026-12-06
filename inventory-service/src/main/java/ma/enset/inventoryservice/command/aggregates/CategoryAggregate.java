
package ma.enset.inventoryservice.command.aggregates;

import ma.enset.inventoryservice.command.commands.CreateCategoryCommand;
import ma.enset.inventoryservice.command.commands.UpdateCategoryCommand;
import ma.enset.inventoryservice.command.commands.DeleteCategoryCommand;

import ma.enset.inventoryservice.command.events.CategoryCreatedEvent;
import ma.enset.inventoryservice.command.events.CategoryUpdatedEvent;
import ma.enset.inventoryservice.command.events.CategoryDeletedEvent;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.eventsourcing.EventSourcingHandler;

@Aggregate
public class CategoryAggregate {

    @AggregateIdentifier
    private String id;

    private String name;
    private String description;

    // Constructeur obligatoire pour Axon
    protected CategoryAggregate() {
    }

    // CREATE
    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {

        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }

        AggregateLifecycle.apply(
                new CategoryCreatedEvent(
                        command.getId(),
                        command.getName(),
                        command.getDescription()
                )
        );
    }

    // UPDATE
    @CommandHandler
    public void handle(UpdateCategoryCommand command) {

        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }

        AggregateLifecycle.apply(
                new CategoryUpdatedEvent(
                        command.getId(),
                        command.getName(),
                        command.getDescription()
                )
        );
    }

    // DELETE
    @CommandHandler
    public void handle(DeleteCategoryCommand command) {

        AggregateLifecycle.apply(
                new CategoryDeletedEvent(command.getId())
        );
    }

    // EVENT SOURCING HANDLERS

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.description = event.getDescription();
    }

    @EventSourcingHandler
    public void on(CategoryUpdatedEvent event) {
        this.name = event.getName();
        this.description = event.getDescription();
    }

    @EventSourcingHandler
    public void on(CategoryDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }
}
