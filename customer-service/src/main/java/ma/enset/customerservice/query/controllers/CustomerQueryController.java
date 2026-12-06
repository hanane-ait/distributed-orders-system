
package ma.enset.customerservice.query.controllers;

import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.queries.*;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/customers")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    // Récupérer un client par ID
    @GetMapping("/{id}")
    public CompletableFuture<Customer> getCustomerById(
            @PathVariable String id) {

        GetCustomerByIdQuery query = new GetCustomerByIdQuery(id);

        return queryGateway.query(
                query,
                ResponseTypes.instanceOf(Customer.class)
        );
    }

    // Récupérer tous les clients
    @GetMapping
    public CompletableFuture<List<Customer>> getAllCustomers() {

        GetAllCustomersQuery query = new GetAllCustomersQuery();

        return queryGateway.query(
                query,
                ResponseTypes.multipleInstancesOf(Customer.class)
        );
    }
}
