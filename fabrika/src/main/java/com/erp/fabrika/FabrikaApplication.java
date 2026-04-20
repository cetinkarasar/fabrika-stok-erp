package com.erp.fabrika;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class FabrikaApplication {

    // Spring Boot uygulamasını başlatır ve web/veri katmanı bağlamını ayağa kaldırır.
    public static void main(String[] args) {
        SpringApplication.run(FabrikaApplication.class, args);
    }

}
