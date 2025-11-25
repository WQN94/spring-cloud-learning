package com.example.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExampleController {
    @GetMapping("/")
    public String home() {
        return "Application is running!";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
