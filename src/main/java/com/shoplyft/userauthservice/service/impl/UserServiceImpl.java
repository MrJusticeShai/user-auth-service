package com.shoplyft.userauthservice.service.impl;

import com.shoplyft.userauthservice.dto.AuthRequest;
import com.shoplyft.userauthservice.dto.AuthResponse;
import com.shoplyft.userauthservice.dto.SignupRequest;
import com.shoplyft.userauthservice.model.Role;
import com.shoplyft.userauthservice.model.User;
import com.shoplyft.userauthservice.repository.UserRepository;
import com.shoplyft.userauthservice.security.JwtUtils;
import com.shoplyft.userauthservice.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    public AuthResponse signUp(SignupRequest request) {
        if (userRepository.existsByUsername(request.getUsername()) || userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Username or Email already exists");
        }

        Set<Role> roles = new HashSet<>();
        if (request.getRoles() != null) {
            request.getRoles().forEach(role -> roles.add(Role.valueOf(role.toUpperCase())));
        } else {
            roles.add(Role.USER);
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .refreshToken(null)
                .build();

        userRepository.save(user);

        String token = jwtUtils.generateTokenFromUsername(user.getUsername());
        return new AuthResponse(token, user.getUsername(), null);
    }

    public AuthResponse signIn(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String jwt = jwtUtils.generateTokenFromUsername(user.getUsername());

        // Generate refresh token
        User.RefreshToken refreshToken = User.RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(7 * 24 * 60 * 60 * 1000L)) // 7 days
                .build();

        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return new AuthResponse(jwt, user.getUsername(), refreshToken.getToken());
    }

    public AuthResponse refreshToken(String token) {
        User user = userRepository.findAll().stream()
                .filter(u -> u.getRefreshToken() != null && u.getRefreshToken().getToken().equals(token))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (user.getRefreshToken().getExpiryDate().isBefore(Instant.now())) {
            user.setRefreshToken(null);
            userRepository.save(user);
            throw new RuntimeException("Refresh token expired");
        }

        String newJwt = jwtUtils.generateTokenFromUsername(user.getUsername());
        return new AuthResponse(newJwt, user.getUsername(), token);
    }

    public void signOut(String token) {
        userRepository.findAll().stream()
                .filter(u -> u.getRefreshToken() != null && u.getRefreshToken().getToken().equals(token))
                .forEach(u -> {
                    u.setRefreshToken(null);
                    userRepository.save(u);
                });
    }
}
