package com.shoplyft.userauthservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthRequest {

    @NotBlank
    @Schema(description = "Unique username chosen by the user", example = "john_doe")
    private String username;

    @NotBlank
    @Schema(description = "Password for the account, min 6 characters", example = "P@ssw0rd123")
    private String password;
}
