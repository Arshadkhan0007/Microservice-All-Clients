package com.example.OrderServiceFeignClient.client.InventoryService;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {
    private int productId;
    private String productName;
    private double productPrice;
    private int productRating;
    private int units;
}
