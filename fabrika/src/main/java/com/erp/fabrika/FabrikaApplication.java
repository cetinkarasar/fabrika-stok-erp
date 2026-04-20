package com.erp.fabrika;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/**
 * Fabrika stok ERP uygulamasinin giris noktasi.
 * Bilesen tarama koku bu sinifin paketidir ({@code com.erp.fabrika}).
 */
@SpringBootApplication
@EnableMethodSecurity
public class FabrikaApplication {

    public static void main(String[] args) {
        SpringApplication.run(FabrikaApplication.class, args);
    }
}
