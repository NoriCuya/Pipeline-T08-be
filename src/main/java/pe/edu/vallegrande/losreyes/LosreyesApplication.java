package pe.edu.vallegrande.losreyes;

import org.springframework.beans.factory.annotation.Value; // 👈 IMPORTANTE
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@SpringBootApplication
public class LosreyesApplication {

    // 🌐 INYECCIÓN DEL ORIGEN DE TU FRONTEND
    @Value("${app.security.cors-allowed-origin}")
    private String corsAllowedOrigin;

    public static void main(String[] args) {
        SpringApplication.run(LosreyesApplication.class, args);
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        
        // 1. Permitimos el origen extraído de las propiedades
        corsConfig.addAllowedOrigin(corsAllowedOrigin);
        corsConfig.addAllowedOriginPattern(corsAllowedOrigin);

        // 2. Métodos permitidos explícitamente
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        
        // 3. Cabeceras estrictas obligatorias para WebFlux + Credentials
        corsConfig.setAllowedHeaders(Arrays.asList(
            "Origin", 
            "Content-Type", 
            "Accept", 
            "Authorization", 
            "X-Requested-With",
            "Access-Control-Request-Method",
            "Access-Control-Request-Headers"
        )); 
        
        corsConfig.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));

        // 4. Permitir credenciales
        corsConfig.setAllowCredentials(true); 

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig); 

        return new CorsWebFilter(source);
    }
}