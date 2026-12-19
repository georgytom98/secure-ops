package com.gio.secureops.membership;

import java.time.Instant;

public record OrganizationResponse(
    Long id,
    String name,
    Instant createdAt
) {
}
