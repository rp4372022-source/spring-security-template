package com.rutik.auth.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequest(
        @Email
        String email,

        @NotBlank(message = "password required")
        String password
) {
}
