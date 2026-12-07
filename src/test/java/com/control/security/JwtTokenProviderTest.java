package com.control.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private static final String TEST_SECRET = "MySecretKeyForJWTTokenGenerationAndValidationPurposeOnly12345678901234567890";
    private static final long TEST_EXPIRATION_MS = 3_600_000L; // 1 hour

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpiration", TEST_EXPIRATION_MS);
    }

    @Test
    void generateToken_andExtractClaims_shouldReturnExpectedSubjectAndExpiration() {
        String token = jwtTokenProvider.generateToken("jdoe");

        assertThat(token).isNotBlank();
        assertThat(jwtTokenProvider.extractUsername(token)).isEqualTo("jdoe");
        assertThat(jwtTokenProvider.extractExpiration(token)).isAfter(new Date());
    }

    @Test
    void validateToken_whenTokenIsValid_shouldReturnTrue() {
        String token = jwtTokenProvider.generateToken("jdoe");

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_whenTokenIsExpired_shouldReturnFalse() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpiration", -10_000L);
        String expiredToken = jwtTokenProvider.generateToken("jdoe");

        assertThat(jwtTokenProvider.validateToken(expiredToken)).isFalse();
    }

    @Test
    void validateToken_whenTokenIsMalformed_shouldReturnFalse() {
        assertThat(jwtTokenProvider.validateToken("not.a.valid.jwt")).isFalse();
        assertThat(jwtTokenProvider.validateToken("")).isFalse();
    }

    @Test
    void validateToken_whenSignedWithDifferentSecret_shouldReturnFalse() {
        String otherSecret =
                "AnotherSecretKeyThatIsCompletelyDifferentAndAtLeast64BytesLongForHS512";
        String foreignToken = Jwts.builder()
                .subject("jdoe")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + TEST_EXPIRATION_MS))
                .signWith(Keys.hmacShaKeyFor(otherSecret.getBytes()))
                .compact();

        assertThat(jwtTokenProvider.validateToken(foreignToken)).isFalse();
    }

    @Test
    void validateTokenWithUserDetails_whenUsernameMatchesAndNotExpired_shouldReturnTrue() {
        String token = jwtTokenProvider.generateToken("jdoe");
        UserDetails userDetails = new User("jdoe", "password", Collections.emptyList());

        assertThat(jwtTokenProvider.validateToken(token, userDetails)).isTrue();
    }

    @Test
    void validateTokenWithUserDetails_whenUsernameDoesNotMatch_shouldReturnFalse() {
        String token = jwtTokenProvider.generateToken("jdoe");
        UserDetails otherUser = new User("alice", "password", Collections.emptyList());

        assertThat(jwtTokenProvider.validateToken(token, otherUser)).isFalse();
    }

    @Test
    void validateTokenWithUserDetails_whenTokenIsExpired_shouldThrowExpiredJwtException() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpiration", -10_000L);
        String expiredToken = jwtTokenProvider.generateToken("jdoe");
        UserDetails userDetails = new User("jdoe", "password", Collections.emptyList());

        assertThatThrownBy(() -> jwtTokenProvider.validateToken(expiredToken, userDetails))
                .isInstanceOf(ExpiredJwtException.class);
    }
}
