package com.sangiya.security;

import com.sangiya.security.auth.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // 256-bit secret required by HS256
        jwtService = new JwtService("test-secret-key-that-is-long-enough-for-hs256!!", 3600000L);
    }

    @Test
    void generateToken_producesNonBlankToken() {
        String token = jwtService.generateToken("alice", List.of("USER"));
        assertThat(token).isNotBlank();
    }

    @Test
    void extractSubject_returnsUsername() {
        String token = jwtService.generateToken("bob", List.of("ADMIN"));
        assertThat(jwtService.extractSubject(token)).isEqualTo("bob");
    }

    @Test
    void extractRoles_returnsRoles() {
        String token = jwtService.generateToken("charlie", List.of("USER", "EDITOR"));
        List<String> roles = jwtService.extractRoles(token);
        assertThat(roles).containsExactlyInAnyOrder("USER", "EDITOR");
    }

    @Test
    void isValid_returnsTrueForValidToken() {
        String token = jwtService.generateToken("dave", List.of("USER"));
        assertThat(jwtService.isValid(token)).isTrue();
    }

    @Test
    void isValid_returnsFalseForTamperedToken() {
        String token = jwtService.generateToken("eve", List.of("USER")) + "tampered";
        assertThat(jwtService.isValid(token)).isFalse();
    }

    @Test
    void isValid_returnsFalseForExpiredToken() {
        JwtService expiredService = new JwtService("test-secret-key-that-is-long-enough-for-hs256!!", -1L);
        String token = expiredService.generateToken("frank", List.of("USER"));
        assertThat(jwtService.isValid(token)).isFalse();
    }
}
