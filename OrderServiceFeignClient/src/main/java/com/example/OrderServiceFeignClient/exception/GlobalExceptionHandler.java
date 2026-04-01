package com.example.OrderServiceFeignClient.exception;

import com.example.OrderServiceFeignClient.response.ErrorResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Clock;
import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponseDto(
                LocalDateTime.now(clock),
                HttpStatus.NOT_FOUND.value(),
                "NOT_FOUND",
                request.getRequestURI(),
                ex.getMessage()
        ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({AuthenticationException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponseDto> handleSecurityExceptions(Exception ex, HttpServletRequest request) {
        HttpStatus status;
        String errorType;

        if (ex instanceof AuthenticationException) {
            status = HttpStatus.UNAUTHORIZED;
            errorType = "UNAUTHORIZED";
        } else if (ex instanceof AccessDeniedException) {
            status = HttpStatus.FORBIDDEN;
            errorType = "FORBIDDEN";
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            errorType = "INTERNAL_SERVER_ERROR";
        }

        return new ResponseEntity<>(new ErrorResponseDto(
                LocalDateTime.now(clock),
                status.value(),
                errorType,
                request.getRequestURI(),
                ex.getMessage()
        ), status);
    }

}
