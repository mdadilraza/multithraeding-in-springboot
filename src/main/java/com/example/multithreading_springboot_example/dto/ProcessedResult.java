package com.example.multithreading_springboot_example.dto;

import com.example.multithreading_springboot_example.entity.CustomerPayment;
import com.example.multithreading_springboot_example.entity.OrderItem;
import com.example.multithreading_springboot_example.entity.RawJson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedResult {
    private boolean success;
    private String message;
    private RawJson rawJson;
    private CustomerPayment customerPayment;
    private List<OrderItem> orderItems;

    public static ProcessedResult success(RawJson rawJson, CustomerPayment cp, List<OrderItem> items) {
        return ProcessedResult.builder()
                .success(true)
                .message("Processed successfully")
                .rawJson(rawJson)
                .customerPayment(cp)
                .orderItems(items)
                .build();
    }

    public static ProcessedResult failure(RawJson rawJson, String message) {
        ProcessedResult result = new ProcessedResult();
        result.setSuccess(false);
        result.setMessage(message);
        result.setRawJson(rawJson);
        return result;
    }
}
