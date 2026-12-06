
package ma.enset.customerservice.query.handlers;

import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.queries.*;
import ma.enset.customerservice.query.repositories.CustomerRepository;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerQueryHandler {

    private final CustomerRepository customerRepository;

    public CustomerQueryHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Rechercher un client par ID
    @QueryHandler
    public Customer handle(GetCustomerByIdQuery query) {

        return customerRepository.findById(query.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found")
                );
    }

    // Récupérer tous les clients
    @QueryHandler
    public List<Customer> handle(GetAllCustomersQuery query) {

        return customerRepository.findAll();
    }
}
