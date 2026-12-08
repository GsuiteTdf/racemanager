package com.racemanager.api.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Documentación OpenAPI (springdoc). UI en {@code /swagger-ui.html}; JSON en {@code /v3/api-docs}.
 * Los endpoints de administración usan el esquema {@code bearerAuth}: obtener el token con
 * {@code POST /api/auth/login} y usar "Authorize" en la UI.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
    title = "RaceManager API",
    version = "v1",
    description = "Gestión de campeonatos de simracing: administración (JWT), importación y "
        + "publicación de resultados de Assetto Corsa y API pública de solo lectura."))
@SecurityScheme(name = OpenApiConfig.BEARER, type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
    public static final String BEARER = "bearerAuth";
}
