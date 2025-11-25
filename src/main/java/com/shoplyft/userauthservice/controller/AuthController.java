package com.shoplyft.userauthservice.controller;

import com.shoplyft.userauthservice.dto.AuthRequest;
import com.shoplyft.userauthservice.dto.AuthResponse;
import com.shoplyft.userauthservice.dto.SignupRequest;
import com.shoplyft.userauthservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        AuthResponse response = userService.signUp(signupRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody AuthRequest authRequest) {
        AuthResponse response = userService.signIn(authRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signout")
    public ResponseEntity<?> signOut() {
        // Stateless JWT sign-out: instruct client to delete token
        return ResponseEntity.ok("Signed out successfully");
    }
}

