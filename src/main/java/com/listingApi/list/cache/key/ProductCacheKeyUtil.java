//package com.listingApi.list.cache.key;
//
//import org.springframework.stereotype.Component;
//
//import java.util.StringJoiner;
//
//@Component
//public class ProductCacheKeyUtil {
//
//    private static final String PREFIX = "products:scroll";
//
//    public String generateScrollCacheKey(
//            String keyword,
//            Double minPrice,
//            Double maxPrice,
//            String scrollId,
//            int pageSize,
//            String sortBy,
//            String direction
//    ) {
//
//        StringJoiner joiner = new StringJoiner(":");
//        joiner.add(PREFIX);
//
//        addIfNotNull(joiner, "keyword", keyword);
//        addIfNotNull(joiner, "minPrice", minPrice);
//        addIfNotNull(joiner, "maxPrice", maxPrice);
//        addIfNotNull(joiner, "scrollId", scrollId);
//
//        joiner.add("pageSize=" + pageSize);
//        joiner.add("sort=" + sortBy);
//        joiner.add("dir=" + direction);
//
//        return joiner.toString();
//    }
//
//    public String generateScrollCachePattern() {
//        return PREFIX + ":*";
//    }
//
//    private void addIfNotNull(
//            StringJoiner joiner,
//            String key,
//            Object value
//    ) {
//        if (value != null) {
//            joiner.add(key + "=" + value);
//        }
//    }
//}