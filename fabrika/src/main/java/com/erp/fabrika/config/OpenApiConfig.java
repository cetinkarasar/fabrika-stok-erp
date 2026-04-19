package com.erp.fabrika.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fabrikaOpenApi() {
        final String bearer = "bearer-jwt";
        return new OpenAPI()
                .info(new Info()
                        .title("Fabrika ERP API")
                        .description("Depo, urun, tedarik, stok hareketleri, audit ve JWT kimlik dogrulama.")
                        .version("1.0"))
                .components(new Components()
                        .addSecuritySchemes(bearer, new SecurityScheme()
                                .name(bearer)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Authorization: Bearer <accessToken>")))
                .addSecurityItem(new SecurityRequirement().addList(bearer));
    }
}
