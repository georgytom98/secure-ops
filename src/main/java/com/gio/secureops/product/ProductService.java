package com.gio.secureops.product;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.hibernate.query.SortDirection;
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
    public ProductPageResponse findPageResponse(ProductSearchCriteria criteria, int page, int size, String sort) {
        size = normalizeSize(size);

        Sort sorted = buildSort(sort);
        Pageable pageable = PageRequest.of(page, size, sorted);

        return new ProductPageResponse();
    }

    private Optional<ProductResponse> findById(Long id) {
        return Optional.empty();
    }

    private Specification<Product> buildSpecification(ProductSearchCriteria criteria) {
        return Specification
            .where(ProductSpecifications.nameContains(criteria.name()))
            .and(ProductSpecifications.priceLessThanOrEqual(criteria.maxPrice()))
            .and(ProductSpecifications.priceGreaterThanOrEqual(criteria.minPrice()))
            .and(ProductSpecifications.stockLessThanOrEqual(criteria.maxStock()))
            .and(ProductSpecifications.stockGreaterThanOrEqual(criteria.minStock()));
    }

    private List<Product> findAll(ProductSearchCriteria criteria) {
        Specification<Product> spec = buildSpecification(criteria);
        return productRepository.findAll(spec);
    }

    private Sort buildSort(String sort) {
        if (sort == null || sort.isBlank())
            return Sort.by(Sort.Direction.DESC, "id");

        String[] parts = sort.split(",");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim().toLowerCase();
        }

        List<String> allowedParts = List.of("id", "price", "stock"); 

        String lastPart = parts[parts.length -1];
        int offset = 
            (lastPart.equals("asc") || lastPart.equals("desc")) ? 1 : 0;

        Sort.Direction direction = lastPart.equals("asc") ? 
            Sort.Direction.ASC : 
            Sort.Direction.DESC;

        List<Sort.Order> order = new ArrayList<>();

        for(int i = 0; i < parts.length - offset; i++) {
            if (allowedParts.contains(parts[i])) {
                order.add(new Sort.Order(direction, parts[i]));
            }
            if (order.size() == 3) break;
        }
        
        if (order.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "id");
        }

        return Sort.by(order);
    }

    private int normalizeSize(int size) {
        if (size < 0)
            return 0;
        return Math.min(size, 25);
    }
}
