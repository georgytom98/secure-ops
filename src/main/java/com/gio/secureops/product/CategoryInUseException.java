package com.gio.secureops.product;

public class CategoryInUseException extends RuntimeException {

    public CategoryInUseException(Long id) {
        super("Category with id " + id + " cannot be deleted because products still use it");
    }
}
