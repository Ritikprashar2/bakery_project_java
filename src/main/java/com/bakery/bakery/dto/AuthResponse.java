package com.bakery.bakery.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}
