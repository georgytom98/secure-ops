package com.gio.secureops.membership;

import jakarta.validation.constraints.NotNull;

public record UpdateMembershipStatus(

    @NotNull(message = "Membership status is required")
    MembershipStatus status
) {
}
