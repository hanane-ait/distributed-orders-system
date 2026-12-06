package ma.enset.inventoryservice.command.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.command.commands.CreateProductCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductStatusCommand;
import ma.enset.inventoryservice.command.commands.DeleteProductCommand;

import ma.enset.inventoryservice.command.dto.CreateProductRequest;
import ma.enset.inventoryservice.command.dto.UpdateProductRequest;

import ma.enset.inventoryservice.enums.ProductStatus;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductCommandController {

    private final CommandGateway commandGateway;

    // CREATE PRODUCT
    @PostMapping
    public CompletableFuture<ResponseEntity<String>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        String id = UUID.randomUUID().toString();

        CreateProductCommand command = new CreateProductCommand(
                id,
                request.getName(),
                request.getPrice(),
                request.getQuantity(),
                request.getCategoryId()
        );

        return commandGateway.send(command)
                .thenApply(result ->
                        ResponseEntity.status(HttpStatus.CREATED).body(id)
                );
    }

    // UPDATE PRODUCT
    @PutMapping("/{id}")
    public CompletableFuture<ResponseEntity<String>> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductRequest request) {

        UpdateProductCommand command = new UpdateProductCommand(
                id,
                request.getName(),
                request.getPrice(),
                request.getQuantity(),
                request.getCategoryId()
        );

        return commandGateway.send(command)
                .thenApply(result ->
                        ResponseEntity.ok("Product updated successfully")
                );
    }

    // UPDATE PRODUCT STATUS
    @PatchMapping("/{id}/status")
    public CompletableFuture<ResponseEntity<String>> updateProductStatus(
            @PathVariable String id,
            @RequestParam ProductStatus status) {

        UpdateProductStatusCommand command =
                new UpdateProductStatusCommand(id, status);

        return commandGateway.send(command)
                .thenApply(result ->
                        ResponseEntity.ok("Product status updated successfully")
                );
    }

    // DELETE PRODUCT
    @DeleteMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> deleteProduct(
            @PathVariable String id) {

        DeleteProductCommand command = new DeleteProductCommand(id);

        return commandGateway.send(command)
                .thenApply(result ->
                        ResponseEntity.noContent().build()
                );
    }
}