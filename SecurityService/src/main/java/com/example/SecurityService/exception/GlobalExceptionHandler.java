package com.example.SecurityService.exception;

import com.example.SecurityService.response.ErrorResponseDto;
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
                "RESOURCE NOT FOUND",
                request.getRequestURI(),
                ex.getMessage()
        ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidRefreshToken(InvalidRefreshTokenException ex, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponseDto(
                LocalDateTime.now(clock),
                HttpStatus.BAD_REQUEST.value(),
                "INVALID REFRESH TOKEN",
                request.getRequestURI(),
                ex.getMessage()
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({AuthenticationException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponseDto> handleSecurityExceptions(Exception ex, HttpServletRequest request) {

        int httpStatus;
        String errorType;

        if(ex instanceof AuthenticationException) {
            httpStatus = HttpStatus.UNAUTHORIZED.value();
            errorType = "UNAUTHORIZED";
        } else if (ex instanceof AccessDeniedException) {
            httpStatus = HttpStatus.FORBIDDEN.value();
            errorType = "FORBIDDEN";
        } else {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR.value();
            errorType = "INTERNAL SERVER ERROR";
        }

        return new ResponseEntity<>(new ErrorResponseDto(
                LocalDateTime.now(clock),
                httpStatus,
                errorType,
                request.getRequestURI(),
                ex.getMessage()

        ), HttpStatus.valueOf(httpStatus));
    }

}
