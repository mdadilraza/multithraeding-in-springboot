package com.example.multithreading_springboot_example.controller;

import com.example.multithreading_springboot_example.service.SchedulerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TestController {
    private final SchedulerService schedulerService;
    @PostMapping("/raw-json")
    public ResponseEntity<String> rawJsonListener(@RequestBody String json){
        schedulerService.rawJsonListener(json);
        return ResponseEntity.ok("json Listen successfully ");
    }
}
