package com.example.multithreading_springboot_example.service;

import com.example.multithreading_springboot_example.dto.OrderRequestDto;
import com.example.multithreading_springboot_example.dto.ProcessedResult;
import com.example.multithreading_springboot_example.entity.CustomerPayment;
import com.example.multithreading_springboot_example.entity.OrderItem;
import com.example.multithreading_springboot_example.entity.RawJson;
import com.example.multithreading_springboot_example.enums.Status;
import com.example.multithreading_springboot_example.repository.CustomerPaymentRepo;
import com.example.multithreading_springboot_example.repository.OrderItemRepo;
import com.example.multithreading_springboot_example.repository.RawJsonRepo;
import com.example.multithreading_springboot_example.util.ConstantValues;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessJson {
   private final  ObjectMapper objectMapper;
   private final CustomerPaymentRepo customerPaymentRepo;
   private final OrderItemRepo orderItemRepo;
   private final RawJsonRepo rawJsonRepo;
   private final TaskExecutor taskExecutor;
//   @Async("taskExecutor")
//   public CompletableFuture<ProcessedResult> processJsonAsync(RawJson rawJson) {
//      try {
//         OrderRequestDto orderRequestDto =
//                 objectMapper.readValue(rawJson.getJson(), OrderRequestDto.class);
//
//         CustomerPayment customerPayment = buildCustomerPayment(orderRequestDto);
//         List<OrderItem> orderItems = buildOrderItems(orderRequestDto);
//
//         rawJson.setStatus(Status.PROCESSED.name());
//         return CompletableFuture.completedFuture(
//                 new ProcessedResult(rawJson, customerPayment, orderItems)
//         );
//
//      } catch (Exception e) {
//         log.error("Error while parsing JSON {}: {}", rawJson.getId(), e.getMessage(), e);
//
//         rawJson.setRetryCount(rawJson.getRetryCount() + 1);
//         if (rawJson.getRetryCount() >= 3) {
//            rawJson.setStatus(Status.PERMANENT_FAILED.name());
//         } else {
//            rawJson.setStatus(Status.FAILED.name());
//         }
//
//         return CompletableFuture.completedFuture(
//                 new ProcessedResult(rawJson, null, new ArrayList<>())
//         );
//      }
//   }
public CompletableFuture<ProcessedResult> processJsonAsync(RawJson rawJson) {
   return CompletableFuture.supplyAsync(() -> {
      try {
         OrderRequestDto orderRequestDto =
                 objectMapper.readValue(rawJson.getJson(), OrderRequestDto.class);

         CustomerPayment customerPayment = buildCustomerPayment(orderRequestDto);
         List<OrderItem> orderItems = buildOrderItems(orderRequestDto);

         rawJson.setStatus(Status.PROCESSED.name());
         return ProcessedResult.success(rawJson, customerPayment, orderItems);

      } catch (Exception e) {
         log.error("Error while parsing JSON {}: {}", rawJson.getId(), e.getMessage(), e);

         rawJson.setRetryCount(rawJson.getRetryCount() + 1);
         if (rawJson.getRetryCount() >= ConstantValues.RETRY_LIMIT) {
            rawJson.setStatus(Status.PERMANENT_FAILED.name());
         } else {
            rawJson.setStatus(Status.FAILED.name());
         }

          return ProcessedResult.failure(rawJson, "Error while parsing JSON: " + e.getMessage());
      }
   }, taskExecutor);
}





   private CustomerPayment buildCustomerPayment(OrderRequestDto dto) {
         CustomerPayment cp = new CustomerPayment();
         cp.setOrderDate(dto.getOrderDate());
         cp.setOrderStatus(dto.getStatus());
         cp.setOrderId(dto.getOrderId());

         // Customer details
         cp.setCustomerId(dto.getCustomer().getCustomerId());
         cp.setCustomerName(dto.getCustomer().getName());
         cp.setEmail(dto.getCustomer().getEmail());
         cp.setPhone(dto.getCustomer().getPhone());

         // Address
         cp.setStreet(dto.getCustomer().getAddress().getStreet());
         cp.setCity(dto.getCustomer().getAddress().getCity());
         cp.setState(dto.getCustomer().getAddress().getState());
         cp.setZipcode(dto.getCustomer().getAddress().getZipCode());
         cp.setCountry(dto.getCustomer().getAddress().getCountry());

         // Payment
         cp.setPaymentMode(dto.getPayment().getMode());
         cp.setTransactionId(dto.getPayment().getTransactionId());
         cp.setAmount(dto.getPayment().getAmount());
         cp.setCurrency(dto.getPayment().getCurrency());
         cp.setPaymentStatus(dto.getPayment().getStatus());

         // Delivery
         cp.setDeliveryPartner(dto.getDelivery().getDeliveryPartner());
         cp.setTrackingId(dto.getDelivery().getTrackingId());
         cp.setExpectedDate(dto.getDelivery().getExpectedDate());
         cp.setDeliveryStatus(dto.getDelivery().getStatus());

         return cp;
      }

      private List<OrderItem> buildOrderItems(OrderRequestDto dto) {
         List<OrderItem> items = new ArrayList<>();
         dto.getItems().forEach(i -> {
            OrderItem item = new OrderItem();
            item.setOrderId(dto.getOrderId());
            item.setCategory(i.getCategory());
            item.setQuantity(i.getQuantity());
            item.setPrice(i.getPrice());
            item.setDiscount(i.getDiscount());
            item.setProductId(i.getProductId());
            item.setProductName(i.getProductName());
            items.add(item);
         });
         return items;
      }

    public ProcessedResult processJsonInBatch(RawJson rawJson) {
        try {
            OrderRequestDto orderRequestDto =
                    objectMapper.readValue(rawJson.getJson(), OrderRequestDto.class);

            CustomerPayment customerPayment = buildCustomerPayment(orderRequestDto);
            List<OrderItem> orderItems = buildOrderItems(orderRequestDto);

            rawJson.setStatus(Status.PROCESSED.name());
            return ProcessedResult.success(rawJson, customerPayment, orderItems);

        } catch (Exception e) {
            log.error("Error while parsing JSON {}: {}", rawJson.getId(), e.getMessage(), e);

            rawJson.setRetryCount(rawJson.getRetryCount() + 1);
            if (rawJson.getRetryCount() >= ConstantValues.RETRY_LIMIT) {
                rawJson.setStatus(Status.PERMANENT_FAILED.name());
            } else {
                rawJson.setStatus(Status.FAILED.name());
            }

            return ProcessedResult.failure(rawJson, "Error while parsing JSON: " + e.getMessage());
        }
    }


//   @Async("taskExecutor")
//   @Transactional
//    public CompletableFuture<Void> processJsonAsync(RawJson rawJson) throws JsonProcessingException {
//      List<CustomerPayment> customerPaymentsToSave = new ArrayList<>();
//      List<OrderItem> orderItemsToSave = new ArrayList<>();
//
//      try{
//         processSingleJson(rawJson, customerPaymentsToSave ,orderItemsToSave);
//         if(CollectionUtils.isEmpty(customerPaymentsToSave) && CollectionUtils.isEmpty(orderItemsToSave)){
//            return new CompletableFuture<>();
//         }
//         List<CustomerPayment> customerPayments = customerPaymentRepo.saveAll(customerPaymentsToSave);
//         log.info("customerPayments saved {} ",customerPayments.size());
//         List<OrderItem> orderItems = orderItemRepo.saveAll(orderItemsToSave);
//         log.info("orderItems saved {} ",orderItems.size());
//         rawJson.setStatus(Status.PROCESSED.name());
//
//      }catch (Exception e){
//         log.error("Exception while Json Parsing {}", ExceptionUtils.getStackTrace(e));
//         rawJson.setStatus(Status.FAILED.name());
//      }finally {
//         rawJsonRepo.save(rawJson);
//      }
//    return CompletableFuture.completedFuture(null);
//   }
//   private void processSingleJson(RawJson rawJson ,List<CustomerPayment> customerPaymentsToSave ,List<OrderItem> orderItemsToSave){
//      try {
//         OrderRequestDto orderRequestDto = objectMapper.readValue(rawJson.getRawJson(), OrderRequestDto.class);
//         CustomerPayment customerPayment = new CustomerPayment();
//         OrderItem orderItem = new OrderItem();
//         //set customerPayment from OrderRequestDto
//         //set OrderDate , OrderStatus,OrderedId
//         customerPayment.setOrderDate(orderRequestDto.getOrderDate());
//         customerPayment.setOrderStatus(orderRequestDto.getStatus());
//         customerPayment.setOrderId(orderRequestDto.getOrderId());
//         //set Customer Details
//         customerPayment.setCustomerId(orderRequestDto.getCustomer().getCustomerId());
//         customerPayment.setCustomerName(orderRequestDto.getCustomer().getName());
//         customerPayment.setEmail(orderRequestDto.getCustomer().getEmail());
//         customerPayment.setPhone(orderRequestDto.getCustomer().getPhone());
//         //set Address Details
//         customerPayment.setStreet(orderRequestDto.getCustomer().getAddress().getStreet());
//         customerPayment.setCity(orderRequestDto.getCustomer().getAddress().getCity());
//         customerPayment.setState(orderRequestDto.getCustomer().getAddress().getState());
//         customerPayment.setZipcode(orderRequestDto.getCustomer().getAddress().getZipCode());
//         customerPayment.setCountry(orderRequestDto.getCustomer().getAddress().getCountry());
//
//         //set Payment details
//         customerPayment.setPaymentMode(orderRequestDto.getPayment().getMode());
//         customerPayment.setTransactionId(orderRequestDto.getPayment().getTransactionId());
//         customerPayment.setAmount(orderRequestDto.getPayment().getAmount());
//         customerPayment.setCurrency(orderRequestDto.getPayment().getCurrency());
//         customerPayment.setPaymentStatus(orderRequestDto.getPayment().getStatus());
//         //Set Delivery details
//         customerPayment.setDeliveryPartner(orderRequestDto.getDelivery().getDeliveryPartner());
//         customerPayment.setTrackingId(orderRequestDto.getDelivery().getTrackingId());
//         customerPayment.setExpectedDate(orderRequestDto.getDelivery().getExpectedDate());
//         customerPayment.setDeliveryStatus(orderRequestDto.getDelivery().getStatus());
//         customerPaymentsToSave.add(customerPayment);
//
//         //set Items Details in OrderItem
//         orderItem.setOrderId(orderRequestDto.getOrderId());
//         orderItem.setPrice(orderRequestDto.getItems().getFirst().getPrice());
//         orderItem.setCategory(orderRequestDto.getItems().getFirst().getCategory());
//         orderItem.setQuantity(orderRequestDto.getItems().getFirst().getQuantity());
//         orderItem.setPrice(orderRequestDto.getItems().getFirst().getPrice());
//         orderItem.setDiscount(orderRequestDto.getItems().getFirst().getDiscount());
//         orderItemsToSave.add(orderItem);
//      } catch (Exception e) {
//         log.error("Error while Json Parsing {}", ExceptionUtils.getStackTrace(e));
//      }
//   }

}
