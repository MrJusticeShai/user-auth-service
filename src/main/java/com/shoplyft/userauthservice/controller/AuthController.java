package com.shoplyft.userauthservice.controller;

import com.shoplyft.userauthservice.dto.AuthRequest;
import com.shoplyft.userauthservice.dto.AuthResponse;
import com.shoplyft.userauthservice.dto.RefreshTokenRequest;
import com.shoplyft.userauthservice.dto.SignupRequest;
import com.shoplyft.userauthservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signUp(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(userService.signUp(request));
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signIn(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(userService.signIn(request));
    }

    // Refresh token endpoint
    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(userService.refreshToken(request.getRefreshToken()));
    }

    // Sign-out endpoint
    @PostMapping("/signout")
    public ResponseEntity<Map<String, String>> signOut(@Valid @RequestBody RefreshTokenRequest request) {
        userService.signOut(request.getRefreshToken());
        return ResponseEntity.ok(Map.of("message", "Signed out successfully"));
    }

}
