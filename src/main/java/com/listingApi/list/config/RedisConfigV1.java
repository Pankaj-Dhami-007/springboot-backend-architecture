//package com.listingApi.list.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.cache.annotation.EnableCaching;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
//import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.data.redis.serializer.StringRedisSerializer;
//import redis.clients.jedis.JedisPoolConfig;
//
//@Configuration  // Tells Spring: "This class has bean definitions"
//@EnableCaching  // Turns on caching feature (@Cacheable, @CacheEvict etc)
//public class RedisConfig {
//
//    // ---------- PROPERTIES (Values coming from application.yml) ----------
//
//    @Value("${spring.data.redis.host}")
//    private String redisHost;  // Redis server address (like localhost)
//
//    @Value("${spring.data.redis.port}")
//    private int redisPort;      // Redis server port (default: 6379)
//
//    @Value("${spring.data.redis.timeout}")
//    private int redisTimeout;   // How long to wait before giving up (milliseconds)
//
//    @Value("${spring.data.redis.jedis.pool.max-active:10}")
//    private int maxActive;      // Max connections open at same time
//
//    @Value("${spring.data.redis.jedis.pool.max-idle:5}")
//    private int maxIdle;        // Max connections just sitting idle
//
//    @Value("${spring.data.redis.jedis.pool.min-idle:1}")
//    private int minIdle;        // Min connections always kept ready
//
//    // ---------- JedisPoolConfig ----------
//    /**
//     * WHAT IT DOES: Configures the connection pool
//     * WHY NEEDED?: Creating new connections is expensive. Pool reuses them.
//     * USED BY: RedisConnectionFactory
//     *
//     * Think of it like a cab stand:
//     * - maxActive = Total cabs available (10)
//     * - maxIdle = Cabs waiting idle (5)
//     * - minIdle = Minimum cabs always ready (1)
//     * - testOnBorrow = Check cab before giving to customer
//     */
//    @Bean
//    public JedisPoolConfig jedisPoolConfig() {
//        JedisPoolConfig poolConfig = new JedisPoolConfig();
//        poolConfig.setMaxTotal(maxActive);     // Max 10 connections total
//        poolConfig.setMaxIdle(maxIdle);        // 5 can stay idle
//        poolConfig.setMinIdle(minIdle);        // Keep at least 1 ready
//        poolConfig.setTestOnBorrow(true);      // Test connection before using
//        poolConfig.setTestOnReturn(true);      // Test when returning to pool
//        return poolConfig;
//    }
//
//    // ---------- RedisConnectionFactory ----------
//    /**
//     *  WHAT IT DOES: Creates actual connection to Redis server
//     *  WHY NEEDED?: Without connection, can't talk to Redis
//     *  USED BY: redisTemplate and stringRedisTemplate
//     *
//     * This is like the actual phone line to Redis:
//     * - Has the number (host + port)
//     * - Uses the pool settings from above
//     * - Makes the physical connection
//     */
//    @Bean
//    public RedisConnectionFactory redisConnectionFactory(JedisPoolConfig jedisPoolConfig) {
//        // Set Redis server address
//        RedisStandaloneConfiguration redisStandaloneConfiguration =
//                new RedisStandaloneConfiguration(redisHost, redisPort);
//
//        // Create connection factory with pool
//        return new JedisConnectionFactory(redisStandaloneConfiguration);
//    }
//
//    // ---------- RedisTemplate<String, Object> ----------
//    /**
//     *  WHAT IT DOES: Gives you easy methods to work with Redis
//     *  WHY NEEDED?: Without this, you'd write complex low-level code
//     *  USED BY: Your services/controllers
//     *
//     * Think of this as your remote control for Redis:
//     * - opsForValue() → SET/GET commands
//     * - opsForList() → LPUSH/LRANGE commands
//     * - opsForHash() → HSET/HGET commands
//     */
//    @Bean
//    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
//        RedisTemplate<String, Object> template = new RedisTemplate<>();
//
//        // Tell it which Redis to connect to
//        template.setConnectionFactory(connectionFactory);
//
//        //  KEY SERIALIZER: Converts your String keys to bytes
//        // Redis stores everything as bytes. This handles the conversion.
//        // Example: "user:123" → [byte data]
//        template.setKeySerializer(new StringRedisSerializer());
//
//        // VALUE SERIALIZER: Converts your Objects to bytes
//        // Example: User object → [byte data]
//        template.setValueSerializer(new StringRedisSerializer());
//
//        // Note: StringRedisSerializer only works for Strings
//        // For complex objects, you'd need JSON serializer
//
//        return template;
//    }
//
//    // ---------- BEAN 4: StringRedisTemplate ----------
//    /**
//     * WHAT IT DOES: Special version just for Strings
//     * WHY NEEDED?: 90% of the time you just store simple strings (OTP, tokens)
//     * USED BY: Services doing simple key-value string operations
//     *
//     * Think of this as the simple remote with only basic buttons:
//     * - Perfect for OTP: set("otp:email", "123456")
//     * - Perfect for tokens: set("token:123", "xyzabc")
//     * - No complexity of objects
//     */
//    @Bean
//    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
//        // This automatically uses String serializer for both key and value
//        return new StringRedisTemplate(connectionFactory);
//    }
//}
//
///*
//
//// WITHOUT SERIALIZER:
//redisTemplate.opsForValue().set("name", "John");
//// Problem: Redis doesn't understand "name" or "John" directly
//// It only understands 0s and 1s (bytes)
//
//// WITH SERIALIZER:
//template.setKeySerializer(new StringRedisSerializer());
//template.setValueSerializer(new StringRedisSerializer());
//
//// Now when you do:
//redisTemplate.opsForValue().set("name", "John");
//// What happens:
//// Step 1: "name" (String) → Serializer → [101 110 97 109] (Bytes) → Sent to Redis
//// Step 2: "John" (String) → Serializer → [74 111 104 110] (Bytes) → Sent to Redis
//// Step 3: Redis stores the bytes
//
//// When you GET:
//String name = redisTemplate.opsForValue().get("name");
//// Step 1: Redis returns [74 111 104 110] (Bytes)
//// Step 2: Serializer converts bytes back → "John" (String)
//// Step 3: You get your String back!
// */