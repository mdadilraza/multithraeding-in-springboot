package com.example.multithreading_springboot_example.repository;
import com.example.multithreading_springboot_example.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderItemRepo extends JpaRepository<OrderItem , Integer> {
}
