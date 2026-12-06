package ma.enset.orderservice.query.handlers;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.queries.*;
import ma.enset.orderservice.query.repositories.OrderRepository;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderQueryHandler {

    private final OrderRepository repository;

    @QueryHandler
    public List<Order> handle(GetAllOrdersQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Order handle(GetOrderByIdQuery query) {
        return repository.findById(query.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));
    }

    @QueryHandler
    public List<Order> handle(GetOrdersByCustomerQuery query) {
        return repository.findByCustomerId(query.getCustomerId());
    }

    @QueryHandler
    public List<Order> handle(GetOrdersByStatusQuery query) {
        return repository.findByStatus(query.getStatus());
    }
}