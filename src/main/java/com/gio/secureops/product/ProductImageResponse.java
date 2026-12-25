package com.gio.secureops.product;

import java.time.Instant;

public record ProductImageResponse(
    Long id,
    Long productId,
    String originalFilename,
    String contentType,
    Long sizeBytes,
    Instant uploadedAt
) {
}
