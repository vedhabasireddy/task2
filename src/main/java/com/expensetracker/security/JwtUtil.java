package com.expensetracker.security;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.expensetracker.model.Roles;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String email, Set<Roles> roles) {
        String roleNames = roles.stream()
                .map(Roles::getName)
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .subject(email)
                .claim("roles", roleNames)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token) {
        try {
            if (token == null || token.isBlank()) {
                return null;
            }
            return extractAllClaims(token).getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    public String extractRole(String token) {
        try {
            if (token == null || token.isBlank()) {
                return "ROLE_USER";
            }
            Claims claims = extractAllClaims(token);
            String roleNames = claims.get("roles", String.class);
            if (roleNames != null && !roleNames.isBlank()) {
                return roleNames.split(",")[0];
            }
            return "ROLE_USER";
        } catch (Exception e) {
            return "ROLE_USER";
        }
    }

    public List<String> extractRoles(String token) {
        try {
            if (token == null || token.isBlank()) {
                return Collections.singletonList("ROLE_USER");
            }
            Claims claims = extractAllClaims(token);
            String roleNames = claims.get("roles", String.class);
            if (roleNames != null && !roleNames.isBlank()) {
                return Arrays.asList(roleNames.split(","));
            }
            return Collections.singletonList("ROLE_USER");
        } catch (Exception e) {
            return Collections.singletonList("ROLE_USER");
        }
    }

    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}