package com.example.multithreading_springboot_example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryDto {
    @JsonProperty("deliveryPartner")
    private String deliveryPartner;
    @JsonProperty("trackingId")
    private String trackingId;
    @JsonProperty("expectedDate")
    private LocalDate expectedDate;
    @JsonProperty("status")
    private String status;

}
