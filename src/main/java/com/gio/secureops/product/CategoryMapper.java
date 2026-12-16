package com.gio.secureops.product;

import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    
    public CategoryResponse toResponse(Category category) {
        if (category == null) return null;
        
        return new CategoryResponse(
            category.getId(),
            category.getName()
        );
    }
}
