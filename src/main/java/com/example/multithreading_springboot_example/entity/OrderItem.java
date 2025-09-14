package com.example.multithreading_springboot_example.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // auto-generated

    private String orderId; // foreign key reference

    private String productId;
    private String productName;
    private String category;

    private Integer quantity;
    private Double price;
    private Double discount;
}

