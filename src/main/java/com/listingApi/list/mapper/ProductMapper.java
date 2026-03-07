package com.listingApi.list.mapper;

import com.listingApi.list.dto.CreateProductRequest;
import com.listingApi.list.dto.ProductResponse;
import com.listingApi.list.entity.Product;

public final class ProductMapper {

    public static Product toEntity(CreateProductRequest request){
        return Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .build();
    }

    public static ProductResponse toResponse(Product product){
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .build();
    }
}

/*
why this class is final
final → class cannot be extended
private constructor → object cannot be created
This makes it a pure utility class.

alternative ===

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product toEntity(CreateProductRequest request);
    ProductResponse toResponse(Product product);
    MapStruct automatically generates the implementation during compilation.

    use-
@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    public ProductResponse createProduct(CreateProductRequest request){
        Product product = productMapper.toEntity(request);
    }
}
}

What componentModel="spring" Means

@Mapper(componentModel = "spring")    ------(Library: MapStruct)->MapStruct is a compile-time mapping library that automatically generates DTO ↔ Entity conversion code.

It tells MapStruct:
Generate this mapper as a Spring Bean
So Spring creates it automatically and you can inject it like:
private final ProductMapper productMapper;


 */
