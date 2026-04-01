package com.example.ProductService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MS_Product")
public class Product {

    @Id
    @SequenceGenerator(name = "productSeq", sequenceName = "MS_Product_Seq", initialValue = 101)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "productSeq")
    private int productId;
    private String productName;
    private double productPrice;
    private int productRating;
    private int units;

}
