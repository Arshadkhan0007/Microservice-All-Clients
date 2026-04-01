package com.example.OrderService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MS1_RestTemplate_Order_Item")
public class OrderItem {

    @Id
    @SequenceGenerator(name = "orderItemSeq", sequenceName = "MS1_Order_Item_Seq")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "orderItemSeq")
    private Integer orderItemId;
    private Integer productId;
    private String productName;
    private double priceAtPurchase;
    private int quantity;
    @ManyToOne()
    @JoinColumn(name = "order_id")
    private Order order;

}
