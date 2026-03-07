package com.listingApi.list.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheck {


    /*
    about this project
    pagination
    filter
    search
    category filter (one to many && many to many)
    index aware design
    clean architecture
    caching
     */
    @GetMapping("/health-check")
    public String healthCheck(){
        return "ok";
    }
}
