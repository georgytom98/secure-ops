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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImageResponse> uploadProductImage(
        @PathVariable Long productId,
        @RequestPart("file") MultipartFile file
    ) {
        ProductImageResponse response = 
            productImageService.uploadProductImage(productId, file);
        
        return ResponseEntity.ok(response);
    }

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

    @GetMapping("/metadata")
    public ResponseEntity<ProductImageResponse> getProductImageMetadata(
        @PathVariable Long productId
    ) {
        ProductImageResponse response = 
            productImageService.getProductImageMetaData(productId);
        
        return ResponseEntity.ok(response);
    }
}
