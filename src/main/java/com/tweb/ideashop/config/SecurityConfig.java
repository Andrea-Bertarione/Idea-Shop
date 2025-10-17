package com.tweb.ideashop.config;

import com.tweb.ideashop.modules.DelegatingJwtDecoder;
import com.tweb.ideashop.modules.JWT_Verifier;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.secret-key}")
    private String secretKey;

    @Value("spring.security.oauth2.client.registration.google.secret-key")
    private String googleSecretKey;

    @Qualifier("googleJwtDecoder")
    public JwtDecoder jwtDecoderGoogle() {
        String googleIssuerUri = "https://accounts.google.com";
        return NimbusJwtDecoder.withIssuerLocation(googleIssuerUri).build();
    }

    @Qualifier("customJwtDecoder")
    public JwtDecoder jwtDecoderDefault() {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS512).build();
    }

    @Bean
    public JwtDecoder delegatingJwtDecoder(List<JwtDecoder> decoders) {
        Map<String, JwtDecoder> decoderMap = Map.of(
                "https://accounts.google.com", jwtDecoderGoogle(),
                "Berta-Forge", jwtDecoderDefault()
        );
        return new DelegatingJwtDecoder(decoderMap, new JWT_Verifier(secretKey));
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // Abilita CORS
                .csrf(AbstractHttpConfigurer::disable) // Disabilita CSRF per API REST
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/auth/**", "/public/**", "/dev/**", "/projects/{ownerId}/{projectId}/").permitAll() // Permetti endpoint pubblici
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(withDefaults()) // Per validare JWT nei tuoi endpoint API
                );
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:3000", "http://localhost:*", "https://idea-shop.berta-forge.tech/"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    // Configurazione aggiuntiva per WebMVC (opzionale ma raccomandato)
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOriginPatterns("http://localhost:3000", "http://localhost:*", "https://idea-shop.berta-forge.tech/")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }
}
