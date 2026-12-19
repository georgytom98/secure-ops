package com.gio.secureops.membership;

import java.time.Instant;

public record MembershipResponse(
    Long id,

    Long userId,
    String name,
    String email,

    Long organizationId,
    String organiztionName,
    
    MembershipRole role,
    MembershipStatus status,
    Instant joinedAt
) {
}
