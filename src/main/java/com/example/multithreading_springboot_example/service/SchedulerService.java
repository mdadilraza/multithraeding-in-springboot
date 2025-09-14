package com.example.multithreading_springboot_example.service;

import com.example.multithreading_springboot_example.dto.ProcessedResult;
import com.example.multithreading_springboot_example.entity.CustomerPayment;
import com.example.multithreading_springboot_example.entity.OrderItem;
import com.example.multithreading_springboot_example.entity.RawJson;
import com.example.multithreading_springboot_example.enums.Status;
import com.example.multithreading_springboot_example.repository.CustomerPaymentRepo;
import com.example.multithreading_springboot_example.repository.OrderItemRepo;
import com.example.multithreading_springboot_example.repository.RawJsonRepo;
import com.example.multithreading_springboot_example.util.ConstantValues;
import com.example.multithreading_springboot_example.util.ResultPersister;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ThreadPoolExecutor;

@Service
@Slf4j
@RequiredArgsConstructor
public class SchedulerService {
    private final RawJsonRepo rawJsonRepo;
    private final ProcessJson processJson;
    private final CustomerPaymentRepo customerPaymentRepo;
    private final OrderItemRepo orderItemRepo;
    private final TaskExecutor taskExecutor;
    private final ResultPersister persistResults;

    //@Scheduled(cron = "0 */1 * * * *")
    public void rawJsonListener(String rawJson){
        log.info("entered into rawJsonListener()");
//        String rawJson = """
//                {
//                  "orderId": "ORD123456",
//                  "customer": {
//                    "customerId": "CUST789",
//                    "name": "Rahul Sharma",
//                    "email": "rahul.sharma@example.com",
//                    "phone": "+91-9876543210",
//                    "address": {
//                      "street": "123 MG Road",
//                      "city": "Bangalore",
//                      "state": "Karnataka",
//                      "zipcode": "560001",
//                      "country": "India"
//                    }
//                  },
//                  "orderDate": "2025-09-13T10:30:00",
//                  "payment": {
//                    "mode": "CREDIT_CARD",
//                    "transactionId": "TXN56789",
//                    "amount": 5499.75,
//                    "currency": "INR",
//                    "status": "SUCCESS"
//                  },
//                  "items": [
//                    {
//                      "productId": "P1001",
//                      "productName": "Samsung Galaxy S24",
//                      "category": "Mobile",
//                      "quantity": 1,
//                      "price": 49999.0,
//                      "discount": 5000.0
//                    },
//                    {
//                      "productId": "P1002",
//                      "productName": "Boat Airdopes 441",
//                      "category": "Electronics",
//                      "quantity": 2,
//                      "price": 1999.0,
//                      "discount": 200.0
//                    }
//                  ],
//                  "delivery": {
//                    "deliveryPartner": "BlueDart",
//                    "trackingId": "BL123456789",
//                    "expectedDate": "2025-09-15",
//                    "status": "IN_TRANSIT"
//                  },
//                  "status": "CONFIRMED"
//                }
//
//                """;
        RawJson build = RawJson.builder()
                .json(rawJson)
                .receivedDateTime(LocalDateTime.now())
                .status(Status.PENDING.name())
                .build();
        RawJson save = rawJsonRepo.save(build);
        log.info("save raw json with id {}", save.getId());

    }
  @Scheduled(cron = "0 */5 * * * *")
    public void extractJsonScheduler() {
        List<RawJson> rawJsons = rawJsonRepo
                .findByStatusInAndRetryCountLessThanOrderByReceivedDateTimeAsc(
                        List.of(Status.PENDING.name(), Status.FAILED.name()),//find pending nd failed
                        ConstantValues.RETRY_LIMIT,  // retry limit
                        PageRequest.of(0,ConstantValues.NO_OF_MESSAGES)
                ).getContent();
        log.info("{} no rawJsons to extract  ",rawJsons.size());
        if (ObjectUtils.isEmpty(rawJsons)) {
            log.info("No pending message to process");
            return;
        }

        rawJsons.forEach(msg -> msg.setStatus(Status.IN_PROGRESS.name()));
        rawJsonRepo.saveAll(rawJsons);

        List<CompletableFuture<ProcessedResult>> futures = rawJsons.stream()
                .map(processJson::processJsonAsync)
                .toList();

//        List<ProcessedResult> results = futures.stream()
//                .map(CompletableFuture::join)
//                .toList();
      List<ProcessedResult> results = futures.stream()
              .map(future -> {
                  try {
                      return future.join();
                  } catch (CompletionException ex) {
                      log.error("Async task failed: {}", ex.getMessage(), ex);
                      return null;
                  }
              })
              .filter(Objects::nonNull)
              .toList();

// Split into entities
      List<CustomerPayment> customers = results.stream()
              .filter(ProcessedResult::isSuccess)   // ✅ only successful ones
              .map(ProcessedResult::getCustomerPayment)
              .filter(Objects::nonNull)
              .toList();

      List<OrderItem> items = results.stream()
              .filter(ProcessedResult::isSuccess)   // ✅ only successful ones
              .flatMap(r -> r.getOrderItems().stream())
              .toList();

      List<RawJson> updatedRawJsons = results.stream()
              .map(ProcessedResult::getRawJson)    // ✅ includes both success + failed
              .toList();

// Save in batch
      customerPaymentRepo.saveAll(customers);
      orderItemRepo.saveAll(items);
      rawJsonRepo.saveAll(updatedRawJsons);
      if (taskExecutor instanceof ThreadPoolTaskExecutor executor) {
          ThreadPoolExecutor pool = executor.getThreadPoolExecutor();

          log.info("ThreadPool Stats -> Active: {}, PoolSize: {}, CorePool: {}, MaxPool: {}, Queue: {}",
                  pool.getActiveCount(),
                  pool.getPoolSize(),
                  pool.getCorePoolSize(),
                  pool.getMaximumPoolSize(),
                  pool.getQueue().size());
      }


      log.info("Batch completed: {} customers, {} items, {} rawJsons updated",
                customers.size(), items.size(), updatedRawJsons.size());
    }

