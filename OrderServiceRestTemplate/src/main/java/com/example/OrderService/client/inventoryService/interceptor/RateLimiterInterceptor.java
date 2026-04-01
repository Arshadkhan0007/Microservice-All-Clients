package com.example.OrderService.client.inventoryService.interceptor;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

@Slf4j
public class RateLimiterInterceptor implements ClientHttpRequestInterceptor {

    private final RateLimiter rateLimiter;

    public RateLimiterInterceptor(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        try {
            RateLimiter.waitForPermission(rateLimiter);
            return execution.execute(request, body);
        } catch (RequestNotPermitted ex) {
            log.warn("Client-side rate limit exceeded for URI: {}", request.getURI());
            throw new RuntimeException("Rate limit exceeded for outbound request to Inventory Service", ex);
        }
    }
}
