package com.resumebuilder.auth.security;

import com.resumebuilder.auth.constant.AppConstants;
import com.resumebuilder.auth.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

/**
 * Utility component for JWT token generation and validation.
 * Supports HMAC-SHA256 signing with configurable secret and expiration.
 */
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey secretKey;
    private final long jwtExpiration;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String jwtSecret,
            @Value("${jwt.expiration}") long jwtExpiration) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        this.jwtExpiration = jwtExpiration;
    }

    /**
     * Generates a JWT access token for the given user.
     *
     * @param user the authenticated user
     * @return the signed JWT string
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        String token = Jwts.builder()
                .subject(user.getUserId().toString())
                .claim(AppConstants.JWT_CLAIM_USER_ID, user.getUserId().toString())
                .claim(AppConstants.JWT_CLAIM_EMAIL, user.getEmail())
                .claim(AppConstants.JWT_CLAIM_ROLE, user.getRole() != null ? user.getRole().name() : "USER")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();

        log.debug("JWT token generated for user: {}", user.getEmail());
        return token;
    }

    /**
     * Extracts the user ID from a JWT token.
     *
     * @param token the JWT token
     * @return the user ID
     */
    public UUID getUserIdFromToken(String token) {
        Claims claims = extractAllClaims(token);
        return UUID.fromString(claims.get(AppConstants.JWT_CLAIM_USER_ID, String.class));
    }

    /**
     * Extracts the email from a JWT token.
     *
     * @param token the JWT token
     * @return the email address
     */
    public String getEmailFromToken(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get(AppConstants.JWT_CLAIM_EMAIL, String.class);
    }

    /**
     * Validates a JWT token.
     *
     * @param token the JWT token
     * @return true if the token is valid and not expired
     */
    public boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            log.debug("JWT token validated successfully");
            return true;
        } catch (Exception ex) {
            log.warn("JWT token validation failed: {}", ex.getMessage());
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
