package com.example.multithreading_springboot_example.repository;

import com.example.multithreading_springboot_example.entity.CustomerPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerPaymentRepo extends JpaRepository<CustomerPayment ,Integer> {
}
