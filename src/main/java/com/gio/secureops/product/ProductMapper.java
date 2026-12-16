package com.gio.secureops.product;

import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    
    private final CategoryMapper CategoryMapper;

    public ProductMapper(CategoryMapper categoryMapper) {
        this.CategoryMapper = categoryMapper;
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getDescription(),
            product.getStockQuantity(),
            product.getCreatedAt(),
            product.getUpdatedAt(),
            CategoryMapper.toResponse(product.getCategory())
        );
    }
}
