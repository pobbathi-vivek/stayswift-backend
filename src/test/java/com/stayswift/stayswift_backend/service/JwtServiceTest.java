package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.config.JwtConfig;
import com.stayswift.stayswift_backend.entity.Role;
import com.stayswift.stayswift_backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import javax.crypto.SecretKey;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-for-unit-tests-1234567890";

    private final JwtConfig config = new JwtConfig();
    private final SecretKey key = config.jwtSecretKey(SECRET);
    private final JwtDecoder decoder = config.jwtDecoder(key);

    private User sampleUser() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setFullName("Test User");
        user.setRole(Role.CUSTOMER);
        return user;
    }

    @Test
    void tokenContainsEmailRoleAndIssuer() {
        JwtService service = new JwtService(config.jwtEncoder(key), 60);

        Jwt jwt = decoder.decode(service.generateToken(sampleUser()));

        assertEquals("test@example.com", jwt.getClaimAsString("email"));
        assertEquals("CUSTOMER", jwt.getClaimAsString("role"));
        assertEquals("stayswift", jwt.getClaimAsString("iss"));
    }

    @Test
    void tokenIsValidForSixtyMinutes() {
        JwtService service = new JwtService(config.jwtEncoder(key), 60);

        Jwt jwt = decoder.decode(service.generateToken(sampleUser()));

        assertEquals(Duration.ofMinutes(60), Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        SecretKey attackerKey = config.jwtSecretKey("a-completely-different-secret-key-12345678");
        JwtService forger = new JwtService(config.jwtEncoder(attackerKey), 60);
        String forgedToken = forger.generateToken(sampleUser());

        assertThrows(JwtException.class, () -> decoder.decode(forgedToken));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService service = new JwtService(config.jwtEncoder(key), -5);   // expired 5 minutes ago
        String expiredToken = service.generateToken(sampleUser());

        assertThrows(JwtException.class, () -> decoder.decode(expiredToken));
    }
}