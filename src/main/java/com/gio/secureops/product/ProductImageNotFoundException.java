package com.gio.secureops.product;

public class ProductImageNotFoundException extends RuntimeException {
    
    public ProductImageNotFoundException(Long productId) {
        super("Image not found for product " + productId);
    }
}
