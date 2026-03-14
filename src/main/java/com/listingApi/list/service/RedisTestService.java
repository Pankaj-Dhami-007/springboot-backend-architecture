package com.listingApi.list.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RedisTestService {

    /*
     Simple caching example

     First call -> method executes
     Second call -> Redis returns cached result
   */
    @Cacheable(value = "simpleCache", key = "#name")
    public String getData(String name) {

        log.info("CACHE MISS -> Method executed for name: {}", name);

        return "Hello " + name + " from database/service";
    }
}
