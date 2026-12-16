package com.gio.secureops.product;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {
    
    private ProductSpecifications() {}

    public static Specification<Product> nameContains(String name) {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.like(
                criteriaBuilder.lower(root.get("name")),
                "%" + name.toLowerCase() + "%"
            );
    }

    public static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.greaterThanOrEqualTo(
                root.get("price"), minPrice
            );
    }

    public static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.lessThanOrEqualTo(
                root.get("price"), maxPrice
            );
    }
}
