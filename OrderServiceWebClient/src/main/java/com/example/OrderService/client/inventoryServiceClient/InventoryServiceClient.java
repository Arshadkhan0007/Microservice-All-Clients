package com.example.OrderService.client.inventoryServiceClient;

import com.example.OrderService.client.inventoryService.dto.ProductDto;
import com.example.OrderService.exception.ResourceNotFoundException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.ratelimiter.operator.RateLimiterOperator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class InventoryServiceClient {

    private final WebClient webClient;
    private final CircuitBreaker inventoryCircuitBreaker;
    private final RateLimiter inventoryRateLimiter;

    public InventoryServiceClient(@Qualifier("inventoryServiceWebClient") WebClient webClient, CircuitBreakerRegistry circuitBreakerRegistry, RateLimiterRegistry rateLimiterRegistry) {
        this.webClient = webClient;
        this.inventoryCircuitBreaker = circuitBreakerRegistry.circuitBreaker("INVENTORY-SERVICE");
        this.inventoryRateLimiter = rateLimiterRegistry.rateLimiter("INVENTORY-SERVICE");
    }

    public String test(String string) {
        return webClient.get()
                .uri("/product/test/{string}", string)
                .retrieve()

                // ERROR TRANSLATION (Map HTTP codes to Business Exceptions)
                // We intercept the 404 response BEFORE it hits the retry/fallback logic
                // and turn it into our custom ResourceNotFoundException.
                .onStatus(httpStatusCode -> httpStatusCode.isSameCodeAs(HttpStatus.NOT_FOUND),
                        clientResponse -> Mono.error(new ResourceNotFoundException("Not found testing successful")))
                .bodyToMono(String.class)

                // RATE LIMITER: Throttles outbound calls.
                // If we exceed 10 req/sec, throws RequestNotPermitted.
                .transformDeferred(RateLimiterOperator.of(inventoryRateLimiter))

                // LOCAL RETRY MECHANISM (Must be BEFORE the Circuit Breaker)
                // If a transient network error occurs, try again up to 3 times, waiting 2 seconds between each.
                // Do not retry if the response is 404 or if the circuit breaker has explicitly blocked it
                .retryWhen(Retry.fixedDelay(3, Duration.ofSeconds(2))
                        .filter(ex -> !(ex instanceof ResourceNotFoundException) &&
                                !(ex instanceof CallNotPermittedException)))

                // GLOBAL CIRCUIT BREAKER (Must be AFTER Retry, BEFORE Fallback)
                // Records success and failures
                .transformDeferred(CircuitBreakerOperator.of(inventoryCircuitBreaker))

                // GLOBAL FALLBACK MECHANISM (Must be LAST)
                // This is the safety net that catches any exception that falls through the cracks.
                .onErrorResume(ex -> {
                    if (ex instanceof ResourceNotFoundException) {
                        return Mono.error(ex);
                    } else if (ex instanceof CallNotPermittedException) {
                        log.error("CIRCUIT BREAKER OPEN: Fast-failing without making network call.");
                    } else if (ex instanceof RequestNotPermitted) {
                        log.error("RATE LIMIT EXCEEDED: Throttling traffic to Inventory Service.");
                    }
                    log.error("INVENTORY-SERVICE: Network call failed, reason: {}", ex.getMessage());
                    return Mono.just("Fallback response");
                })
                .block();
    }

    public List<ProductDto> getAllProductsById(List<Integer> productIdList) {
        return webClient.method(HttpMethod.POST)
                .uri("/product/all/by-id")
                .bodyValue(productIdList)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND),
                        response -> Mono.error(new ResourceNotFoundException("Products not found in inventory")))
                .bodyToFlux(ProductDto.class)
                .collectList()
                .transformDeferred(RateLimiterOperator.of(inventoryRateLimiter))
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2))
                        .filter(ex -> !(ex instanceof ResourceNotFoundException) &&
                                !(ex instanceof CallNotPermittedException)))

                .transformDeferred(CircuitBreakerOperator.of(inventoryCircuitBreaker))

                .onErrorResume(ex -> {
                    if (ex instanceof ResourceNotFoundException) {
                        return Mono.error(ex);
                    } else if (ex instanceof CallNotPermittedException) {
                        log.error("CIRCUIT BREAKER OPEN: Fast-failing without making network call.");
                    } else if (ex instanceof RequestNotPermitted) {
                        log.error("RATE LIMIT EXCEEDED: Throttling traffic to Inventory Service.");
                    }
                    log.error("INVENTORY-SERVICE: Network call failed, reason: {}", ex.getMessage());
                    return Mono.just(List.of(new ProductDto(0, "Fallback name", 0, 0, 0)));
                })
                .block();
    }

    public void updateInventory(Map<Integer, Integer> itemMap) {
        webClient.put()
                .uri("/product/")
                .bodyValue(itemMap)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND),
                        response -> Mono.error(new ResourceNotFoundException("Product not found to update")))
                .bodyToMono(Void.class)
                .transformDeferred(RateLimiterOperator.of(inventoryRateLimiter))
                .retryWhen(Retry.fixedDelay(3, Duration.ofSeconds(2))
                        .filter(ex -> !(ex instanceof ResourceNotFoundException))
                        .filter(ex -> !(ex instanceof CallNotPermittedException)))

                .transformDeferred(CircuitBreakerOperator.of(inventoryCircuitBreaker))
                .onErrorResume(ex -> {
                    if (ex instanceof ResourceNotFoundException) {
                        return Mono.error(ex);
                    } else if (ex instanceof CallNotPermittedException) {
                        log.error("CIRCUIT BREAKER OPEN: Fast-failing without making network call.");
                    } else if (ex instanceof RequestNotPermitted) {
                        log.error("RATE LIMIT EXCEEDED: Throttling traffic to Inventory Service.");
                    }
                    log.error("INVENTORY-SERVICE: Network call failed, reason: {}", ex.getMessage());
                    return Mono.empty();
                })
                .block();
    }

}