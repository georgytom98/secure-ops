package com.gio.secureops.membership;

public class MembershipNotFoundException extends RuntimeException {
    public MembershipNotFoundException(Long id) {
        super("Membership with id " + id + " was not found");
    }
}
