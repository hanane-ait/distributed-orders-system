package ma.enset.inventoryservice.command.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import ma.enset.inventoryservice.command.commands.CreateCategoryCommand;
import ma.enset.inventoryservice.command.commands.UpdateCategoryCommand;
import ma.enset.inventoryservice.command.commands.DeleteCategoryCommand;
import ma.enset.inventoryservice.command.dto.CreateCategoryRequest;
import ma.enset.inventoryservice.command.dto.UpdateCategoryRequest;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryCommandController {

    private final CommandGateway commandGateway;

    // CREATE CATEGORY
    @PostMapping
    public CompletableFuture<ResponseEntity<String>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {

        String id = UUID.randomUUID().toString();

        CreateCategoryCommand command = new CreateCategoryCommand(
                id,
                request.getName(),
                request.getDescription()
        );

        return commandGateway.send(command)
                .thenApply(result ->
                        ResponseEntity.status(HttpStatus.CREATED).body(id)
                );
    }

    // UPDATE CATEGORY
    @PutMapping("/{id}")
    public CompletableFuture<ResponseEntity<String>> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody UpdateCategoryRequest request) {

        UpdateCategoryCommand command = new UpdateCategoryCommand(
                id,
                request.getName(),
                request.getDescription()
        );

        return commandGateway.send(command)
                .thenApply(result ->
                        ResponseEntity.ok("Category updated successfully")
                );
    }

    // DELETE CATEGORY
    @DeleteMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> deleteCategory(
            @PathVariable String id) {

        DeleteCategoryCommand command = new DeleteCategoryCommand(id);

        return commandGateway.send(command)
                .thenApply(result ->
                        ResponseEntity.noContent().build()
                );
    }
}