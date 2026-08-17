package com.mridula.catalog;

import com.mridula.catalog.service.CatalogSeedService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogApplication.class, args);
    }

    @Bean
    CommandLineRunner seedOnStartup(CatalogSeedService seedService) {
        return args -> seedService.seedIfEmpty();
    }
}
