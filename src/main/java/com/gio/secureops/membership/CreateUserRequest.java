package com.gio.secureops.membership;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record CreateUserRequest(

    @NotBlank(message = "name is required")
    @Size(max = 100, message = "name must be at most 100 characters")
    String name,

    @Email(message = "email is required")
    @Size(max = 254, message = "email must be at most 254 characters")
    String email
) {
}
