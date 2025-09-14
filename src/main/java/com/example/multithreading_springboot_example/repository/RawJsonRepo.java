package com.example.multithreading_springboot_example.repository;

import com.example.multithreading_springboot_example.entity.RawJson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RawJsonRepo extends JpaRepository<RawJson ,Integer> {
    List<RawJson> findByStatusOrderByReceivedDateTimeAsc(String status, Pageable pageable);
    Page<RawJson> findByStatusInAndRetryCountLessThanOrderByReceivedDateTimeAsc(
            List<String> statuses,
            int retryCount,
            Pageable pageable
    );
}
