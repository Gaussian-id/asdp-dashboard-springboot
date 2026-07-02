package com.asdp.dashboard.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI dashboardOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("APS Dashboard Backend")
                        .version("v1")
                        .description("Reference Spring Boot implementation of the ASDP AIF- header "
                                + "contract: Bearer auth, per-client rate limiting, request validation, "
                                + "and idempotent writes, sitting between the Next.js dashboard and Oracle.")
                        .contact(new Contact().name("APS Dashboard team")))
                .components(new Components()
                        .addSecuritySchemes("AifAuthentication", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .description("Sent as the AIF-Authentication header: 'Bearer <token>'"))
                        .addSecuritySchemes("AifClientId", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("AIF-Client-ID")))
                .addSecurityItem(new SecurityRequirement().addList("AifAuthentication").addList("AifClientId"));
    }
}
