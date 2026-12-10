package com.dom.sprout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dom.sprout.config.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

/** Unit tests for JWT generation, claim extraction and token validation. */
class JwtServiceTest {

  private static final String USERNAME = "test@example.com";

  private JwtService jwtService;
  private UserDetails userDetails;

  @BeforeEach
  void setUp() {
    jwtService = new JwtService();
    jwtService.secretKey = Encoders.BASE64.encode(Jwts.SIG.HS256.key().build().getEncoded());

    userDetails = User.withUsername(USERNAME).password("password").roles("USER").build();
  }

  @Test
  void shouldGenerateToken() {
    String token = jwtService.generateToken(userDetails);

    assertThat(token).isNotBlank().matches("[^.]+\\.[^.]+\\.[^.]+");
  }

  @Test
  void shouldExtractUsername() {
    String token = jwtService.generateToken(userDetails);

    String username = jwtService.extractUsername(token);

    assertThat(username).isEqualTo(USERNAME);
  }

  @Test
  void shouldGenerateTokenWithAdditionalClaims() {
    Map<String, Object> claims = Map.of("role", "USER", "userId", 123);

    String token = jwtService.generateToken(claims, userDetails);

    String role = jwtService.extractClaim(token, c -> c.get("role", String.class));
    assertThat(role).isEqualTo("USER");

    Integer userId = jwtService.extractClaim(token, c -> c.get("userId", Integer.class));
    assertThat(userId).isEqualTo(123);
  }

  @Test
  void shouldSetIssuedAtToCurrentTime() {
    Instant before = Instant.now().minusSeconds(1);

    String token = jwtService.generateToken(userDetails);

    Instant issuedAt = jwtService.extractClaim(token, Claims::getIssuedAt).toInstant();

    assertThat(issuedAt).isBetween(before, Instant.now());
  }

  @Test
  void shouldGenerateTokenValidFor24Hours() {
    String token = jwtService.generateToken(userDetails);

    Date issuedAt = jwtService.extractClaim(token, Claims::getIssuedAt);

    Date expiration = jwtService.extractClaim(token, Claims::getExpiration);

    Duration validity = Duration.between(issuedAt.toInstant(), expiration.toInstant());

    assertThat(validity)
        .isBetween(Duration.ofHours(24).minusSeconds(1), Duration.ofHours(24).plusSeconds(1));
  }

  @Test
  void shouldValidateTokenForCorrectUser() {
    String token = jwtService.generateToken(userDetails);

    assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
  }

  @Test
  void shouldRejectTokenForDifferentUser() {
    String token = jwtService.generateToken(userDetails);

    UserDetails anotherUser =
        User.withUsername("other@example.com").password("password").roles("USER").build();

    assertThat(jwtService.isTokenValid(token, anotherUser)).isFalse();
  }

  @Test
  void shouldRejectExpiredToken() {
    Instant now = Instant.now();

    String token =
        Jwts.builder()
            .subject(USERNAME)
            .issuedAt(Date.from(now.minusSeconds(3600)))
            .expiration(Date.from(now.minusSeconds(60)))
            .signWith(
                Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtService.secretKey)), Jwts.SIG.HS256)
            .compact();

    assertThatThrownBy(() -> jwtService.isTokenValid(token, userDetails))
        .isInstanceOf(ExpiredJwtException.class);
  }

  @Test
  void shouldRejectMalformedToken() {
    assertThatThrownBy(() -> jwtService.isTokenValid("invalid-token", userDetails))
        .isInstanceOf(MalformedJwtException.class);
  }

  @Test
  void shouldRejectTokenSignedWithDifferentKey() {
    String token =
        Jwts.builder()
            .subject(USERNAME)
            .expiration(Date.from(Instant.now().plusSeconds(3600)))
            .signWith(Jwts.SIG.HS256.key().build(), Jwts.SIG.HS256)
            .compact();

    assertThatThrownBy(() -> jwtService.isTokenValid(token, userDetails))
        .isInstanceOf(SignatureException.class);
  }

  @Test
  void shouldRejectTokenWithModifiedPayload() {
    String token = jwtService.generateToken(userDetails);
    String[] parts = token.split("\\.");

    String modifiedPayload =
        Encoders.BASE64URL.encode(
            "{\"sub\":\"admin@example.com\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    String modifiedToken = parts[0] + "." + modifiedPayload + "." + parts[2];

    assertThatThrownBy(() -> jwtService.isTokenValid(modifiedToken, userDetails))
        .isInstanceOf(SignatureException.class);
  }

  @Test
  void shouldRejectEmptyToken() {
    assertThatThrownBy(() -> jwtService.isTokenValid("", userDetails))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
