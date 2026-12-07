package com.control.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    private final OpenApiConfig config = new OpenApiConfig();

    @Test
    void openAPI_shouldReturnConfiguredOpenAPIBean() {
        OpenAPI openAPI = config.openAPI();

        assertThat(openAPI).isNotNull();

        // Verify API Info
        assertThat(openAPI.getInfo()).isNotNull();
        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Control Device API");
        assertThat(openAPI.getInfo().getDescription())
                .isEqualTo("API documentation for Control Device project with JWT authentication");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");

        // Verify Security Scheme
        assertThat(openAPI.getComponents()).isNotNull();
        SecurityScheme securityScheme = openAPI.getComponents()
                .getSecuritySchemes()
                .get("Bearer Authentication");

        assertThat(securityScheme).isNotNull();
        assertThat(securityScheme.getType()).isEqualTo(SecurityScheme.Type.HTTP);
        assertThat(securityScheme.getScheme()).isEqualTo("bearer");
        assertThat(securityScheme.getBearerFormat()).isEqualTo("JWT");
        assertThat(securityScheme.getDescription()).isEqualTo("JWT token");
    }
}
