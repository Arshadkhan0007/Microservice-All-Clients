package com.example.OrderService.dto;

import com.example.OrderService.entity.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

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
