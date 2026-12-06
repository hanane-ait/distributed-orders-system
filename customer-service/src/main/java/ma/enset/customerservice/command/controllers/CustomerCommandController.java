
package ma.enset.customerservice.command.controllers;

import ma.enset.customerservice.command.commands.*;
import ma.enset.customerservice.command.dto.*;

import jakarta.validation.Valid;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/customers")
public class CustomerCommandController {

    private final CommandGateway commandGateway;

    public CustomerCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // Créer un client
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompletableFuture<String> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {

        String id = UUID.randomUUID().toString();

        CreateCustomerCommand command = new CreateCustomerCommand(
                id,
                request.getName(),
                request.getAddress(),
                request.getEmail(),
                request.getPhone()
        );

        return commandGateway.send(command);
    }

    // Modifier un client
    @PutMapping("/{id}")
    public CompletableFuture<Void> updateCustomer(
            @PathVariable String id,
            @Valid @RequestBody UpdateCustomerRequest request) {

        UpdateCustomerCommand command = new UpdateCustomerCommand(
                id,
                request.getName(),
                request.getAddress(),
                request.getEmail(),
                request.getPhone()
        );

        return commandGateway.send(command);
    }

    // Supprimer un client
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public CompletableFuture<Void> deleteCustomer(@PathVariable String id) {

        DeleteCustomerCommand command = new DeleteCustomerCommand(id);

        return commandGateway.send(command);
    }
}
