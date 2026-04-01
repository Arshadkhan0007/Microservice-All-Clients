package com.example.OrderServiceFeignClient.client.InventoryService;

import com.example.OrderServiceFeignClient.exception.ResourceNotFoundException;
import com.example.OrderServiceFeignClient.response.ErrorResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class CustomErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper;
    private final ErrorDecoder errorDecoder = new Default();

    public CustomErrorDecoder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Exception decode(String s, Response response) {
        log.info("ORDER-SERVICE: CustomErrorDecoder has been invoked");
        return switch (response.status()){
            case 404 -> handle404(response);
            default -> errorDecoder.decode(s, response);
        };
    }

    private Exception handle404(Response response) {
        return new ResourceNotFoundException(extractMessage(response));
    }

    private String extractMessage(Response response) {

        if (response.body() == null) {
            return "No error body available (Status: " + response.status() + ")";
        }

        try(InputStream in = response.body().asInputStream()) {
            return objectMapper.readValue(in, ErrorResponseDto.class).getMessage();
        } catch (IOException e) {
            log.info("Error message couldn't be extracted");
            return response.status() + "";
        }
    }

}
