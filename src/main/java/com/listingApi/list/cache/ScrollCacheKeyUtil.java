package com.listingApi.list.cache;

import org.springframework.stereotype.Component;

import java.util.StringJoiner;

/*
 Utility class responsible for generating unique cache keys
 for scroll pagination requests.
*/
@Component
public class ScrollCacheKeyUtil {

    private static final String PREFIX = "products:scroll";

    /*
     This method generates a deterministic cache key
     based on filter parameters and scrollId.
    */
    public String generateKey(
            String keyword,
            Double minPrice,
            Double maxPrice,
            String scrollId,
            int pageSize
    ) {

        StringJoiner joiner = new StringJoiner(":");

        joiner.add(PREFIX);

        if (keyword != null)
            joiner.add("keyword=" + keyword);

        if (minPrice != null)
            joiner.add("minPrice=" + minPrice);

        if (maxPrice != null)
            joiner.add("maxPrice=" + maxPrice);

        if (scrollId != null)
            joiner.add("scroll=" + scrollId);

        joiner.add("size=" + pageSize);

        return joiner.toString();
    }
}

/*
=====================================================
THEORY

Why custom cache keys are needed for scroll pagination?

Cursor pagination uses a scrollId which changes after every request.

Example request:

GET /products/scroll?scrollId=abc&size=10

Each request must generate a unique key because:

keyword=laptop
minPrice=1000
scrollId=abc

should not collide with

keyword=laptop
minPrice=1000
scrollId=xyz

Example Redis key:

products:scroll:keyword=laptop:minPrice=1000:scroll=abc:size=10

This ensures correct cached responses for different scroll states.

=====================================================
*/