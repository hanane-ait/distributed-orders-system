package ma.enset.orderservice.command.aggregates;

import lombok.NoArgsConstructor;

import ma.enset.orderservice.command.commands.*;
import ma.enset.orderservice.command.events.*;
import ma.enset.orderservice.command.dto.OrderItemData;
import ma.enset.orderservice.enums.OrderStatus;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@NoArgsConstructor
public class OrderAggregate {

    @AggregateIdentifier
    private String id;

    private String customerId;

    private LocalDateTime orderDate;

    private LocalDate deliveryDate;

    private String deliveryAddress;

    private OrderStatus status;

    private List<OrderItemData> items = new ArrayList<>();

    // CREATE ORDER
    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {

        validateOrder(command);

        apply(new OrderCreatedEvent(
                command.getId(),
                command.getCustomerId(),
                command.getOrderDate(),
                command.getDeliveryDate(),
                command.getDeliveryAddress(),
                command.getItems()
        ));
    }

    // ACTIVATE ORDER
    @CommandHandler
    public void handle(ActivateOrderCommand command) {

        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException(
                    "Only a CREATED order can be activated"
            );
        }

        apply(new OrderActivatedEvent(id));
    }

    // ABANDON ORDER
    @CommandHandler
    public void handle(AbandonOrderCommand command) {

        if (status == OrderStatus.SHIPPED ||
                status == OrderStatus.DELIVERED ||
                status == OrderStatus.ABANDONED) {

            throw new IllegalStateException(
                    "This order cannot be abandoned"
            );
        }

        apply(new OrderAbandonedEvent(id));
    }

    // PREPARE ORDER
    @CommandHandler
    public void handle(PrepareOrderCommand command) {

        if (status != OrderStatus.ACTIVATED) {
            throw new IllegalStateException(
                    "Only an ACTIVATED order can be prepared"
            );
        }

        apply(new OrderPreparedEvent(id));
    }

    // SHIP ORDER
    @CommandHandler
    public void handle(ShipOrderCommand command) {

        if (status != OrderStatus.PREPARATION) {
            throw new IllegalStateException(
                    "Only a PREPARATION order can be shipped"
            );
        }

        apply(new OrderShippedEvent(id));
    }

    // DELIVER ORDER
    @CommandHandler
    public void handle(DeliverOrderCommand command) {

        if (status != OrderStatus.SHIPPED) {
            throw new IllegalStateException(
                    "Only a SHIPPED order can be delivered"
            );
        }

        apply(new OrderDeliveredEvent(id));
    }

    // EVENT SOURCING HANDLERS

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {

        this.id = event.getId();
        this.customerId = event.getCustomerId();
        this.orderDate = event.getOrderDate();
        this.deliveryDate = event.getDeliveryDate();
        this.deliveryAddress = event.getDeliveryAddress();

        this.items = event.getItems() == null
                ? new ArrayList<>()
                : new ArrayList<>(event.getItems());

        this.status = OrderStatus.CREATED;
    }

    @EventSourcingHandler
    public void on(OrderActivatedEvent event) {
        this.status = OrderStatus.ACTIVATED;
    }

    @EventSourcingHandler
    public void on(OrderAbandonedEvent event) {
        this.status = OrderStatus.ABANDONED;
    }

    @EventSourcingHandler
    public void on(OrderPreparedEvent event) {
        this.status = OrderStatus.PREPARATION;
    }

    @EventSourcingHandler
    public void on(OrderShippedEvent event) {
        this.status = OrderStatus.SHIPPED;
    }

    @EventSourcingHandler
    public void on(OrderDeliveredEvent event) {
        this.status = OrderStatus.DELIVERED;
    }

    // VALIDATION
    private void validateOrder(CreateOrderCommand command) {

        if (command.getId() == null ||
                command.getId().isBlank()) {
            throw new IllegalArgumentException("Order ID is required");
        }

        if (command.getCustomerId() == null ||
                command.getCustomerId().isBlank()) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        if (command.getDeliveryAddress() == null ||
                command.getDeliveryAddress().isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery address is required"
            );
        }

        if (command.getItems() == null ||
                command.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one item"
            );
        }

        if (command.getDeliveryDate() != null &&
                command.getOrderDate() != null &&
                command.getDeliveryDate().isBefore(
                        command.getOrderDate().toLocalDate())) {

            throw new IllegalArgumentException(
                    "Delivery date cannot be before order date"
            );
        }

        for (OrderItemData item : command.getItems()) {

            if (item.getProductId() == null ||
                    item.getProductId().isBlank()) {
                throw new IllegalArgumentException(
                        "Product ID is required"
                );
            }

            if (item.getQuantity() == null ||
                    item.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be greater than zero"
                );
            }

            if (item.getUnitPrice() == null ||
                    item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Unit price cannot be negative"
                );
            }

            if (item.getDiscount() != null &&
                    (item.getDiscount().compareTo(BigDecimal.ZERO) < 0 ||
                            item.getDiscount().compareTo(BigDecimal.ONE) > 0)) {
                throw new IllegalArgumentException(
                        "Discount must be between 0 and 1"
                );
            }
        }
    }
}