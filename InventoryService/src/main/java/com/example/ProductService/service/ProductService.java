package com.example.ProductService.service;

import com.example.ProductService.dto.ProductRequestDto;
import com.example.ProductService.dto.ProductResponseDto;
import com.example.ProductService.entity.Product;
import com.example.ProductService.exception.InsufficientInventoryException;
import com.example.ProductService.exception.ResourceNotFoundException;
import com.example.ProductService.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public ProductService(ProductRepository productRepository, ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
    }

    public List<ProductResponseDto> getAllProducts() {
        log.info("Accessing all products");
        return toDtoList(productRepository.findAll());
    }

    public List<ProductResponseDto> getAllProductsById(List<Integer> productIdList) {
        return toDtoList(productRepository.findAllById(productIdList));
    }

    public ProductResponseDto getProductById(int productId) {
        return modelMapper.map(productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product with ID: " + productId + " doesn't exist")), ProductResponseDto.class);
    }

    public void updateInventory(Map<Integer, Integer> itemMap) {

        log.info("Updating inventory");
        log.info(itemMap.toString());

        for (Map.Entry<Integer, Integer> elem : itemMap.entrySet()) {
            Integer productId = elem.getKey();
            Integer quantity = elem.getValue();
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product with ID: " + productId + " does not exist"));
            if ((product.getUnits() - quantity) >= 0) {
                product.setUnits(product.getUnits() - quantity);
                productRepository.save(product);
            } else {
                throw new InsufficientInventoryException(productId + " | required: " + quantity + " | available: " + product.getUnits());
            }
        }
    }

//    public String addProducts(List<ProductRequestDto> requestDtoList) {
//        productRepository.saveAll(requestDtoList.stream()
//                .map(requestDto -> new Product(0, requestDto.getProductName(), 24.99, new Random().nextInt(5) + 1, requestDto.getUnits()))
//                .collect(Collectors.toSet()));
//        return requestDtoList.size() + " products have been added successfully";
//    }

    private List<ProductResponseDto> toDtoList(List<Product> productList) {
        Type listType = new TypeToken<List<ProductResponseDto>>() {
        }.getType();
        return modelMapper.map(productList, listType);
    }

    private Set<Product> toEntitySet(List<ProductRequestDto> productRequestDtoList) {
        Type setType = new TypeToken<Set<Product>>() {
        }.getType();
        return modelMapper.map(productRequestDtoList, setType);
    }
}
