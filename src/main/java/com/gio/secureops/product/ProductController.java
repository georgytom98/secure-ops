package com.gio.secureops.product;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

import com.gio.secureops.config.OpenApiConfig;
import com.gio.secureops.error.ApiErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

@Tag(
    name = "Products",
    description = "Product catalog endpoints including search, create, update, stock, and category data."
)
@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;

    public ProductController(
        ProductService productService
    ) {
        this.productService = productService;
    }

    @Operation(
        summary = "Search products",
        description = "Returns a paginated list of products with optional name and price and sorting."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Products returned successfully"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid query parameter",
            content = @Content(
                schema = @Schema(implementation = ApiErrorResponse.class)
            )
        )
    })
    @GetMapping
    public ProductPageResponse findProducts(
        @ModelAttribute ProductSearchCriteria criteria,

        // @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
        // @RequestParam(name = "minPrice", required = false) BigDecimal maxPrice,
        // @RequestParam(name = "name", required = false) String name,
        @Parameter(
            description = "Zero-based page number",
            example = "0"
        )
        @RequestParam(name = "page", defaultValue = "0") int page,

        @Parameter(
            description = "Page size. Values above the configured maximum are capped.",
            example = "10"
        )
        @RequestParam(name = "size", defaultValue = "10") int size,

        @Parameter(
            description = "Multi-column Sort format: field1,field2<optional>,field3<optional>,direction. Supported fields: id, name, price, stockQuantity, createdAt, updatedAt.",
            example = "price,stockQuantity,desc"
        )
        @RequestParam(name = "sort", defaultValue = "id,desc") String sort
    ) {
        return productService.findPageResponse(criteria, page, size, sort); 
    }
    
    @GetMapping("/{id}")
    public ProductResponse findProduct(@PathVariable Long id) {
        return productService.getResponseById(id);
    }
    
    @Operation(
        summary = "Create product",
        description = "Creates a new product. Requires authentication for now; later this will become admin-only."
    )
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
        @Valid @RequestBody CreateProductRequest request
    ) {
        ProductResponse response = productService.create(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @Operation(
        summary = "Update product",
        description = "Fully updates an existing product. Requires authentication for now; later this will become admin-only."
    )
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @PutMapping("/{id}")
    public ProductResponse updateProduct(
        @PathVariable Long id,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        return productService.update(id, request);
    }

    @Operation(
        summary = "Partially update product",
        description = "Partially updates an existing product. Requires authentication for now; later this will become admin-only."
    )
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @PatchMapping("/{id}")
    public ProductResponse patchProduct(
        @PathVariable Long id,
        @Valid @RequestBody PatchProductRequest request
    ) {
        return productService.patch(id, request);
    }

    @Operation(
        summary = "Delete product",
        description = "Deletes an existing product. Requires authentication for now; later this will become admin-only."
    )
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
