package com.example.ProductService.exception;

import com.example.ProductService.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponse(
                LocalDateTime.now(clock),
                HttpStatus.NOT_FOUND.value(),
                "NOT_FOUND",
                request.getRequestURI(),
                ex.getMessage()
        ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request) {
        HashMap<String, String> errors = new HashMap<>();
        Set<String> collect = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> errors.put(error.getField(), error.getDefaultMessage()))
                .collect(Collectors.toSet());
        return new ResponseEntity<>(new ErrorResponse(
                LocalDateTime.now(clock),
                HttpStatus.BAD_REQUEST.value(),
                "BAD_REQUEST",
                request.getRequestURI(),
                collect.toString()
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({AuthenticationException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> handleSecurityExceptions(Exception ex, HttpServletRequest request) {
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

        return new ResponseEntity<>(new ErrorResponse(
                LocalDateTime.now(clock),
                status.value(),
                errorType,
                request.getRequestURI(),
                ex.getMessage()
        ), status);
    }

    @ExceptionHandler(InsufficientInventoryException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientInventory(InsufficientInventoryException ex, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponse(
                LocalDateTime.now(clock),
                HttpStatus.CONFLICT.value(),
                "INSUFFICIENT_INVENTORY",
                request.getRequestURI(),
                ex.getMessage()
        ), HttpStatus.CONFLICT);
    }

}
