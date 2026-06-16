package com.hrms.hrms_backend.security;

import com.hrms.hrms_backend.entity.AppUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

//create and manage JWT tokens
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(AppUser appUser) {

        return Jwts.builder()
                .subject(appUser.getEmail())
                .claim("userId", appUser.getReferenceId().toString())
                .claim("employeeId", appUser.getEmployeeId() != null ? appUser.getEmployeeId().toString() : null)
                .claim("organizationId", appUser.getOrganizationId().toString())
                .claim("branchId", appUser.getBranchId() != null ? appUser.getBranchId().toString() : null)
                .claim("role", appUser.getRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public UUID extractUserId(String token) {
        String userId = extractAllClaims(token).get("userId", String.class);
        return userId != null ? UUID.fromString(userId) : null;
    }

    public UUID extractEmployeeId(String token) {
        String employeeId = extractAllClaims(token).get("employeeId", String.class);
        return employeeId != null ? UUID.fromString(employeeId) : null;
    }

    public UUID extractOrganizationId(String token) {
        String organizationId = extractAllClaims(token).get("organizationId", String.class);
        return organizationId != null ? UUID.fromString(organizationId) : null;
    }

    public UUID extractBranchId(String token) {
        String branchId = extractAllClaims(token).get("branchId", String.class);
        return branchId != null ? UUID.fromString(branchId) : null;
    }

    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception exception) {
            return false;
        }
    }
}