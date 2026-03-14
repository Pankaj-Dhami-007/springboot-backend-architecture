package com.listingApi.list.service;

import com.listingApi.list.common.PageResponse;
import com.listingApi.list.common.ScrollResponse;
import com.listingApi.list.dto.CreateProductRequest;
import com.listingApi.list.dto.ProductResponse;
import com.listingApi.list.entity.Product;
import com.listingApi.list.mapper.ProductMapper;
import com.listingApi.list.repository.ProductRepository;
import com.listingApi.list.specification.ProductSpecification;
import com.listingApi.list.util.ScrollCursorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.listingApi.list.cache.CacheConstants;
import com.listingApi.list.cache.ScrollCacheKeyUtil;
import com.listingApi.list.cache.service.ScrollCacheService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ScrollCacheService scrollCacheService;
    private final ScrollCacheKeyUtil scrollCacheKeyUtil;

    /*
   When a product is created, previously cached
   product lists may become outdated.

   So we clear related caches using @CacheEvict.
  */
    @Caching(
            evict = {
                    @CacheEvict(value = CacheConstants.PRODUCT_SEARCH_CACHE, allEntries = true),
                    @CacheEvict(value = CacheConstants.PRODUCT_FILTER_CACHE, allEntries = true),
                    @CacheEvict(value = CacheConstants.PRODUCT_LIST_CACHE, allEntries = true)
            }
    )
    @Override
    public ProductResponse createProduct(CreateProductRequest request) {

        Product product = ProductMapper.toEntity(request);

        Product savedProduct = productRepository.save(product);

        return ProductMapper.toResponse(savedProduct);
    }

    @Override
    public List<ProductResponse> getAllProducts() {

        List<Product> products = productRepository.findAll();

        return products
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Override
    public Page<ProductResponse> getProducts(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Product> productPage = productRepository.findAll(pageable);

        return productPage.map(ProductMapper::toResponse);
    }

    @Override
    public PageResponse<ProductResponse> getProductsWithSorting(
            int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage = productRepository.findAll(pageable);
        List<ProductResponse> items = productPage
                .map(ProductMapper::toResponse)
                .getContent();

        return PageResponse.<ProductResponse>builder()
                .items(items)
                .page(productPage.getNumber())
                .size(productPage.getSize())
                .totalItems(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .build();
    }

    /*
  This method caches search results. Cache key is generated using method parameters.
  If the same request comes again, data will be returned directly from Redis.
 */
    @Cacheable(
            value = CacheConstants.PRODUCT_SEARCH_CACHE,
            key = "#keyword + '-' + #page + '-' + #size + '-' + #sortBy + '-' + #direction"
    )
    @Override
    public PageResponse<ProductResponse> searchProducts(

            String keyword,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
          /*
         If this log appears in console,
         it means cache MISS occurred and
         database query is being executed.
        */
        log.info("CACHE MISS -> Fetching products from database. keyword={}, page={}, size={}, sortBy={}, direction={}",
                keyword, page, size, sortBy, direction);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage =
                productRepository.findByNameContainingIgnoreCase(keyword, pageable);

        log.info("Database returned {} products", productPage.getNumberOfElements());
        Page<ProductResponse> mappedPage  = productPage.map(ProductMapper::toResponse);

        return PageResponse.<ProductResponse>builder()
                .items(mappedPage.getContent())
                .page(mappedPage.getNumber())
                .size(mappedPage.getSize())
                .totalItems(mappedPage.getTotalElements())
                .totalPages(mappedPage.getTotalPages())
                .build();
    }

    /*
  This method caches filtered product results
  based on price range.

    @Cacheable is a Spring Cache annotation used to store method results in a cache
    so that repeated method calls with the same parameters can return the cached result
    instead of executing the method again.

It improves performance by avoiding repeated expensive operations such as database queries.

The value attribute defines the cache name where the data will be stored.
Spring CacheManager uses this name to identify the cache region.
ex.. productSearchCache::mac-0-10-id-asc in redis

The key attribute defines how the cache key will be generated based on method parameters.
Spring uses SpEL (Spring Expression Language) to evaluate the key.

SpEL (Spring Expression Language) allows accessing method parameters and
building dynamic expressions for caching.

Example: #keyword  ...means method parameter keyword.

Example request:  GET /products/search?keyword=mac&page=0&size=10

parameters:

keyword = mac
page = 0
size = 10
sortBy = id
direction = asc

so key become ---- mac-0-10-id-asc
and store in redis --- productSearchCache::mac-0-10-id-asc

  cacheName::cacheKey
  PRODUCT_FILTER_CACHE::100-500-0-10-price-asc

  first call--
  1. Spring proxy intercepts method
2. Cache key generate karta hai
3. Redis me key search karta hai
4. Key nahi milti → Cache MISS
5. Method execute hota hai
6. Result Redis me store hota hai
7. Result client ko return hota hai

store -->
suppose--- res
{
 "content": [
   {
     "id": 1,
     "name": "Laptop",
     "price": 450
   }
 ],
 "page": 0,
 "size": 10,
 "totalElements": 1
}

redis store this --
KEY:
PRODUCT_FILTER_CACHE::100-500-0-10-price-asc

Value:
Serialized object.
Default serialization:
JDK Serialization (binary)

Example representation:        AC ED 00 05 73 72 ...  (Binary format hota hai.)


Second Request---
Same request:
GET /products/filter?minPrice=100&maxPrice=500&page=0&size=10&sortBy=price&direction=asc

Spring Proxy
   ↓
Generate same key
   ↓
Check Redis
   ↓
Key found
   ↓
Deserialize object
   ↓
Return response



Important internal components

Spring caching me ye components kaam karte hain:

CacheManager
CacheResolver
KeyGenerator
CacheInterceptor
RedisCacheWriter
RedisCacheManager

Flow:

@Cacheable
   ↓
CacheInterceptor
   ↓
KeyGenerator
   ↓
CacheManager
   ↓
RedisCache
   ↓
Redis Server

 */

    /*
        ----  1st req ---
        CACHE MISS -> Fetching products from database
Hibernate: select ...
Database returned n products

Flow----

first req ----

Client (Postman / Browser)
        │
        ▼
Controller Layer
(ProductController)
        │
        ▼
Service Proxy Layer
(Spring Cache AOP Proxy)
        │
        ▼
Redis Cache Check
        │
        ├── Cache MISS
        │
        ▼
Actual Service Method Execution
(ProductServiceImpl.searchProducts)
        │
        ▼
Repository Layer
(ProductRepository)
        │
        ▼
Spring Data JPA
        │
        ▼
Hibernate
        │
        ▼
Database (MySQL / PostgreSQL)
        │
        ▼
Result Returned
(List<Product>)
        │
        ▼
Mapper Layer
(ProductMapper)
        │
        ▼
DTO Conversion
(ProductResponse)
        │
        ▼
Cache Store
(RedisCacheManager → Redis)
        │
        ▼
Controller
        │
        ▼
HTTP Response      >>>> key store as productSearchCache::mac-0-10-id-asc

Second Request (Cache HIT)

Client
      │
      ▼
Controller
      │
      ▼
Spring Cache Proxy
      │
      ▼
Redis Cache Check
      │
      ├── Cache HIT
      │
      ▼
Return Cached Value
      │
      ▼
Controller
      │
      ▼
HTTP Response

         */
    @Cacheable(
            value = CacheConstants.PRODUCT_FILTER_CACHE,
            key = "#minPrice + '-' + #maxPrice + '-' + #page + '-' + #size + '-' + #sortBy + '-' + #direction"
    )
    @Override
    public Page<ProductResponse> filterProductsByPrice(

            Double minPrice,
            Double maxPrice,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage =
                productRepository.findByPriceBetween(minPrice, maxPrice, pageable);

        return productPage.map(ProductMapper::toResponse);
    }

    @Cacheable(
            value = CacheConstants.PRODUCT_LIST_CACHE,
            key = "#keyword + '-' + #minPrice + '-' + #maxPrice + '-' + #page + '-' + #size + '-' + #sortBy + '-' + #direction"
    )
    @Override
    public Page<ProductResponse> listProducts(

            String keyword,
            Double minPrice,
            Double maxPrice,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage;

        if (keyword != null && minPrice != null && maxPrice != null) {

            productPage =
                    productRepository.findByNameContainingIgnoreCaseAndPriceBetween(
                            keyword, minPrice, maxPrice, pageable
                    );

        } else if (keyword != null) {

            productPage =
                    productRepository.findByNameContainingIgnoreCase(keyword, pageable);

        } else if (minPrice != null && maxPrice != null) {

            productPage =
                    productRepository.findByPriceBetween(minPrice, maxPrice, pageable);

        } else {

            productPage = productRepository.findAll(pageable);
        }

        return productPage.map(ProductMapper::toResponse);
    }

    /*
  Scroll pagination method with manual Redis caching.

  RedisTemplate is used because cursor based pagination
  requires dynamic cache keys.
 */
    @Override
    public ScrollResponse<ProductResponse> scrollProducts(

            String keyword,
            Double minPrice,
            Double maxPrice,
            String scrollId,
            int pageSize,
            String sortBy,
            String direction
    ) {

        String cacheKey =
                scrollCacheKeyUtil.generateKey(
                        keyword,
                        minPrice,
                        maxPrice,
                        scrollId,
                        pageSize
                );

    /*
     Step 1: Check Redis cache
    */
        ScrollResponse<ProductResponse> cached =
                (ScrollResponse<ProductResponse>) scrollCacheService.get(cacheKey);

        if (cached != null) {

            return cached;
        }

    /*
     Step 2: Execute database query
    */
        ScrollPosition position = ScrollCursorUtil.decode(scrollId);

        Specification<Product> spec =
                ProductSpecification.build(keyword, minPrice, maxPrice);

        Sort.Direction dir = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Sort sort = Sort.by(dir, sortBy).and(Sort.by(dir, "id"));

        Window<Product> window = productRepository.findBy(
                spec,
                query -> query.limit(pageSize)
                        .sortBy(sort)
                        .scroll(position)
        );

        List<ProductResponse> items = window.getContent()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();

        String nextScrollId = null;

        if (!window.isEmpty() && window.hasNext()) {

            ScrollPosition nextPosition =
                    window.positionAt(window.size() - 1);

            nextScrollId = ScrollCursorUtil.encode(nextPosition);
        }

        ScrollResponse<ProductResponse> response =
                ScrollResponse.<ProductResponse>builder()
                        .items(items)
                        .scrollId(nextScrollId)
                        .hasNext(window.hasNext())
                        .pageSize(pageSize)
                        .build();

    /*
     Step 3: Store result in Redis
    */
        scrollCacheService.put(cacheKey, response);

        return response;
    }
}

/*
**************** Architecture *********

Client
   ↓
Controller
   ↓
Service
   ↓
 ┌───────────────┬────────────────┐
 |               |                |
@Cacheable   RedisTemplate       DB
 |               |
RedisCacheManager   ScrollCacheService
 |               |
Redis            Redis

*
*
* ***************  Concept Summary
*
@Cacheable

Automatically handles:
check cache
store cache
generate cache key

Best for: search, filter, list, RedisTemplate

Manual Redis control: GET, SET, TTL, DEL

Best for:
scroll pagination
complex caching
distributed locks
rate limiting
*
*
*
*
 */


/*

  Memory Cache

Memory cache is a caching mechanism where cached data is stored inside the application’s RAM
 of an external system like Redis.
It is usually managed by Spring's default cache manager:

ConcurrentMapCacheManager

The cache data exists only while the application is running.
 */