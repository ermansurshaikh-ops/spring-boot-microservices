
package com.ecommerce.orderservice.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final String secret =
            "my-super-secret-key-for-jwt-token-generation-2026";

    private final SecretKey signingKey =
            Keys.hmacShaKeyFor(secret.getBytes());

    private final long expiration = 1000 * 60 * 60;

    public String generateAccessToken(String username, String role) {

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .claim("tokenType", "ACCESS")
                .expiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000))
                .signWith(signingKey)
                .compact();
    }
    
    public String generateRefreshToken(String username) {

        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000))
                .signWith(signingKey)
                .compact();
    }
    
    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    
    public String extractRole(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }

    public String generateRefreshToken(String username, String role) {

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .claim("tokenType", "REFRESH")
                .expiration(new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000))
                .signWith(signingKey)
                .compact();
    }
    
    public boolean isTokenValid(String token, String username) {
        try {
            return extractUsername(token).equals(username)
                    && Jwts.parser()
                        .verifyWith(signingKey)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload()
                        .getExpiration()
                        .after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }
    public Date extractExpiration(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();
    }
    
    public String extractTokenType(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("tokenType", String.class);
    }
}
