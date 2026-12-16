package com.gio.secureops.product;

import java.util.List;

public record ProductPage(
    List<Product> items,
    int page,
    int size,
    int totalItems,
    int totalPages,
    boolean hasNext,
    boolean hasPrevious
) {
}