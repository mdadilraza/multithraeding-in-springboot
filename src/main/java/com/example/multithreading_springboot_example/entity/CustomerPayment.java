package com.example.multithreading_springboot_example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerPayment {

    @Id
    private String orderId;

    private String customerId;
    private String customerName;
    private String email;
    private String phone;

    private String street;
    private String city;
    private String state;
    private String zipcode;
    private String country;

    private LocalDateTime orderDate;

    private String paymentMode;
    private String transactionId;
    private Double amount;
    private String currency;
    private String paymentStatus;

    private String deliveryPartner;
    private String trackingId;
    private LocalDate expectedDate;
    private String deliveryStatus;

    private String orderStatus;
}

