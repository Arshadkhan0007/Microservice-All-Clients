package com.example.OrderService.controller;

import com.example.OrderService.dto.OrderRequestDto;
import com.example.OrderService.dto.OrderResponseDto;
import com.example.OrderService.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order/rest-template")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping("/")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<OrderResponseDto> createOrder(@RequestBody @Valid List<OrderRequestDto> requestDtoList) {
        return new ResponseEntity<>(service.createOrder(requestDtoList), HttpStatus.OK);
    }

    @GetMapping("/user")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<OrderResponseDto>> getOrdersByUsername() {
        return new ResponseEntity<>(service.getOrderByUsername(), HttpStatus.OK);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<OrderResponseDto> getOrderByOrderId(@PathVariable int orderId) {
        return new ResponseEntity<>(service.getOrderById(orderId), HttpStatus.OK);
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        return new ResponseEntity<>(service.getAllOrders(), HttpStatus.OK);
    }

    @GetMapping("/test/{string}")
    public ResponseEntity<String> test(@PathVariable String string) {
        return new ResponseEntity<>(service.test(string), HttpStatus.OK);
    }

}
