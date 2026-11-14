package com.quantia.infrastructure.config.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Locale;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String jwtSecret;
    private final long EXPIRATION = 1000 * 60 * 60 * 24; // 1 day

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username, String userId) {
        Date now = new Date();
        Date expiry = new Date(System.currentTimeMillis() + EXPIRATION);
        return Jwts.builder()
                .setSubject(username)
                .claim("token_type", "access")
                .claim("userId", userId)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(Claims claims) {
        return claims.getSubject();
    }

    public Role extractRole(Claims claims) {
        Object roleValue = claims.get("role");
        if (!(roleValue instanceof String roleClaim) || roleClaim.isBlank()) {
            return null;
        }

        String normalized = roleClaim.startsWith("ROLE_") ? roleClaim.substring(5) : roleClaim;
        try {
            return Role.valueOf(normalized.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public String extractUserId(Claims claims) {
        Object userId = claims.get("userId");
        return userId == null ? null : userId.toString();
    }

    public Date extractExpirationDate(Claims claims) {
        return claims.getExpiration();
    }

    public Date extractExpirationDateFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
                    .parseClaimsJws(token).getBody();
            String userId = extractUserId(claims);
            return "access".equals(claims.get("token_type"))
                    && claims.getExpiration() != null
                    && claims.getSubject() != null && !claims.getSubject().isBlank()
                    && userId != null && Long.parseLong(userId) > 0;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
