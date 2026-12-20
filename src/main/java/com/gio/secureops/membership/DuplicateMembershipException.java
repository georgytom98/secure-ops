package com.gio.secureops.membership;

public class DuplicateMembershipException extends RuntimeException {
    public DuplicateMembershipException(Long userId, Long organizationId) {
        super("User " + userId + " is already a member of organization " + organizationId);
    }
}
