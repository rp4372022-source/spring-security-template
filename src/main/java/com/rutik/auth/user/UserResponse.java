package com.rutik.auth.user;

public record UserResponse(
        Long id,
        String name,
        String token
) {
}