    @Scheduled(cron = "0 */7 * * * *")  // every 5 min
    public void businessLogicScheduler() {
        log.info("Starting business logic...");

        // Example: Fetch data from CustomerPayment & OrderItem
        List<CustomerPayment> payments = customerPaymentRepo.findAll();
        List<OrderItem> items = orderItemRepo.findAll();

        // Apply business rules here
        log.info("Processing business rules for {} payments and {} items",
                payments.size(), items.size());
    }

    @Scheduled(cron = "0 */2 * * * *")
    public void extractJsonSchedulerBatchPerThread() {
        List<RawJson> rawJsons = rawJsonRepo
                .findByStatusInAndRetryCountLessThanOrderByReceivedDateTimeAsc(
                        List.of(Status.PENDING.name(), Status.FAILED.name()),
                        ConstantValues.RETRY_LIMIT,
                        PageRequest.of(0, ConstantValues.NO_OF_MESSAGES)
                ).getContent();

        if (rawJsons.isEmpty()) {
            log.info("No pending messages to process");
            return;
        }

        rawJsons.forEach(msg -> msg.setStatus(Status.IN_PROGRESS.name()));
        rawJsonRepo.saveAll(rawJsons);

        int chunkSize = 10; // 🔹 one thread handles 10 JSONs
        List<List<RawJson>> chunks = partition(rawJsons, chunkSize);

        // Run each chunk in parallel
        List<CompletableFuture<List<ProcessedResult>>> futures = chunks.stream()
                .map(chunk -> CompletableFuture.supplyAsync(() ->
                                chunk.stream()
                                        .map(processJson::processJsonInBatch) // 🔹 sync per JSON
                                        .toList(),
                        taskExecutor
                ))
                .toList();

        // Flatten results
        List<ProcessedResult> results = futures.stream()
                .flatMap(f -> f.join().stream())
                .toList();

        persistResults.persistResults(results);
    }

    private List<List<RawJson>> partition(List<RawJson> list, int size) {
        List<List<RawJson>> parts = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            parts.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return parts;
    }

    @Scheduled(cron = "0 */2 * * * *")
    public void extractJsonSchedulerHybrid() {
        List<RawJson> rawJsons = rawJsonRepo
                .findByStatusInAndRetryCountLessThanOrderByReceivedDateTimeAsc(
                        List.of(Status.PENDING.name(), Status.FAILED.name()),
                        ConstantValues.RETRY_LIMIT,
                        PageRequest.of(0, ConstantValues.NO_OF_MESSAGES)
                ).getContent();

        if (rawJsons.isEmpty()) {
            log.info("No pending  messages to process");
            return;
        }

        rawJsons.forEach(msg -> msg.setStatus(Status.IN_PROGRESS.name()));
        rawJsonRepo.saveAll(rawJsons);

        // 1 JSON = 1 task
        List<CompletableFuture<ProcessedResult>> futures = rawJsons.stream()
                .map(processJson::processJsonAsync)
                .toList();

        // Process results in batches
        int batchSize = 20;
        List<ProcessedResult> buffer = new ArrayList<>();

        for (CompletableFuture<ProcessedResult> f : futures) {
            try {
                ProcessedResult result = f.join();
                if (result != null) {
                    buffer.add(result);
                }
            } catch (Exception ex) {
                log.error("Task failed: {}", ex.getMessage());
            }

            if (buffer.size() >= batchSize) {
                flushBatch(buffer);
                buffer.clear();
            }
        }

        // flush remaining
        if (!buffer.isEmpty()) {
            flushBatch(buffer);
        }

        log.info("Hybrid batch completed");
    }

    private void flushBatch(List<ProcessedResult> results) {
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

        customerPaymentRepo.saveAll(customers);
        orderItemRepo.saveAll(items);
        rawJsonRepo.saveAll(updatedRawJsons);

        log.info("Flushed {} customers, {} items, {} rawJsons",
                customers.size(), items.size(), updatedRawJsons.size());
    }




//    public void extractJsonScheduler()  {
//        List<RawJson> rawJsons = rawJsonRepo.findByStatusOrderByReceivedDateTimeAsc(Status.PENDING.name(),
//                PageRequest.of(0, ConstantValues.NO_OF_MESSAGES));
//        if(ObjectUtils.isEmpty(rawJsons)){
//            log.info("No pending message to process");
//            return;
//        }
//        rawJsons.forEach(message -> message.setStatus(Status.IN_PROGRESS.name()));
//        List<RawJson> lockedJson = rawJsonRepo.saveAll(rawJsons);
//        log.info("Changed {} no of messages status from pending to In-Progress" ,lockedJson.size());
//        List<CompletableFuture<Void>> list = rawJsons.stream()
//                .map(rawJson -> processJson.processJsonAsync(rawJson)
//                        .exceptionally(ex->{
//                            log.error("Error in processing ");
//                            return null;
//                        })
//
//                })
//                .toList();
//        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
//        log.info("Json Processed successfully");
//
//    }
}
