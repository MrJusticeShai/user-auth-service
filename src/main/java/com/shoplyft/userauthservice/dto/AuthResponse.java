package com.shoplyft.userauthservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {
    @Schema(description = "JWT token issued after successful authentication", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;
    @Schema(description = "Username of the authenticated user", example = "john_doe")
    private String username;

    @Schema(description = "Refresh token")
    private String refreshToken;
}
