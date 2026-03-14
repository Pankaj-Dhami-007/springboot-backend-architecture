package com.listingApi.list.cache;

/*
 This class contains all cache names used in the application.

 Keeping cache names in one place avoids:
 - hardcoded strings
 - typos
 - duplication
*/
public class CacheConstants {

    public static final String PRODUCT_SEARCH_CACHE = "productSearchCache";

    public static final String PRODUCT_FILTER_CACHE = "productFilterCache";

    public static final String PRODUCT_LIST_CACHE = "productListCache";

}

/*
=====================================================
THEORY

Cache Names
-----------

In Spring caching, every cached data belongs to a cache name.

Example:

@Cacheable(value = "productSearchCache")

Redis will internally store entries like:

productSearchCache::key

Benefits of centralized cache constants:

✔ easy maintenance
✔ consistent naming
✔ avoids duplication
✔ improves readability

=====================================================
*/