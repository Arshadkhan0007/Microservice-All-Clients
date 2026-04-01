package com.example.OrderServiceFeignClient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDto {

    private Integer productId;
    private String productName;
    private double priceAtPurchase;
    private int quantity;

}
