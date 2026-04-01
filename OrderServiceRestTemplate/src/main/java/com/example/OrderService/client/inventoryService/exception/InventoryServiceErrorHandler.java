package com.example.OrderService.client.inventoryService.exception;

import com.example.OrderService.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResponseErrorHandler;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.Charset;

@Slf4j
@Component
public class InventoryServiceErrorHandler implements ResponseErrorHandler {

    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        return response.getStatusCode().is4xxClientError() || response.getStatusCode().is5xxServerError();
    }

    @Override
    public void handleError(URI url, HttpMethod method, ClientHttpResponse response) throws IOException {
        HttpStatusCode statusCode = response.getStatusCode();
        String errorBody = StreamUtils.copyToString(response.getBody(), Charset.defaultCharset());

        log.error("Error occurred during {} request to {}. Status: {} - Body: {}",
                method, url, statusCode, errorBody);

        // 1. Intercept the 404 and throw your custom exception!
        if (statusCode == HttpStatus.NOT_FOUND) {
            log.warn("Resource not found at {}: {}", url, errorBody);
            throw new ResourceNotFoundException("Inventory resource not found!");
        }

        // 2. For all other errors, throw standard Spring exceptions
        //    so Resilience4j can catch them and apply retries/circuit breakers.
        if (statusCode.is5xxServerError()) {
            throw HttpServerErrorException.create(statusCode, response.getStatusText(), response.getHeaders(), errorBody.getBytes(), Charset.defaultCharset());
        } else if (statusCode.is4xxClientError()) {
            throw HttpClientErrorException.create(statusCode, response.getStatusText(), response.getHeaders(), errorBody.getBytes(), Charset.defaultCharset());
        }
    }
}
