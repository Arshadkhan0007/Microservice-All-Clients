package com.example.OrderService.client.inventoryService.configuration;

import com.example.OrderService.client.inventoryService.exception.InventoryServiceErrorHandler;
import com.example.OrderService.client.inventoryService.interceptor.AuthTokenInterceptor;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class InventoryRestTemplateConfiguration {

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate(RestTemplateBuilder builder) {

        // 1. Set up the Apache Connection Pool
        // By default, RestTemplate opens/closes a new TCP connection for every request.
        // We use Apache's PoolingHttpClientConnectionManager to keep connections alive
        // and reuse them, saving massive overhead from repeated TCP 3-way handshakes.
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(200);          // Max total connections

        // The maximum number of connections allowed to a single target host/service.
        // Crucial: If this is too low, calls to the inventory-service will bottleneck,
        // even if the overall MaxTotal (200) hasn't been reached.
        connectionManager.setDefaultMaxPerRoute(50);

        // 2. Setup Pool-Specific Timeouts (Connection Request Timeout)
        RequestConfig requestConfig = RequestConfig.custom()
                // If all 50 connections to the inventory-service are currently in use,
                // this is the maximum time a thread will wait to borrow a free connection
                // from the pool before throwing a ConnectionPoolTimeoutException.
                .setConnectionRequestTimeout(Timeout.ofSeconds(1))
                .build();

        // 3. Build the Apache HttpClient
        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .build();

        // 4. Wrap it in Spring's Request Factory
        // Spring's RestTemplate doesn't understand Apache's client natively.
        // We must wrap it in this adapter factory.
        HttpComponentsClientHttpRequestFactory factory =
                new HttpComponentsClientHttpRequestFactory(httpClient);

        return builder
                .requestFactory(() -> factory)
                .readTimeout(Duration.ofSeconds(2)) // Time to get a response from the service
                .connectTimeout(Duration.ofSeconds(2)) // Time to establish a connection
                .additionalInterceptors(new AuthTokenInterceptor())
                .errorHandler(new InventoryServiceErrorHandler())
                .build();
    }

}
