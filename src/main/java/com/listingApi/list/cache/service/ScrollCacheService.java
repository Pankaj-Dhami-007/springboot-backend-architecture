package com.listingApi.list.cache.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/*
 Service responsible for interacting with Redis manually
 using RedisTemplate.
*/
@Service
@RequiredArgsConstructor
public class ScrollCacheService {

   private final RedisTemplate<String, Object> redisTemplate;
   //private final RedisTemplate<Object, Object> redisTemplate;

    private static final Duration TTL = Duration.ofMinutes(2);

    /*
     Fetches cached data from Redis using the provided key.
    */
    public Object get(String key) {

        return redisTemplate.opsForValue().get(key);
    }

    /*
     Stores data in Redis with a defined TTL.
    */
    public void put(String key, Object value) {

        redisTemplate.opsForValue().set(key, value, TTL);
    }

}

/*
=====================================================
THEORY

RedisTemplate
-------------

RedisTemplate provides low level access to Redis commands.

It supports multiple Redis data structures:

Value → SET / GET
Hash → HSET / HGET
List → LPUSH / LRANGE
Set → SADD / SMEMBERS
ZSet → ZADD / ZRANGE

In this service we use:

opsForValue()

which corresponds to Redis string operations.

Example Redis commands executed:

SET key value EX 120
GET key

TTL is used so cached scroll responses automatically expire.

This prevents memory bloat in Redis.

=====================================================
*/