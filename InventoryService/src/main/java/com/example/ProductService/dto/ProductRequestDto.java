package com.example.ProductService.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequestDto {

    @NotNull(message = "product name cannot be null")
    @NotBlank(message = "product name cannot be blank")
    private String productName;

    @NotNull(message = "product name cannot be null")
    @Min(value = 0, message = "price cannot be negative")
    private double productPrice;

    @NotNull(message = "number of units cannot be zero")
    @Min(value = 1, message = "number of units must be at least 1")
    private int units;

}
