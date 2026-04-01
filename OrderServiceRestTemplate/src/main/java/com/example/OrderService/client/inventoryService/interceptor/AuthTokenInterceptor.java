package com.example.OrderService.client.inventoryService.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

@Slf4j
public class AuthTokenInterceptor implements ClientHttpRequestInterceptor {


    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest incomingRequest = attributes.getRequest();
            String authHeader = incomingRequest.getHeader(HttpHeaders.AUTHORIZATION);
            if(authHeader != null) {
                request.getHeaders().add(HttpHeaders.AUTHORIZATION, authHeader);
                log.info("token has been attached to the header");
            }
        }
        return execution.execute(request, body);
    }
}
