package com.example.DeviceManagement.controller;

import com.example.DeviceManagement.service.TestNeo4jService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    private final TestNeo4jService service;

    public TestController(TestNeo4jService service) {
        this.service = service;
    }

    @GetMapping("/test-neo4j")
    public String test(){
        return service.testConnection();
    }
}
