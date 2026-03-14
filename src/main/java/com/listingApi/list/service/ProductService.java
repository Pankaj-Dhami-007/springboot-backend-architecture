package com.listingApi.list.service;

import com.listingApi.list.common.PageResponse;
import com.listingApi.list.common.ScrollResponse;
import com.listingApi.list.dto.CreateProductRequest;
import com.listingApi.list.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(@RequestBody CreateProductRequest request);
    List<ProductResponse> getAllProducts();
    Page<ProductResponse> getProducts(int page, int size);

    PageResponse<ProductResponse> getProductsWithSorting(
            int page,
            int size,
            String sortBy,
            String direction
    );

    PageResponse<ProductResponse> searchProducts(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction
    );

    Page<ProductResponse> filterProductsByPrice(
            Double minPrice,
            Double maxPrice,
            int page,
            int size,
            String sortBy,
            String direction
    );

    Page<ProductResponse> listProducts(
            String keyword,
            Double minPrice,
            Double maxPrice,
            int page,
            int size,
            String sortBy,
            String direction
    );

    ScrollResponse<ProductResponse> scrollProducts(

            String keyword,
            Double minPrice,
            Double maxPrice,
            String scrollId,
            int pageSize,
            String sortBy,
            String direction
    );
}
