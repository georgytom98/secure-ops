package com.gio.secureops.product;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {
    
    private ProductSpecifications() {}

    public static Specification<Product> nameContains(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isBlank())
                return criteriaBuilder.conjunction();
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("name")),
                "%" + name.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minPrice == null)
                return criteriaBuilder.conjunction();
            return criteriaBuilder.greaterThanOrEqualTo(
                root.get("price"), minPrice
            );
        };
    }

    public static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> {
            if (maxPrice == null)
                return criteriaBuilder.conjunction();
            return criteriaBuilder.lessThanOrEqualTo(
                root.get("price"), maxPrice
            );
        };
    }

    public static Specification<Product> stockGreaterThanOrEqual(Integer minStock) {
        return (root, query, criteriaBuilder) -> {
            if (minStock == null)
                return criteriaBuilder.conjunction();
            return criteriaBuilder.greaterThanOrEqualTo(
                root.get("stockQuantity"), minStock
            );
        };
    }

    public static Specification<Product> stockLessThanOrEqual(Integer maxStock) {
        return (root, query, criteriaBuilder) -> {
            if (maxStock == null)
                return criteriaBuilder.conjunction();
            return criteriaBuilder.lessThanOrEqualTo(
                root.get("stockQuantity"), maxStock
            );
        };
    } 
}
