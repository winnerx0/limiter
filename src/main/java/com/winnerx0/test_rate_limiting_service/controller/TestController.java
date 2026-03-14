package com.winnerx0.test_rate_limiting_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("test")
    public ResponseEntity<String> test(){
        return ResponseEntity.ok("this is a test");
    }
}
