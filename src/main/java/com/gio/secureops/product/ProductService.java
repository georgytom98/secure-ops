package com.gio.secureops.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ProductService {

    private ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    public ProductResponse getByIdOrThrow(Long id) {
        return findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
    }
    
    @Transactional(readOnly = true)
    public List<Product> findAll(ProductSearchCriteria criteria) {
        Specification<Product> spec = Specification.unrestricted();

        if (criteria.name() != null && !criteria.name().isBlank()) {
            spec = spec.and(ProductSpecifications.nameContains(criteria.name()));
        }

        if (criteria.minPrice() != null) {
            spec.and(ProductSpecifications.priceGreaterThanOrEqual(criteria.minPrice()));
        }

        if (criteria.maxPrice() != null) {
            spec.and(ProductSpecifications.priceLessThanOrEqual(criteria.maxPrice()));
        }

        return List.of();
    }

    @Transactional(readOnly = true)
    public List<Product> findPageResponse(ProductSearchCriteria criteria, int page, int size, String sort) {
        return List.of();
    }

    private Optional<ProductResponse> findById(Long id) {
        return Optional.empty();
    }
}
