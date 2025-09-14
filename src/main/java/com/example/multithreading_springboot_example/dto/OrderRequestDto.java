package com.example.multithreading_springboot_example.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDto {
   @JsonProperty("orderId")
    private String orderId;
   @JsonProperty("customer")
    private CustomerDto customer;
    @JsonProperty("orderDate")
    private LocalDateTime orderDate;
    @JsonProperty("payment")
    private PaymentDto payment;
    @JsonProperty("items")
    private List<ItemDto> items;
    @JsonProperty("delivery")
    private DeliveryDto delivery;
    @JsonProperty("status")
    private String status;
}

