package ma.enset.orderservice.integration.clients;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.integration.dto.CustomerDTO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class CustomerClient {

    private final RestClient.Builder restClientBuilder;

    @Value("${services.customer.url}")
    private String customerServiceUrl;

    public CustomerDTO getCustomer(String customerId) {

        return restClientBuilder
                .baseUrl(customerServiceUrl)
                .build()
                .get()
                .uri("/customers/{id}", customerId)
                .retrieve()
                .body(CustomerDTO.class);
    }
}