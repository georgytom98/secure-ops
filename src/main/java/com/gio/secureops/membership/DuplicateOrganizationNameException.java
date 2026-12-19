package com.gio.secureops.membership;

public class DuplicateOrganizationNameException extends RuntimeException {
    
    public DuplicateOrganizationNameException(String name) {
        super("Organization with name " + name + " already exists");
    }
}
