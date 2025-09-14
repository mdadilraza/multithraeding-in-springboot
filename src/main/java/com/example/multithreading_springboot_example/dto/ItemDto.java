package com.example.multithreading_springboot_example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemDto {
    @JsonProperty("productId")
    private String productId;
    @JsonProperty("productName")
    private String productName;
    @JsonProperty("category")
    private String category;
    @JsonProperty("quantity")
    private int quantity;
    @JsonProperty("price")
    private double price;
    @JsonProperty("discount")
    private double discount;
}
