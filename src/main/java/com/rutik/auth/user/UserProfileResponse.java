package com.rutik.auth.user;

public record UserProfileResponse(
        Long id,
        String name,
        String email,
        Role role,
        String jobTitle
) {
}
