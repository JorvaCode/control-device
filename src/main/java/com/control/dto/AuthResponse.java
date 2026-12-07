package com.control.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@Schema(name = "AuthResponse", description = "Authentication response with JWT token")
public class AuthResponse {

    @Schema(
            description = "JWT access token",
            example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
    )
    private String accessToken;

    @Schema(
            description = "Token type",
            example = "Bearer"
    )
    private String tokenType;

    @Schema(
            description = "User information",
            implementation = UserDto.class
    )
    private UserDto user;
}
