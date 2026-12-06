package ma.enset.orderservice.integration.clients;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.integration.dto.ProductDTO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final RestClient.Builder restClientBuilder;

    @Value("${services.inventory.url}")
    private String inventoryServiceUrl;

    public ProductDTO getProduct(String productId) {

        return restClientBuilder
                .baseUrl(inventoryServiceUrl)
                .build()
                .get()
                .uri("/products/{id}", productId)
                .retrieve()
                .body(ProductDTO.class);
    }
}