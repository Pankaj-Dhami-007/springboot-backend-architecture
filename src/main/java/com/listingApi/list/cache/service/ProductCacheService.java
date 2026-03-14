//package com.listingApi.list.cache.service;
//
//import com.listingApi.list.common.ScrollResponse;
//import com.listingApi.list.dto.ProductResponse;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Service;
//
//import java.time.Duration;
//
//@Service
//@RequiredArgsConstructor
//public class ProductCacheService {
//
//    private final RedisTemplate<String, Object> redisTemplate;
//
//    private static final Duration TTL = Duration.ofMinutes(5);
//
//    public ScrollResponse<ProductResponse> get(String key) {
//
//        Object value = redisTemplate.opsForValue().get(key);
//
//        if (value == null) {
//            return null;
//        }
//
//        return (ScrollResponse<ProductResponse>) value;
//    }
//
//    public void put(
//            String key,
//            ScrollResponse<ProductResponse> value
//    ) {
//
//        redisTemplate
//                .opsForValue()
//                .set(key, value, TTL);
//    }
//
//    public void evictByPattern(String pattern) {
//
//        var keys = redisTemplate.keys(pattern);
//
//        if (keys != null && !keys.isEmpty()) {
//            redisTemplate.delete(keys);
//        }
//    }
//}