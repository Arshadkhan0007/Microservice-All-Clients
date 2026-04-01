package com.example.OrderService.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDto {

    @NotNull(message = "product ID must be provided")
    private Integer productId;
    @NotNull(message = "product quantity must be provided")
    private int productQuantity;

}
