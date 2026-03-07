package com.listingApi.list.dto;

import lombok.Data;

@Data
public class CreateProductRequest {

    private String name;
    private String description;
    private Double price;
}
