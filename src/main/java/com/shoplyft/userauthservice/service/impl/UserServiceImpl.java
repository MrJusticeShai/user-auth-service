package com.shoplyft.userauthservice.service.impl;

import java.util.Set;
import java.util.HashSet;
import com.shoplyft.userauthservice.dto.AuthRequest;
import com.shoplyft.userauthservice.dto.AuthResponse;
import com.shoplyft.userauthservice.dto.SignupRequest;
import com.shoplyft.userauthservice.model.User;
import com.shoplyft.userauthservice.model.Role;
import com.shoplyft.userauthservice.repository.UserRepository;
import com.shoplyft.userauthservice.security.JwtUtils;
import com.shoplyft.userauthservice.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils,
                           AuthenticationManager authenticationManager, UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public AuthResponse signUp(SignupRequest signupRequest) {
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setEmail(signupRequest.getEmail());

        // Assign roles from enum
        Set<Role> roles = new HashSet<>();
        if (signupRequest.getRoles() != null) {
            signupRequest.getRoles().forEach(roleName -> {
                roles.add(Role.valueOf(roleName.toUpperCase())); // convert string to enum
            });
        } else {
            roles.add(Role.USER);
        }
        user.setRoles(roles);

        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtils.generateToken(userDetails);

        return new AuthResponse(token, user.getUsername());
    }



    @Override
    public AuthResponse signIn(AuthRequest authRequest) {
        // Authenticate username/password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );

        // Load UserDetails
        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());

        // Generate JWT
        String token = jwtUtils.generateToken(userDetails);

        return new AuthResponse(token, userDetails.getUsername());
    }
}