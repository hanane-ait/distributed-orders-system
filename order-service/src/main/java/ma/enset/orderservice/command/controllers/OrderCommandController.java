package ma.enset.orderservice.command.controllers;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.command.commands.*;
import ma.enset.orderservice.command.dto.CreateOrderRequest;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderCommandController {

    private final CommandGateway commandGateway;

    // CREATE ORDER
    @PostMapping
    public CompletableFuture<String> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        String id = UUID.randomUUID().toString();

        CreateOrderCommand command = new CreateOrderCommand(
                id,
                request.getCustomerId(),
                LocalDateTime.now(),
                request.getDeliveryDate(),
                request.getDeliveryAddress(),
                request.getItems()
        );

        return commandGateway.send(command)
                .thenApply(result -> id);
    }

    // ACTIVATE ORDER
    @PutMapping("/{id}/activate")
    public CompletableFuture<String> activateOrder(
            @PathVariable String id) {

        return commandGateway.send(
                new ActivateOrderCommand(id)
        ).thenApply(result -> "Order activated successfully");
    }

    // ABANDON ORDER
    @PutMapping("/{id}/abandon")
    public CompletableFuture<String> abandonOrder(
            @PathVariable String id) {

        return commandGateway.send(
                new AbandonOrderCommand(id)
        ).thenApply(result -> "Order abandoned successfully");
    }

    // PREPARE ORDER
    @PutMapping("/{id}/prepare")
    public CompletableFuture<String> prepareOrder(
            @PathVariable String id) {

        return commandGateway.send(
                new PrepareOrderCommand(id)
        ).thenApply(result -> "Order is being prepared");
    }

    // SHIP ORDER
    @PutMapping("/{id}/ship")
    public CompletableFuture<String> shipOrder(
            @PathVariable String id) {

        return commandGateway.send(
                new ShipOrderCommand(id)
        ).thenApply(result -> "Order shipped successfully");
    }

    // DELIVER ORDER
    @PutMapping("/{id}/deliver")
    public CompletableFuture<String> deliverOrder(
            @PathVariable String id) {

        return commandGateway.send(
                new DeliverOrderCommand(id)
        ).thenApply(result -> "Order delivered successfully");
    }
}