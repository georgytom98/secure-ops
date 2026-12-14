package com.gio.secureops.product;

import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class ProductService {
    
    public ProductResponse getByIdOrThrow(Long id) {
        return findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
    }
    
    private Optional<ProductResponse> findById(Long id) {
        return Optional.empty();
    }
}
