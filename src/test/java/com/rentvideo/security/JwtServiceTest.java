package com.rentvideo.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtServiceTest {
  private final JwtService jwtService = new JwtService(new ObjectMapper(),
      "test-secret-with-at-least-thirty-two-characters", 60_000);

  @Test
  void createsTokenForAuthenticatedUser() {
    String token = jwtService.createToken(User.withUsername("customer@example.com")
        .password("unused")
        .authorities("ROLE_CUSTOMER")
        .build());

    assertEquals("customer@example.com", jwtService.extractSubject(token));
  }

  @Test
  void rejectsTamperedToken() {
    String token = jwtService.createToken(User.withUsername("customer@example.com")
        .password("unused")
        .authorities("ROLE_CUSTOMER")
        .build());
    String[] parts = token.split("\\.");
    parts[1] = (parts[1].startsWith("a") ? "b" : "a") + parts[1].substring(1);
    String tamperedToken = String.join(".", parts);

    assertNull(jwtService.extractSubject(tamperedToken));
  }
}
