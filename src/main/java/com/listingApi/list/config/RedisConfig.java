package com.listingApi.list.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/*
 This configuration class enables Spring's cache abstraction.

 When @EnableCaching is added, Spring creates proxy objects
 around beans where caching annotations are used.

 Spring Boot automatically configures:

 1️⃣ RedisConnectionFactory
 2️⃣ RedisCacheManager (used by @Cacheable)
 3️⃣ RedisTemplate (used for manual Redis operations)

 So we do NOT need to manually define RedisTemplate or RedisCacheManager
 unless we want custom behaviour.
*/
@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        RedisCacheConfiguration config =
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(5)) // cache TTL
                        .serializeKeysWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(new StringRedisSerializer())
                        )
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(RedisSerializer.json())
                        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory
    ) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();

        template.setConnectionFactory(connectionFactory);

        /*
         KEY SERIALIZER

         Converts String keys into byte format for Redis storage.
         Example key:

         product:scroll:keyword=laptop:size=10
        */
        template.setKeySerializer(new StringRedisSerializer());

        /*
         VALUE SERIALIZER

         Converts Java objects into JSON before storing in Redis.

         Example object:
         ScrollResponse<ProductResponse>

         will be stored as JSON in Redis.
        */
        template.setValueSerializer(RedisSerializer.json());

        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(RedisSerializer.json());

        template.afterPropertiesSet();

        return template;
    }
}

/*
=====================================================
THEORY

@EnableCaching
---------------
This annotation activates Spring's caching mechanism.

When a method is annotated with:
@Cacheable
@CacheEvict
@Caching

Spring intercepts the method call using AOP proxy.

Flow:

Client
   ↓
Controller
   ↓
Service Method (@Cacheable)
   ↓
Spring Cache Proxy
   ↓
RedisCacheManager
   ↓
Redis

If data exists in Redis → returned immediately.

If not → method executes → result stored in Redis.

=====================================================
*/







