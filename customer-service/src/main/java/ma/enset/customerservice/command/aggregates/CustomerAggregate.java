
package ma.enset.customerservice.command.aggregates;

import ma.enset.customerservice.command.commands.*;
import ma.enset.customerservice.command.events.*;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CustomerAggregate {

    @AggregateIdentifier
    private String id;

    private String name;
    private String address;
    private String email;
    private String phone;

    // Constructeur obligatoire pour Axon
    public CustomerAggregate() {
    }

    // Commande de création
    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {

        if (command.getId() == null || command.getId().isBlank()) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        AggregateLifecycle.apply(
                new CustomerCreatedEvent(
                        command.getId(),
                        command.getName(),
                        command.getAddress(),
                        command.getEmail(),
                        command.getPhone()
                )
        );
    }

    // Commande de modification
    @CommandHandler
    public void handle(UpdateCustomerCommand command) {

        if (id == null) {
            throw new IllegalStateException("Customer does not exist");
        }

        AggregateLifecycle.apply(
                new CustomerUpdatedEvent(
                        command.getId(),
                        command.getName(),
                        command.getAddress(),
                        command.getEmail(),
                        command.getPhone()
                )
        );
    }

    // Commande de suppression
    @CommandHandler
    public void handle(DeleteCustomerCommand command) {

        if (id == null) {
            throw new IllegalStateException("Customer does not exist");
        }

        AggregateLifecycle.apply(
                new CustomerDeletedEvent(command.getId())
        );

        AggregateLifecycle.markDeleted();
    }

    // Reconstruction de l'état après création
    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    // Reconstruction de l'état après modification
    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    // Reconstruction de l'état après suppression
    @EventSourcingHandler
    public void on(CustomerDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }
}
