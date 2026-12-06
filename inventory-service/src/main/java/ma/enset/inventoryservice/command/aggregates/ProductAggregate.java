
package ma.enset.inventoryservice.command.aggregates;

import ma.enset.inventoryservice.command.commands.CreateProductCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductStatusCommand;
import ma.enset.inventoryservice.command.commands.DeleteProductCommand;

import ma.enset.inventoryservice.command.events.ProductCreatedEvent;
import ma.enset.inventoryservice.command.events.ProductUpdatedEvent;
import ma.enset.inventoryservice.command.events.ProductStatusUpdatedEvent;
import ma.enset.inventoryservice.command.events.ProductDeletedEvent;

import ma.enset.inventoryservice.enums.ProductStatus;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private String id;

    private String name;
    private BigDecimal price;
    private Integer quantity;
    private ProductStatus status;
    private String categoryId;

    protected ProductAggregate() {
    }

    // CREATE PRODUCT
    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {

        validateProduct(
                command.getName(),
                command.getPrice(),
                command.getQuantity(),
                command.getCategoryId()
        );

        ProductStatus initialStatus =
                command.getQuantity() == 0
                        ? ProductStatus.OUT_OF_STOCK
                        : ProductStatus.AVAILABLE;

        AggregateLifecycle.apply(
                new ProductCreatedEvent(
                        command.getId(),
                        command.getName(),
                        command.getPrice(),
                        command.getQuantity(),
                        initialStatus,
                        command.getCategoryId()
                )
        );
    }

    // UPDATE PRODUCT
    @CommandHandler
    public void handle(UpdateProductCommand command) {

        validateProduct(
                command.getName(),
                command.getPrice(),
                command.getQuantity(),
                command.getCategoryId()
        );

        ProductStatus newStatus = this.status;

        if (this.status != ProductStatus.PRODUCTION
                && this.status != ProductStatus.DISCONTINUED) {

            newStatus = command.getQuantity() == 0
                    ? ProductStatus.OUT_OF_STOCK
                    : ProductStatus.AVAILABLE;
        }

        AggregateLifecycle.apply(
                new ProductUpdatedEvent(
                        command.getId(),
                        command.getName(),
                        command.getPrice(),
                        command.getQuantity(),
                        command.getCategoryId(),
                        newStatus
                )
        );
    }

    // UPDATE PRODUCT STATUS
    @CommandHandler
    public void handle(UpdateProductStatusCommand command) {

        if (command.getStatus() == null) {
            throw new IllegalArgumentException("Status is required");
        }

        if (command.getStatus() == ProductStatus.AVAILABLE
                && this.quantity == 0) {
            throw new IllegalArgumentException(
                    "Product with zero quantity cannot be AVAILABLE"
            );
        }

        if (command.getStatus() == ProductStatus.OUT_OF_STOCK
                && this.quantity > 0) {
            throw new IllegalArgumentException(
                    "Product with available quantity cannot be OUT_OF_STOCK"
            );
        }

        AggregateLifecycle.apply(
                new ProductStatusUpdatedEvent(
                        command.getId(),
                        command.getStatus()
                )
        );
    }

    // DELETE PRODUCT
    @CommandHandler
    public void handle(DeleteProductCommand command) {

        AggregateLifecycle.apply(
                new ProductDeletedEvent(command.getId())
        );
    }

    // EVENT SOURCING
    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.price = event.getPrice();
        this.quantity = event.getQuantity();
        this.categoryId = event.getCategoryId();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        this.name = event.getName();
        this.price = event.getPrice();
        this.quantity = event.getQuantity();
        this.categoryId = event.getCategoryId();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(ProductStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(ProductDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }

    // VALIDATION
    private void validateProduct(
            String name,
            BigDecimal price,
            Integer quantity,
            String categoryId
    ) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid product price");
        }

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Invalid product quantity");
        }

        if (categoryId == null || categoryId.isBlank()) {
            throw new IllegalArgumentException("Category ID is required");
        }
    }
}
