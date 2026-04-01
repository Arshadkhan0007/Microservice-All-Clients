package com.example.OrderService.client.inventoryServiceClient.configuration;

import com.example.OrderService.client.inventoryServiceClient.filters.WebClientFilters;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.concurrent.TimeUnit;


@Configuration
public class WebClientConfiguration {

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient inventoryServiceWebClient(WebClient.Builder webClientBuilder) {

        // 1. CONNECTION POOLING (ConnectionProvider)
        // Prevents our app from opening infinite connections to the target service.
        ConnectionProvider provider = ConnectionProvider.builder("inventory-service-pool")
                .maxConnections(50)                                 // Max 50 concurrent connections
                .pendingAcquireTimeout(Duration.ofSeconds(5))       // Wait max 5 seconds for a free connection
                .maxIdleTime(Duration.ofSeconds(20))                // Close connection if idle for 20 seconds
                .maxLifeTime(Duration.ofMinutes(5))                 // Force recycle connection after 5 minutes
                .evictInBackground(Duration.ofSeconds(10))          // Clean up dead connections every 10 seconds
                .build();

        // 2. TIMEOUT CONFIGURATION (HttpClient)
        // Prevents our app from hanging indefinitely if the target service is slow/dead.
        HttpClient httpClient = HttpClient.create(provider)
                // CONNECT TIMEOUT: Max time to establish the initial TCP connection (10 seconds).
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 10000)
                // RESPONSE TIMEOUT: Max time to wait for the server to send the full HTTP response (10 seconds).
                .responseTimeout(Duration.ofSeconds(10))
                .doOnConnected(connection ->
                        // READ TIMEOUT: Max time between individual packets of data being received.
                        connection.addHandlerLast(new ReadTimeoutHandler(10, TimeUnit.SECONDS))
                                // WRITE TIMEOUT: Max time between individual packets of data being sent out.
                                .addHandlerLast(new WriteTimeoutHandler(10, TimeUnit.SECONDS)));

        // 3. MEMORY LIMITS (ExchangeStrategies)
        // Spring defaults to a tiny 256KB buffer for incoming payloads.
        // We increase this to 10MB to prevent DataBufferLimitException on large JSON arrays.
        final int size = 10 * 1024 * 1024;
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(clientCodecConfigurer -> clientCodecConfigurer.defaultCodecs().maxInMemorySize(size))
                .build();

        // 4. CLIENT ASSEMBLY
        // Putting all the pieces together into the final WebClient bean.
        return webClientBuilder
                .clone() // .clone() ensures we don't accidentally mutate the global singleton builder.
                .baseUrl("http://INVENTORY-SERVICE/api")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .exchangeStrategies(strategies)
                .filters(exchangeFilterFunctions -> {
                    exchangeFilterFunctions.add(WebClientFilters.addAuthHeader());
                    exchangeFilterFunctions.add(WebClientFilters.logRequest());
                    exchangeFilterFunctions.add(WebClientFilters.logResponse());
                })
                .build();
    }

}
