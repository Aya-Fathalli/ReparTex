package com.repartex.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ajoute le bouton "Authorize" dans Swagger : on y colle le jeton reçu
 * de POST /api/auth/login pour tester les routes protégées.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI repartexOpenApi() {
        return new OpenAPI()
                .info(new Info().title("ReparTex API").version("2.0")
                        .description("Gestion des demandes de réparation — profils CLIENT, ATELIER, ADMIN"))
                .components(new Components().addSecuritySchemes("bearer",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }
}
