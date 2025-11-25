package com.shoplyft.userauthservice.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtils {

    // Secure 512-bit key generated using JJWT Keys class
    private final SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS512);

    private final long jwtExpirationMs = 15 * 60 * 1000; // 15 minutes

    // Generate token from username
    public String generateTokenFromUsername(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    // Generate token from Authentication object
    public String generateTokenFromAuthentication(org.springframework.security.core.Authentication authentication) {
        return generateTokenFromUsername(authentication.getName());
    }

    // Validate token
    public boolean validateJwtToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // log.error("JWT validation failed", e);
        }
        return false;
    }

    // Get username from token
    public String getUsernameFromJwtToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // Alias for existing calls
    public String extractUsername(String token) {
        return getUsernameFromJwtToken(token);
    }

    // Check if token is valid for a given user
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = getUsernameFromJwtToken(token);
        return username.equals(userDetails.getUsername()) && validateJwtToken(token);
    }
}