//
//package com.listingApi.list.config;
//
//import org.springframework.cache.annotation.EnableCaching;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import org.springframework.data.redis.cache.RedisCacheConfiguration;
//import org.springframework.data.redis.cache.RedisCacheManager;
//
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//
//import org.springframework.data.redis.core.RedisTemplate;
//
//import org.springframework.data.redis.serializer.RedisSerializationContext;
//import org.springframework.data.redis.serializer.RedisSerializer;
//import org.springframework.data.redis.serializer.StringRedisSerializer;
//
//import java.time.Duration;
//
///*
// This configuration class enables Spring's caching mechanism
// and also defines custom Redis configuration.
//
// We override default serializers so Redis stores JSON
// instead of Java binary serialization.
//
// Benefits of JSON serialization:
//
// ✔ Human readable Redis data
// ✔ Language independent
// ✔ Smaller payload
// ✔ Easier debugging
//*/
//@Configuration
//@EnableCaching
//public class RedisConfig {
//
//    /*
//     Custom RedisTemplate bean.
//
//     This template will be used when RedisTemplate<String,Object>
//     is injected anywhere in the application.
//
//     Example usage:
//     redisTemplate.opsForValue().set(key,value)
//    */
//    @Bean
//    public RedisTemplate<String, Object> redisTemplate(
//            RedisConnectionFactory connectionFactory
//    ) {
//
//        RedisTemplate<String, Object> template = new RedisTemplate<>();
//
//        template.setConnectionFactory(connectionFactory);
//
//        /*
//         KEY SERIALIZER
//
//         Converts String keys into byte format for Redis storage.
//         Example key:
//
//         product:scroll:keyword=laptop:size=10
//        */
//        template.setKeySerializer(new StringRedisSerializer());
//
//        /*
//         VALUE SERIALIZER
//
//         Converts Java objects into JSON before storing in Redis.
//
//         Example object:
//         ScrollResponse<ProductResponse>
//
//         will be stored as JSON in Redis.
//        */
//        template.setValueSerializer(RedisSerializer.json());
//
//        template.setHashKeySerializer(new StringRedisSerializer());
//        template.setHashValueSerializer(RedisSerializer.json());
//
//        template.afterPropertiesSet();
//
//        return template;
//    }
//
//    /*
//     Custom RedisCacheManager configuration.
//
//     This manager is used internally by Spring when
//     @Cacheable annotations are used.
//
//     Without this configuration Spring uses default
//     JDK serialization which stores binary data.
//    */
//    @Bean
//    public RedisCacheManager cacheManager(
//            RedisConnectionFactory connectionFactory
//    ) {
//
//        RedisCacheConfiguration config = RedisCacheConfiguration
//                .defaultCacheConfig()
//
//                /*
//                 Cache TTL
//                 All cached entries will expire after 5 minutes
//                */
//                .entryTtl(Duration.ofMinutes(5))
//
//                /*
//                 Serialize cache keys as Strings
//                */
//                .serializeKeysWith(
//                        RedisSerializationContext.SerializationPair
//                                .fromSerializer(new StringRedisSerializer())
//                )
//
//                /*
//                 Serialize cache values as JSON
//                */
//                .serializeValuesWith(
//                        RedisSerializationContext.SerializationPair
//                                .fromSerializer(RedisSerializer.json())
//                );
//
//        return RedisCacheManager
//                .builder(connectionFactory)
//                .cacheDefaults(config)
//                .build();
//    }
//}
//
///*
//=====================================================
//THEORY
//=====================================================
//
//1️⃣ What @EnableCaching does
//
//@EnableCaching activates Spring's caching abstraction.
//
//When Spring finds annotations like:
//
//@Cacheable
//@CacheEvict
//@Caching
//
//it creates a proxy around the method.
//
//Flow:
//
//Client
//   ↓
//Controller
//   ↓
//Service Method (@Cacheable)
//   ↓
//Spring Cache Proxy
//   ↓
//RedisCacheManager
//   ↓
//Redis
//
//If cache exists → returned directly
//If cache missing → method executed → result stored in Redis
//
//
//=====================================================
//2️⃣ Default Redis behaviour (WITHOUT custom configuration)
//=====================================================
//
//Spring Boot auto config creates RedisTemplate internally.
//
//Default serializer used:
//
//JdkSerializationRedisSerializer
//
//Example stored value in Redis:
//
//\xAC\xED\x00\x05sr\x00...
//
//This is binary data.
//
//Problems:
//
//• Not readable in Redis CLI
//• Java dependent format
//• Difficult debugging
//• Larger memory footprint
//
//
//=====================================================
//3️⃣ With custom JSON serializer (OUR CONFIG)
//=====================================================
//
//We override serialization using:
//
//RedisSerializer.json()
//
//Example stored Redis value:
//
//{
// "items":[
//   {
//     "id":1,
//     "name":"Laptop",
//     "price":55000
//   }
// ],
// "scrollId":"abc123",
// "hasNext":true,
// "pageSize":10
//}
//
//Benefits:
//
//✔ Human readable
//✔ Smaller size
//✔ Easy debugging
//✔ Language independent
//
//
//=====================================================
//4️⃣ When do we create custom RedisTemplate?
//=====================================================
//
//Custom RedisTemplate is required when:
//
//CASE 1 — JSON serialization needed
//CASE 2 — Using Redis hashes
//CASE 3 — Using Redis streams
//CASE 4 — Pub/Sub messaging
//CASE 5 — Multiple Redis templates
//CASE 6 — Custom TTL or serialization logic
//
//
//=====================================================
//5️⃣ Difference in Redis stored data
//=====================================================
//
//WITHOUT CUSTOM SERIALIZER
//
//Redis CLI:
//
//GET product:1
//
//Output:
//
//\xAC\xED\x00\x05sr\x00...
//
//
//WITH JSON SERIALIZER
//
//Redis CLI:
//
//GET product:1
//
//Output:
//
//{
// "id":1,
// "name":"Laptop",
// "price":50000
//}
//
//
//=====================================================
//6️⃣ If we add custom RedisTemplate
//   do we need to change service code?
//=====================================================
//
//NO.
//
//Service code remains SAME.
//
//Example service code:
//
//redisTemplate.opsForValue().set(key,value);
//
//redisTemplate.opsForValue().get(key);
//
//Spring will automatically inject the custom
//RedisTemplate bean defined in this configuration.
//
//
//=====================================================
//7️⃣ Summary
//=====================================================
//
//RedisTemplate
//  → Used for manual Redis operations
//  → Example: scroll caching
//
//RedisCacheManager
//  → Used by @Cacheable annotations
//
//Both share same RedisConnectionFactory
//and use JSON serialization defined here.
//
//=====================================================
//*/