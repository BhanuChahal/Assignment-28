package com.example.orderservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class OrderController {

    @GetMapping("/orders")
    public List<Map<String, Object>> orders() {
        return List.of(
                Map.of("id", 1001, "userId", 1, "total", 199.99, "status", "CREATED"),
                Map.of("id", 1002, "userId", 2, "total", 49.50, "status", "SHIPPED")
        );
    }
}
