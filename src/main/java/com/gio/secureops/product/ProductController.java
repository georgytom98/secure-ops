package com.gio.secureops.product;


import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;

    public ProductController(
        ProductService productService
    ) {
        this.productService = productService;
    }

    @GetMapping
    public ProductPageResponse getProducts(
        @ModelAttribute ProductSearchCriteria criteria,

        // @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
        // @RequestParam(name = "minPrice", required = false) BigDecimal maxPrice,
        // @RequestParam(name = "name", required = false) String name,

        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "10") int size,
        @RequestParam(name = "sort", required = false) String sort
    ) {
        List<Product> products = productService.findPageResponse(criteria, page, size, sort);

        List<ProductResponse> responseItems = products
            .stream()
            .map(product -> new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice()
            ))
            .toList();

        return new ProductPageResponse();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findProduct(
        @PathVariable Long id
    ) {
        ProductResponse product = productService.getByIdOrThrow(id);
        
        return ResponseEntity.ok().body(product);
    }
    
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
        @Valid @RequestBody CreateProductRequest request
    ) {
        return ResponseEntity.ok(null);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
        @PathVariable Long id,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        return ResponseEntity.ok(null);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> patchProduct(
        @PathVariable Long id,
        @Valid @RequestBody PatchProductRequest request
    ) {
        return ResponseEntity.ok(null);
    }
}
