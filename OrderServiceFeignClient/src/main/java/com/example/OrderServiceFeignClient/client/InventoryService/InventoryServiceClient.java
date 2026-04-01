package com.example.OrderServiceFeignClient.client.InventoryService;

import com.example.OrderServiceFeignClient.exception.ResourceNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryServiceClient {

    @GetMapping("/api/product/test/{string}")
    @CircuitBreaker(name = "INVENTORY-SERVICE", fallbackMethod = "testFallback")
    @Retry(name = "INVENTORY-SERVICE", fallbackMethod = "testFallback")
    @RateLimiter(name = "INVENTORY-SERVICE", fallbackMethod = "testFallback")
    ResponseEntity<String> test(@PathVariable String string);

    default ResponseEntity<String> testFallback(String string, Throwable ex) {

        return new ResponseEntity<>("Fallback response", HttpStatus.OK);
    }

    @PostMapping("/api/product/all/by-id")
    @CircuitBreaker(name = "INVENTORY-SERVICE", fallbackMethod = "getAllProductsByIdFallback")
    @Retry(name = "INVENTORY-SERVICE", fallbackMethod = "getAllProductsByIdFallback")
    @RateLimiter(name = "INVENTORY-SERVICE", fallbackMethod = "getAllProductsByIdFallback")
    ResponseEntity<List<ProductDto>> getAllProductsById(@RequestBody List<Integer> productIdList);

    default ResponseEntity<List<ProductDto>> getAllProductsByIdFallback(List<Integer> productIdList, Throwable ex) {
        System.err.printf("INVENTORY-SERVICE: Fallback has been invoked while retrieving products by ID, Exception: %s, reason: %s \n", ex.getClass().getName(),ex.getMessage());
        if(ex instanceof ResourceNotFoundException)  {
            throw (ResourceNotFoundException) ex;
        }
        return new ResponseEntity<>(List.of(new ProductDto(0, "Fallback", 0.0, 0, 0)), HttpStatus.OK);
    }

    @PutMapping("/api/product/")
    @CircuitBreaker(name = "INVENTORY-SERVICE", fallbackMethod = "updateInventoryFallback")
    @Retry(name = "INVENTORY-SERVICE", fallbackMethod = "updateInventoryFallback")
    @RateLimiter(name = "INVENTORY-SERVICE", fallbackMethod = "updateInventoryFallback")
    ResponseEntity<Void> updateInventory(@RequestBody Map<Integer, Integer> itemMap);

    default ResponseEntity updateInventoryFallback(Map<Integer, Integer> itemMap, Throwable ex) {
        System.err.printf("INVENTORY-SERVICE: Fallback has been invoked, Exception: %s, reason: %s \n", ex.getClass().getName(),ex.getMessage());
        if(ex instanceof ResourceNotFoundException)  {
            throw (ResourceNotFoundException) ex;
        }
        return new ResponseEntity<>(List.of(new ProductDto(0, "Fallback", 0.0, 0, 0)), HttpStatus.OK);
    }

}
