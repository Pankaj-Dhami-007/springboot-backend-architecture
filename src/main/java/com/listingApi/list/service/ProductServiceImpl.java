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
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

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

    @Override
    public Page<ProductResponse> searchProducts(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage =
                productRepository.findByNameContainingIgnoreCase(keyword, pageable);

        return productPage.map(ProductMapper::toResponse);
    }

    @Override
    public Page<ProductResponse> filterProductsByPrice(
            Double minPrice,
            Double maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage =
                productRepository.findByPriceBetween(minPrice, maxPrice, pageable);

        return productPage.map(ProductMapper::toResponse);
    }

    @Override
    public Page<ProductResponse> listProducts(
            String keyword,
            Double minPrice,
            Double maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage;

        if (keyword != null && minPrice != null && maxPrice != null) {
            productPage = productRepository
                    .findByNameContainingIgnoreCaseAndPriceBetween(keyword, minPrice, maxPrice, pageable);
        }
        else if (keyword != null) {
            productPage = productRepository
                    .findByNameContainingIgnoreCase(keyword, pageable);
        }
        else if (minPrice != null && maxPrice != null) {
            productPage = productRepository
                    .findByPriceBetween(minPrice, maxPrice, pageable);
        }
        else {
            productPage = productRepository.findAll(pageable);
        }

        return productPage.map(ProductMapper::toResponse);
    }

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

        return ScrollResponse.<ProductResponse>builder()
                .items(items)
                .scrollId(nextScrollId)
                .hasNext(window.hasNext())
                .pageSize(pageSize)
                .build();
    }
}