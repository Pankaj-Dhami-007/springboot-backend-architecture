package com.listingApi.list.controller;

import com.listingApi.list.common.ApiResponse;
import com.listingApi.list.common.PageResponse;
import com.listingApi.list.common.ScrollResponse;
import com.listingApi.list.dto.CreateProductRequest;
import com.listingApi.list.dto.ProductResponse;
import com.listingApi.list.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @RequestBody CreateProductRequest request){

        ProductResponse response = productService.createProduct(request);

        return ResponseEntity.ok(
                ApiResponse.success("Product created successfully", response)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts(){

        List<ProductResponse> products = productService.getAllProducts();

        return ResponseEntity.ok(
                ApiResponse.success("Products fetched successfully", products)
        );
    }

    @GetMapping("/paginated")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<ProductResponse> products = productService.getProducts(page, size);

        return ResponseEntity.ok(
                ApiResponse.success("Products fetched successfully", products)
        );
    }

    @GetMapping("/paginated/withSorting")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProductsPaginatedWithSorting(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {

        PageResponse<ProductResponse> products =
                productService.getProductsWithSorting(page, size, sortBy, direction);

        return ResponseEntity.ok(
                ApiResponse.success("Products fetched successfully", products)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {

        PageResponse<ProductResponse> products =
                productService.searchProducts(keyword, page, size, sortBy, direction);

        return ResponseEntity.ok(
                ApiResponse.success("Products fetched successfully", products)
        );
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> filterProductsByPrice(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {

        Page<ProductResponse> products =
                productService.filterProductsByPrice(minPrice, maxPrice, page, size, sortBy, direction);

        return ResponseEntity.ok(
                ApiResponse.success("Filtered products fetched successfully", products)
        );
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listProducts(

            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {

        Page<ProductResponse> products = productService.listProducts(
                keyword, minPrice, maxPrice, page, size, sortBy, direction
        );

        return ResponseEntity.ok(
                ApiResponse.success("Products fetched successfully", products)
        );
    }

    @GetMapping("/scroll")
    public ResponseEntity<ApiResponse<ScrollResponse<ProductResponse>>> scrollProducts(

            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String scrollId,

            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {

        ScrollResponse<ProductResponse> response =
                productService.scrollProducts(
                        keyword,
                        minPrice,
                        maxPrice,
                        scrollId,
                        pageSize,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(
                ApiResponse.success("Products fetched successfully", response)
        );
    }
}

/*
Pagination-
Pagination is a technique used in APIs and databases to divide large datasets into smaller chunks (pages)
so that clients receive only a limited number of records per request.
This improves performance, memory usage, and response time in backend systems

1. Offset-Based Pagination (Page Number Pagination)
Disadvantages

When the dataset becomes very large:
The database still has to scan skipped rows
Performance degrades with large offsets

Example problem:
page=10000
size=10
The database may skip 100,000 rows before returning results.

2. Limit-Offset Pagination
Concept

This is similar to page-number pagination but uses:

limit
offset

Example request:
limit=10
offset=20

Meaning:
skip first 20 records
return next 10

Characteristics

This approach is commonly used in:
SQL queries
REST APIs
analytics dashboards

Example query logic:

LIMIT 10 OFFSET 20
Advantages

Very flexible
Works naturally with SQL queries

Disadvantages

Same as page-based pagination:
Large offsets cause performance problems
Not ideal for massive datasets

3. Cursor-Based Pagination

Concept

Instead of using page numbers, the API uses a cursor (a pointer to the last record).
The client sends the last received record identifier, and the next request fetches records after it.

Example flow:

First request:
GET /products?limit=10

Response contains:
nextCursor = 102

Next request:
GET /products?cursor=102&limit=10

Meaning: return records after id 102

Characteristics

Cursor pagination is commonly used in:
social media feeds
real-time data systems
large-scale APIs

Examples include platforms like:
Twitter, Instagram, YouTube

Advantages

Very fast for large datasets
Avoids scanning skipped rows
Efficient for infinite scrolling

Disadvantages

Slightly more complex implementation
Harder for frontend developers compared to page numbers

4. Keyset Pagination (Seek Pagination)
Concept

This method uses a specific column value (usually indexed) to fetch the next set of records.
Instead of skipping rows, it asks:

give records where id > lastId

Example flow:

First request: GET /products?limit=10

Last record returned: id = 50

Next request: GET /products?afterId=50&limit=10

Meaning: return records where id > 50
Characteristics

Works best with indexed columns
Often used for high-performance APIs

Advantages

Extremely fast
No skipped-row scanning
Scales well for millions of records

Disadvantages

Cannot jump directly to page numbers
Requires stable sorting columns

5. Time-Based Pagination

Concept

Pagination is based on timestamps instead of IDs.

Example:

GET /posts?createdAfter=2025-03-01

Meaning: return posts created after that date
Characteristics

Used in:
activity feeds, event streams, logs

***************** built-in interfaces and classes  **********
1. Pageable (Interface)
Pageable is an interface that represents pagination information for a query.
It contains details like:
page number
page size
sorting information
offset

It basically tells the database query:
which page to fetch
how many records per page
how to sort the results

Responsibilities
Pageable defines methods to get pagination information such as:
getPageNumber()
getPageSize()
getOffset()
getSort()

So when a repository method receives a Pageable, Spring Data knows:
how many rows to skip
how many rows to return
how to sort them

2. PageRequest (Class)
PageRequest is a concrete implementation of the Pageable interface.
Since Pageable is only an interface, Spring provides PageRequest to create pagination objects.

A PageRequest object contains:
page number
page size
optional sorting configuration
It is the standard way to create pagination requests.

3. Page (Interface)
Page represents the result of a paginated query.

It contains:
the actual records
pagination metadata
information about total data
So Page is not just a list of objects — it also contains information about the dataset.

Information contained in Page:

A Page object provides:
content
total elements
total pages
page number
page size
is first page
is last page

This metadata is extremely useful for clients such as frontend applications.

4. PageImpl (Class)

PageImpl is the default implementation of the Page interface.
Since Page is an interface, Spring internally uses PageImpl to represent the actual paginated result.

When it is used

PageImpl is used:
when Spring executes a repository pagination query
or when developers manually construct paginated responses
Spring automatically wraps query results inside PageImpl.

5. Slice (Interface)
Slice is similar to Page, but without total count information.

It only tells you:

current page content
whether a next page exists

It does not calculate total number of records.

Why Slice exists

Counting total records requires an additional query:
SELECT COUNT(*)

For large datasets, this can be expensive.
So Slice is useful when you only care about:
next page availability

use---
infinite scrolling
streaming APIs
large datasets

6. Sort (Class)
Sort represents sorting instructions for pagination queries.

It specifies:

which field to sort
ascending or descending order

Sorting can be combined with pagination.

7. PagingAndSortingRepository
jpa repo
it already extends PagingAndSortingRepository.


What @PageableDefault Is

@PageableDefault is an annotation used in controller methods to set default pagination
values when the client does not provide them.
It works with the Pageable interface.

Purpose:
define default page number
define default page size
define default sorting

So instead of manually handling query parameters like:
page
size
sort
Spring automatically binds them to a Pageable object.

with Pageable, Spring can automatically map:
?page=1&size=5&sort=price,desc
into a Pageable object.
However, if the client does not provide pagination parameters, we need default values.
That is where @PageableDefault helps.



 */