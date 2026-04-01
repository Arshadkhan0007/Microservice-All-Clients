package com.example.OrderService.client.inventoryService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {

    private Integer productId;
    private String productName;
    private double productPrice;
    private int productRating;
    private int units;

}
