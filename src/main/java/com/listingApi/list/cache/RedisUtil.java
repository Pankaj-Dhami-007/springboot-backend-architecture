//package com.listingApi.list.cache;
//
//import org.springframework.stereotype.Component;
//
//import java.util.StringJoiner;
//
//@Component
//public class RedisUtil {
//
//    public static final String SCROLL_CACHE_PRIFIX = "products:scroll";
//
//    public String generateScrollCacheKey(){
//
//    }
//
//    public String generateScrollCachePattern(){
//        return SCROLL_CACHE_PRIFIX + ":*";
//    }
//    private void addIfNotNull(
//            StringJoiner joiner,
//            String key,
//            Object value)
//    {
//
//        if(value != null){
//            joiner.add(key + "=" + value);
//        }
//    }
//}
