package com.example.multithreading_springboot_example.util;

import com.example.multithreading_springboot_example.dto.ProcessedResult;
import com.example.multithreading_springboot_example.entity.CustomerPayment;
import com.example.multithreading_springboot_example.entity.OrderItem;
import com.example.multithreading_springboot_example.entity.RawJson;
import com.example.multithreading_springboot_example.repository.CustomerPaymentRepo;
import com.example.multithreading_springboot_example.repository.OrderItemRepo;
import com.example.multithreading_springboot_example.repository.RawJsonRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResultPersister {

    private final CustomerPaymentRepo customerPaymentRepo;
    private final OrderItemRepo orderItemRepo;
    private final RawJsonRepo rawJsonRepo;

    @Transactional
    public void persistResults(List<ProcessedResult> results) {
        try {
            // Extract entities
            List<CustomerPayment> customers = results.stream()
                    .map(ProcessedResult::getCustomerPayment)
                    .filter(Objects::nonNull)
                    .toList();

            List<OrderItem> items = results.stream()
                    .flatMap(r -> r.getOrderItems().stream())
                    .toList();

            List<RawJson> updatedRawJsons = results.stream()
                    .map(ProcessedResult::getRawJson)
                    .toList();

            // Save in batch
            customerPaymentRepo.saveAll(customers);
            orderItemRepo.saveAll(items);
            rawJsonRepo.saveAll(updatedRawJsons);

            log.info("Persisted batch: {} customers, {} items, {} rawJsons",
                    customers.size(), items.size(), updatedRawJsons.size());
        } catch (Exception ex) {
            log.error("Persist batch failed: {}", ex.getMessage(), ex);
            throw ex; // rollback transaction
        }
    }
}

