package com.example.OrderService.client.inventoryService;

import com.example.OrderService.client.inventoryService.dto.ProductDto;
import com.example.OrderService.exception.ResourceNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class InventoryServiceClient {

    private final RestTemplate restTemplate;
    private final String BASE_URL = "http://INVENTORY-SERVICE/api";

    public InventoryServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "INVENTORY-SERVICE", fallbackMethod = "getAllProductsByIdFallback")
    @Retry(name = "INVENTORY-SERVICE")
    public List<ProductDto> getAllProductsById(List<Integer> productIdList) {
        URI uri = UriComponentsBuilder.fromUriString(BASE_URL)
                .path("/product/all/by-id")
                .build()
                .toUri();

        HttpEntity<List<Integer>> entity = new HttpEntity<>(productIdList, null);
        return restTemplate.exchange(
                uri,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<List<ProductDto>>() {}
        ).getBody();
    }

    @CircuitBreaker(name = "INVENTORY-SERVICE", fallbackMethod = "updateInventoryFallback")
    @Retry(name = "INVENTORY-SERVICE")
    public void updateInventory(Map<Integer, Integer> itemMap) {
        URI uri = UriComponentsBuilder.fromUriString(BASE_URL)
                .path("/product/")
                .build()
                .toUri();

        HttpEntity<Map<Integer, Integer>> entity = new HttpEntity<>(itemMap, null);

        restTemplate.exchange(
                uri,
                HttpMethod.PUT,
                entity,
                String.class
        );
    }

    @CircuitBreaker(name = "INVENTORY-SERVICE", fallbackMethod = "testFallback")
    @Retry(name = "INVENTORY-SERVICE")
    public String test(String string) {
        URI uri = UriComponentsBuilder.fromUriString(BASE_URL)
                .path("/product/test/{string}")
                .buildAndExpand(string)
                .toUri();

        HttpEntity<Void> entity = new HttpEntity<>(null, null);

        return restTemplate.exchange(
                uri,
                HttpMethod.GET,
                null,
                String.class
        ).getBody();
    }

    // Fallback Methods
    public List<ProductDto> getAllProductsByIdFallback(List<Integer> productIdList, Throwable ex) {
        log.error("INVENTORY-SERVICE: Fallback has been invoked, Exception: {}, reason: {}", ex.getClass().getName(),ex.getMessage());
        if(ex instanceof ResourceNotFoundException)  {
            throw (ResourceNotFoundException) ex;
        }
        return List.of(new ProductDto(0, "Fallback name", 0, 0, 0));
    }

    public void updateInventoryFallback(Map<Integer, Integer> itemMap, Throwable ex) {
        log.error("INVENTORY-SERVICE: Fallback has been invoked, Exception: {}, reason: {}", ex.getClass().getName(),ex.getMessage());
        if(ex instanceof ResourceNotFoundException)  {
            throw (ResourceNotFoundException) ex;
        }
    }

    public String testFallback(String string, Throwable ex) {
        log.error("INVENTORY-SERVICE: Fallback has been invoked, Exception: {}, reason: {}", ex.getClass().getName(),ex.getMessage());
        if(ex instanceof ResourceNotFoundException)  {
            throw (ResourceNotFoundException) ex;
        }
        return "Fallback response";
    }

}
