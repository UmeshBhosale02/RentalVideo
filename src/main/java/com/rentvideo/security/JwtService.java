package com.rentvideo.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class JwtService {
  private static final String HEADER = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
  private final ObjectMapper objectMapper;
  private final SecretKeySpec signingKey;
  private final long expirationMillis;

  public JwtService(ObjectMapper objectMapper, @Value("${app.jwt.secret:}") String secret,
      @Value("${app.jwt.expiration-ms:3600000}") long expirationMillis) {
    if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
      throw new IllegalStateException("Set JWT_SECRET to a secret of at least 32 UTF-8 bytes");
    }
    if (expirationMillis <= 0) {
      throw new IllegalStateException("app.jwt.expiration-ms must be positive");
    }
    this.objectMapper = objectMapper;
    this.signingKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    this.expirationMillis = expirationMillis;
  }

  public String createToken(UserDetails userDetails) {
    long issuedAt = Instant.now().toEpochMilli();
    Map<String, Object> claims = Map.of(
        "sub", userDetails.getUsername(),
        "iat", issuedAt / 1000,
        "exp", (issuedAt + expirationMillis) / 1000);
    try {
      String payload = Base64.getUrlEncoder().withoutPadding()
          .encodeToString(objectMapper.writeValueAsBytes(claims));
      String unsignedToken = HEADER + "." + payload;
      return unsignedToken + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(sign(unsignedToken));
    } catch (IOException | GeneralSecurityException exception) {
      throw new IllegalStateException("Could not create authentication token", exception);
    }
  }

  public String extractSubject(String token) {
    try {
      String[] parts = token.split("\\.", -1);
      if (parts.length != 3 || !HEADER.equals(parts[0])) {
        return null;
      }
      String unsignedToken = parts[0] + "." + parts[1];
      byte[] providedSignature = Base64.getUrlDecoder().decode(parts[2]);
      if (!MessageDigest.isEqual(sign(unsignedToken), providedSignature)) {
        return null;
      }
      JsonNode claims = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
      JsonNode subject = claims.get("sub");
      JsonNode expiration = claims.get("exp");
      if (subject == null || !subject.isTextual() || expiration == null || !expiration.canConvertToLong()
          || expiration.asLong() <= Instant.now().getEpochSecond()) {
        return null;
      }
      return subject.asText();
    } catch (IOException | IllegalArgumentException | GeneralSecurityException exception) {
      return null;
    }
  }

  private byte[] sign(String value) throws GeneralSecurityException {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(signingKey);
    return mac.doFinal(value.getBytes(StandardCharsets.US_ASCII));
  }
}
