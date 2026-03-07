package com.listingApi.list.repository;

import com.listingApi.list.entity.Product;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product,Long>,
        JpaSpecificationExecutor<Product> {
    Page<Product> findByNameContainingIgnoreCase(
            String keyword,
            Pageable pageable
    );

    Page<Product> findByPriceBetween(
            Double minPrice,
            Double maxPrice,
            Pageable pageable
    );

    Page<Product> findByNameContainingIgnoreCaseAndPriceBetween(
            String keyword,
            Double minPrice,
            Double maxPrice,
            Pageable pageable
    );

    Window<Product> findAllBy(
            String keyword,
            Double minPrice,
            Double maxPrice,
            Sort sort,
            ScrollPosition position,
            Limit pageLimit
    );
}
