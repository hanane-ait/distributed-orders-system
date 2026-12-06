
package ma.enset.customerservice.query.handlers;

import ma.enset.customerservice.command.events.*;
import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.repositories.CustomerRepository;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CustomerProjection {

    private final CustomerRepository customerRepository;

    public CustomerProjection(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Après la création d'un client
    @EventHandler
    @Transactional
    public void on(CustomerCreatedEvent event) {

        Customer customer = new Customer(
                event.getId(),
                event.getName(),
                event.getAddress(),
                event.getEmail(),
                event.getPhone()
        );

        customerRepository.save(customer);
    }

    // Après la modification d'un client
    @EventHandler
    @Transactional
    public void on(CustomerUpdatedEvent event) {

        Customer customer = customerRepository.findById(event.getId())
                .orElseThrow(() ->
                        new IllegalStateException("Customer not found in projection")
                );

        customer.setName(event.getName());
        customer.setAddress(event.getAddress());
        customer.setEmail(event.getEmail());
        customer.setPhone(event.getPhone());

        customerRepository.save(customer);
    }

    // Après la suppression d'un client
    @EventHandler
    @Transactional
    public void on(CustomerDeletedEvent event) {
        customerRepository.deleteById(event.getId());
    }
}
