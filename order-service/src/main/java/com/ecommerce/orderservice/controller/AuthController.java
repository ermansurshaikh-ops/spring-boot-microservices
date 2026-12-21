
package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.exception.InvalidRefreshTokenException;
import com.ecommerce.orderservice.security.JwtService;
import com.ecommerce.orderservice.security.RedisAccessTokenService;
import com.ecommerce.orderservice.security.RedisRefreshTokenService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RedisRefreshTokenService redisRefreshTokenService;
    private final RedisAccessTokenService redisAccessTokenService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,RedisRefreshTokenService redisRefreshTokenService,
			RedisAccessTokenService redisAccessTokenService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.redisRefreshTokenService = redisRefreshTokenService;
        this.redisAccessTokenService = redisAccessTokenService;
    }

    @PostMapping("/login")
    public Map<String, String> login(
            @RequestBody Map<String, String> request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.get("username"),
                                request.get("password")
                        )
                );

        String username = authentication.getName();

        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        String accessToken =
                jwtService.generateAccessToken(username, role);
        

        String refreshToken =
                jwtService.generateRefreshToken(username, role);
        redisRefreshTokenService.saveRefreshToken(username, refreshToken);

        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer"
        );
    }

    @PostMapping("/refresh")
    public Map<String, String> refresh(
            @RequestBody Map<String, String> request) {

        String refreshToken = request.get("refreshToken");

        String username = jwtService.extractUsername(refreshToken);
        if (!redisRefreshTokenService.isRefreshTokenValid(username, refreshToken)) {
        	throw new InvalidRefreshTokenException(
        	        "Refresh token is invalid, expired, or already used"
        	);
        }

        if (!jwtService.isTokenValid(refreshToken, username)
                || !"REFRESH".equals(jwtService.extractTokenType(refreshToken))) {
        	throw new InvalidRefreshTokenException(
        	        "Refresh token is invalid or expired"
        	);
        	
        }

        String role = jwtService.extractRole(refreshToken);

        String newAccessToken =
                jwtService.generateAccessToken(username, role);

        String newRefreshToken =
                jwtService.generateRefreshToken(username, role);
        redisRefreshTokenService.saveRefreshToken(username, newRefreshToken);

        return Map.of(
                "accessToken", newAccessToken,
                "refreshToken", newRefreshToken,
                "tokenType", "Bearer"
        );
        

 
    }
    
    @PostMapping("/logout")
    public Map<String, String> logout(
            @RequestBody Map<String, String> request,
            @RequestHeader("Authorization") String authHeader) {

        String refreshToken = request.get("refreshToken");

        String username = jwtService.extractUsername(refreshToken);

        if (!redisRefreshTokenService.isRefreshTokenValid(username, refreshToken)) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        if (!authHeader.startsWith("Bearer ")) {
            throw new InvalidRefreshTokenException("Invalid access token");
        }

        String accessToken = authHeader.substring(7);

        if (!jwtService.isTokenValid(accessToken, username)
                || !"ACCESS".equals(jwtService.extractTokenType(accessToken))) {
            throw new InvalidRefreshTokenException("Invalid access token");
        }

        redisAccessTokenService.revokeAccessToken(accessToken);

        redisRefreshTokenService.deleteRefreshToken(username);

        return Map.of("message", "Logged out successfully");
    }
}
