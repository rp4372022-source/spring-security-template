package com.rutik.auth.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserSignupRequest(
        @NotBlank(message = "name required")
        String name,

        @Email
        String email,

        @NotBlank(message = "password required")
        String password,

        @NotBlank(message = "job title required")
        String jobTitle
) {
}
