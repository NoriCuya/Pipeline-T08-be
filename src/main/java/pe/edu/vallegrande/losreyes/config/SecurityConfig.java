package pe.edu.vallegrande.losreyes.config;

import pe.edu.vallegrande.losreyes.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.net.InetSocketAddress;
import java.util.List;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationManager authManager;
    private final SecurityContextRepository securityRepository;

    @Value("${app.security.whitelist-ips}")
    private List<String> ipListaBlanca;

    @Value("${app.security.cors-allowed-origin}")
    private List<String> corsPermitidos;

    public SecurityConfig(JwtAuthenticationManager authManager,
                          SecurityContextRepository securityRepository) {
        this.authManager = authManager;
        this.securityRepository = securityRepository;
    }

    @Bean
    @Order(-1)
    public WebFilter filtroRestriccionIp() {
        return (exchange, chain) -> {
            InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();

            if (remoteAddress != null) {
                String clientIp = remoteAddress.getAddress().getHostAddress();

                if ("0:0:0:0:0:0:0:1".equals(clientIp)) {
                    clientIp = "127.0.0.1";
                }

                boolean estaAutorizado = false;

                for (String ip : ipListaBlanca) {
                    if (ip.endsWith("*")) {
                        String segmento = ip.replace("*", "");
                        if (clientIp.startsWith(segmento)) {
                            estaAutorizado = true;
                        }
                    } else if (ip.equalsIgnoreCase(clientIp)
                            || "localhost".equalsIgnoreCase(ip)) {
                        estaAutorizado = true;
                    }
                }

                if (!estaAutorizado) {
                    return Mono.error(new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "Acceso denegado: IP no autorizada (" + clientIp + ")"
                    ));
                }
            }

            return chain.filter(exchange);
        };
    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authenticationManager(authManager)
                .securityContextRepository(securityRepository)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/auth/**").permitAll()
                        .pathMatchers("/api/customers/**").permitAll()
                        .pathMatchers("/api/products/**").permitAll()

                        // ✅ NUEVO
                        .pathMatchers("/api/purchases/**").permitAll()

                        .pathMatchers(
                                "/api-docs",
                                "/api-docs/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/webjars/**",
                                "/swagger-resources/**",
                                "/aggregate/**"
                        ).permitAll()
                        .anyExchange().authenticated()
                )
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(corsPermitidos);

        configuration.setAllowedOriginPatterns(
                List.of(
                        "http://localhost:*",
                        "http://127.0.0.1:*"
                )
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}