package com.gio.secureops.membership;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrganizationRequest(

    @NotBlank(message = "name is required")
    @Size(max = 254, message = "organization name must be atmost 254 characters")
    String name
) {
}
