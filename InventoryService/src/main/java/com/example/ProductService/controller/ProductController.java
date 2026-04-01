package com.example.ProductService.controller;

import com.example.ProductService.dto.ProductRequestDto;
import com.example.ProductService.dto.ProductResponseDto;
import com.example.ProductService.exception.ResourceNotFoundException;
import com.example.ProductService.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<ProductResponseDto>> getAllProducts() {
        log.info("Attempting to access all the products");
        return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK);
    }

    @PostMapping("/all/by-id")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<ProductResponseDto>> getAllProductsById(@RequestBody List<Integer> productIdList) {
        return new ResponseEntity<>(service.getAllProductsById(productIdList), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable int id) {
        return new ResponseEntity<>(service.getProductById(id), HttpStatus.OK);
    }

    @PutMapping("/")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity updateInventory(@RequestBody Map<Integer, Integer> itemMap) {
        service.updateInventory(itemMap);
        return ResponseEntity.ok().build();
    }

//    @PostMapping("/")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<String> addProduct(@RequestBody List<ProductRequestDto> requestDtoList) {
//        return new ResponseEntity<>(service.addProducts(requestDtoList), HttpStatus.CREATED);
//    }

    @GetMapping("/test/{string}")
    public ResponseEntity<String> test(@PathVariable String string) {

        log.info("Testing; String: {}", string);

        return switch (string) {
            case "NF" -> throw new ResourceNotFoundException("Not Found Testing");
            case "EX" -> throw new IllegalArgumentException("Exception Testing");
            default -> new ResponseEntity<>("Successful Response", HttpStatus.OK);
        };
    }
}
