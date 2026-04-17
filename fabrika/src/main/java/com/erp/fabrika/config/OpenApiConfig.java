package com.erp.fabrika.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fabrikaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Fabrika ERP API")
                        .description("Depo, urun, tedarik, stok hareketleri ve audit uclari.")
                        .version("1.0"));
    }
}
