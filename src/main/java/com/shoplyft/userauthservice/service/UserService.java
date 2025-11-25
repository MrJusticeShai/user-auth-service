package com.shoplyft.userauthservice.service;


import com.shoplyft.userauthservice.dto.AuthRequest;
import com.shoplyft.userauthservice.dto.AuthResponse;
import com.shoplyft.userauthservice.dto.SignupRequest;

public interface UserService {
    AuthResponse signIn(AuthRequest authRequest);
    AuthResponse signUp(SignupRequest signupRequest);
    AuthResponse refreshToken(String token);
    void signOut(String token);
}
