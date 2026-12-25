package com.gio.secureops.product;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    
    Optional<ProductImage> findByProductId(Long productId);
}
