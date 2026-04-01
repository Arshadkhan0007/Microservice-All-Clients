package com.example.OrderServiceFeignClient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDto {

    private Integer orderId;
    private String username;
    private int totalNoOfItems;
    private double totalPrice;
    private List<OrderItemDto> items;

}
