package ma.enset.orderservice.query.projections;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.command.dto.OrderItemData;
import ma.enset.orderservice.command.events.*;
import ma.enset.orderservice.enums.OrderStatus;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderLine;
import ma.enset.orderservice.query.repositories.OrderRepository;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
public class OrderProjection {

    private final OrderRepository repository;

    @EventHandler
    public void on(OrderCreatedEvent event) {

        Order order = new Order();

        order.setId(event.getId());
        order.setCustomerId(event.getCustomerId());
        order.setOrderDate(event.getOrderDate());
        order.setDeliveryDate(event.getDeliveryDate());
        order.setDeliveryAddress(event.getDeliveryAddress());
        order.setStatus(OrderStatus.CREATED);

        List<OrderLine> lines = new ArrayList<>();

        for (OrderItemData item : event.getItems()) {

            OrderLine line = new OrderLine();

            line.setId(UUID.randomUUID().toString());
            line.setProductId(item.getProductId());
            line.setQuantity(item.getQuantity());
            line.setUnitPrice(item.getUnitPrice());
            line.setDiscount(item.getDiscount());
            line.setOrder(order);

            lines.add(line);
        }

        order.setOrderLines(lines);

        repository.save(order);
    }

    @EventHandler
    public void on(OrderActivatedEvent event) {
        updateStatus(event.getId(), OrderStatus.ACTIVATED);
    }

    @EventHandler
    public void on(OrderAbandonedEvent event) {
        updateStatus(event.getId(), OrderStatus.ABANDONED);
    }

    @EventHandler
    public void on(OrderPreparedEvent event) {
        updateStatus(event.getId(), OrderStatus.PREPARATION);
    }

    @EventHandler
    public void on(OrderShippedEvent event) {
        updateStatus(event.getId(), OrderStatus.SHIPPED);
    }

    @EventHandler
    public void on(OrderDeliveredEvent event) {
        updateStatus(event.getId(), OrderStatus.DELIVERED);
    }

    private void updateStatus(String id, OrderStatus status) {

        Order order = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found in projection: " + id
                        ));

        order.setStatus(status);

        repository.save(order);
    }
}