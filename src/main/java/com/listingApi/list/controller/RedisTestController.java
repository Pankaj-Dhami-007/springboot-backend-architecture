package com.listingApi.list.controller;

import com.listingApi.list.service.RedisTestService;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/redis")
@AllArgsConstructor
public class RedisTestController {

    private StringRedisTemplate redisTemplate;
    private RedisTestService redisTestService;

    /*
       Redis connection test
    */
    @GetMapping("/test")
    public String testConnection() {
        try {
            redisTemplate.opsForValue().set("test-key", "Redis is working!");
            String value = redisTemplate.opsForValue().get("test-key");
            return " Redis connected! Value: " + value;
        } catch (Exception e) {
            return " Redis connection failed: " + e.getMessage();
        }
    }

    @GetMapping("/cache/{name}")
    public String cacheExample(@PathVariable String name) {

        return redisTestService.getData(name);
    }

}