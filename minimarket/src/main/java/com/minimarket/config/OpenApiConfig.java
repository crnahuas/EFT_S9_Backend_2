package com.minimarket.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI minimarketOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MINIMARKET PLUS API")
                        .version("1.0.0")
                        .description("API REST para gestionar productos, categorias, carritos, inventario, ventas, "
                                + "detalle de ventas y usuarios. "
                                + "Las respuestas incluyen enlaces HATEOAS y seguridad JWT para facilitar "
                                + "la navegacion protegida por roles.")
                        .contact(new Contact().name("Equipo MINIMARKET PLUS"))
                        .license(new License().name("Uso académico")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT obtenido desde /api/auth/login.")));
    }
}
