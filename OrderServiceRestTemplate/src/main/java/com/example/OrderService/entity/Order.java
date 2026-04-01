package com.example.OrderService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MS1_RestTemplate_Order")
public class Order {

    @Id
    @SequenceGenerator(name = "orderSeq", sequenceName = "MS1_Order_Seq")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "orderSeq")
    private Integer orderId;
    private String username;
    private int totalNoOfItems;
    @OneToMany(mappedBy = "order", orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
    private double totalPrice;

}
