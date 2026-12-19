package com.gio.secureops.membership;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddMembershipRequest(

    @NotNull(message = "user id is required")
    @Positive(message = "user id must be valid")
    Long userId,
    
    @NotNull(message = "role is required")
    MembershipRole role

) {
}
