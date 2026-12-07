package com.control.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(name = "LoginRequest", description = "Login request with username and password")
public class LoginRequest {

    @Schema(
            description = "Username",
            example = "jorva128",
            minLength = 1,
            maxLength = 8
    )
    @NotBlank(message = "Username cannot be blank")
    private String username;

    @Schema(
            description = "Password",
            example = "password123",
            minLength = 6
    )
    @NotBlank(message = "Password cannot be blank")
    private String password;
}
