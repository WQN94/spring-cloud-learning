package com.example.userservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    @GetMapping("/test")
    public String test() {
        return "Test Controller Works!";
    }

    @GetMapping("/")
    public String home() {
        return "User Service Home - IT WORKS!";
    }

    @GetMapping("/health")
    public String health() {
        return "Health Check OK";
    }
}
