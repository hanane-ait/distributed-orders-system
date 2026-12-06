package ma.enset.orderservice.query.controllers;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.enums.OrderStatus;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.queries.*;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderQueryController {

    private final QueryGateway queryGateway;

    // GET ALL ORDERS
    @GetMapping
    public CompletableFuture<List<Order>> getAllOrders() {

        return queryGateway.query(
                new GetAllOrdersQuery(),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }

    // GET ORDER BY ID
    @GetMapping("/{id}")
    public CompletableFuture<Order> getOrderById(
            @PathVariable String id) {

        return queryGateway.query(
                new GetOrderByIdQuery(id),
                Order.class
        );
    }

    // GET ORDERS BY CUSTOMER
    @GetMapping("/customer/{customerId}")
    public CompletableFuture<List<Order>> getOrdersByCustomer(
            @PathVariable String customerId) {

        return queryGateway.query(
                new GetOrdersByCustomerQuery(customerId),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }

    // GET ORDERS BY STATUS
    @GetMapping("/status/{status}")
    public CompletableFuture<List<Order>> getOrdersByStatus(
            @PathVariable OrderStatus status) {

        return queryGateway.query(
                new GetOrdersByStatusQuery(status),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }
}