package com.bankmind.identity;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
    ) {
    }

    public record UserResponse(
        String id,
        String username,
        String displayName,
        Role role,
        String department
    ) {
    }

    public record LoginResponse(
        String sessionId,
        UserResponse user
    ) {
    }
}
