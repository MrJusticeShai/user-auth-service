package com.shoplyft.userauthservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class SignupRequest {

    @NotBlank
    @Size(min = 3, max = 20)
    @Schema(description = "Unique username chosen by the user", example = "john_doe")
    private String username;

    @NotBlank
    @Email
    @Schema(description = "Valid email address of the user", example = "john_doe@example.com")
    private String email;

    @NotBlank
    @Size(min = 6, max = 40)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character")
    @Schema(description = "Password for the account, min 8 characters, with strong security rules", example = "P@ssw0rd123")
    private String password;

    @Schema(description = "Roles assigned to the user", example = "[\"USER\"]")    private Set<String> roles;
}

