package com.control.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordEncoderConfigTest {

    private final PasswordEncoderConfig config = new PasswordEncoderConfig();

    @Test
    void passwordEncoder_shouldReturnBCryptPasswordEncoderAndEncodeCorrectly() {
        PasswordEncoder encoder = config.passwordEncoder();

        assertThat(encoder)
                .isNotNull()
                .isInstanceOf(BCryptPasswordEncoder.class);

        String rawPassword = "mySecretPassword123";
        String encodedPassword = encoder.encode(rawPassword);

        assertThat(encodedPassword)
                .isNotBlank()
                .isNotEqualTo(rawPassword);
        assertThat(encoder.matches(rawPassword, encodedPassword)).isTrue();
        assertThat(encoder.matches("wrongPassword", encodedPassword)).isFalse();
    }
}
