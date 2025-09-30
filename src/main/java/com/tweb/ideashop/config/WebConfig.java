package com.tweb.ideashop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Permetti a tutte le rotte
                .allowedOrigins("http://localhost:3000") // O metti '*' per tutte
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Metodi permessi
                .allowedHeaders("*") // Headers permessi
                .allowCredentials(true); // Se vuoi supportare i cookie/sessioni
    }
}
