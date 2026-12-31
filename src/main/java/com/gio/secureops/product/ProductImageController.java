package com.gio.secureops.product;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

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

@Tag(
    name = "Product Images",
    description = "Upload, download, and inspect product image metadata"
)
@RestController
@RequestMapping("/api/products/{productId}/image")
public class ProductImageController {
    
    private final ProductImageService productImageService;

    public ProductImageController(ProductImageService productImageService) {
        this.productImageService = productImageService;
    }

    @Operation(
        summary = "upload product image",
        description = "Uploads or replaces the image for a product. Accepts JPEG, PNG, and WEBP files."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product Image uploaded successfully"),
        @ApiResponse(responseCode = "400",
            description = "Invalid file upload",
            content = @Content(
                schema = @Schema(implementation = ApiErrorResponse.class)
        )),
        @ApiResponse(responseCode = "404",
            description = "Produc not found",
            content = @Content(
                schema = @Schema(implementation = ApiErrorResponse.class)
        ))
    })
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImageResponse> uploadProductImage(
        @PathVariable Long productId,

        @Parameter(
            description = "Image file to upload. Supported types: JPEG, PNG, WEBP.",
            required = true,
            schema = @Schema(type = "string", format = "binary")
        )
        @RequestPart("file") MultipartFile file
    ) {
        ProductImageResponse response = 
            productImageService.uploadProductImage(productId, file);
        
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Download product image",
        description = "Returns the product image bytes with the stored image content type."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product image download successful"),
        @ApiResponse(responseCode = "404", description = "Product image not found")
    })
    @GetMapping
    public ResponseEntity<Resource> downloadProductImage(
        @PathVariable Long productId
    ) {
        ProductImageService.ProductImageDownload download =
            productImageService.loadProductImage(productId);
        
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(download.contentType()))
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "inline; filename=\"" + download.originalFilename() + "\"")
            .body(download.resource());
    }

    @Operation(
        summary = "Get product image metadata",
        description = "Returns metadata for a product image without downloading the image bytes."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200",description = "Product image metadata returned successfully"),
        @ApiResponse(responseCode = "404",description = "Product image not found")
    })
    @GetMapping("/metadata")
    public ResponseEntity<ProductImageResponse> getProductImageMetadata(
        @PathVariable Long productId
    ) {
        ProductImageResponse response = 
            productImageService.getProductImageMetaData(productId);
        
        return ResponseEntity.ok(response);
    }
}
