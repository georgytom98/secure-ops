package com.gio.secureops.membership;

import jakarta.validation.constraints.NotNull;

public record UpdateMembershipRoleRequest(

    @NotNull(message = "membership role is required")
    MembershipRole role
) {
}
