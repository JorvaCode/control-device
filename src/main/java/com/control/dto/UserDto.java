package com.control.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "UserDto", description = "Data Transfer Object for User")
public class UserDto {

    @Schema(
            description = "User unique identifier",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private long id;

    @Schema(
            description = "User ID or username",
            example = "user128",
            minLength = 7,
            maxLength = 8
    )
    private String usrId;

    @Schema(
            description = "User email",
            example = "user@example.com",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private String email;
}

