package com.gio.secureops.product;


import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@EnableJpaAuditing
@EnableScheduling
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
        return productService.findPageResponse(criteria, page, size, sort); 
    }
    
    @GetMapping("/{id}")
    public ProductResponse findProduct(@PathVariable Long id) {
        return productService.getResponseById(id);
    }
    
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
        @Valid @RequestBody CreateProductRequest request
    ) {
        ProductResponse response = productService.create(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
        @PathVariable Long id,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        return productService.update(id, request);
    }

    @PatchMapping("/{id}")
    public ProductResponse patchProduct(
        @PathVariable Long id,
        @Valid @RequestBody PatchProductRequest request
    ) {
        return productService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
