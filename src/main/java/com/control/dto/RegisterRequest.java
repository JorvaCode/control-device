package com.control.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(name = "RegisterRequest", description = "User registration request")
public class RegisterRequest {

    @Schema(
            description = "Username",
            example = "user128",
            minLength = 7,
            maxLength = 8
    )
    @NotBlank(message = "Username cannot be blank")
    private String username;

    @Schema(
            description = "User email",
            example = "user@example.com"
    )
    @Email(message = "Email should be valid")
    private String email;

    @Schema(
            description = "Password",
            example = "password123",
            minLength = 6
    )
    @NotBlank(message = "Password cannot be blank")
    private String password;
}
