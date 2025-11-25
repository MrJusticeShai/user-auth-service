package com.shoplyft.userauthservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
public class RefreshTokenRequest {

    @NotBlank
    @Schema(description = "Refresh token string", example = "eyJhbGciOiJIUzUxMiIsIn...")
    private String refreshToken;
}
