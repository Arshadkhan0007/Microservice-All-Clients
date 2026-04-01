package com.example.ProductService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDto {

    private Integer productId;
    private String productName;
    private double productPrice;
    private int productRating;
    private int units;

}
