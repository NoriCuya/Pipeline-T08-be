package pe.edu.vallegrande.losreyes.security;

import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.util.List;

@Component
public class JwtAuthenticationManager implements ReactiveAuthenticationManager {
    private final JwtUtil jwtUtil;
    public JwtAuthenticationManager(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    public Mono<Authentication> authenticate(Authentication auth) {
        String token = auth.getCredentials().toString();
        try {
            var claims = jwtUtil.getClaims(token);
            return Mono.just(new UsernamePasswordAuthenticationToken(
                claims.getSubject(), null, List.of(new SimpleGrantedAuthority(claims.get("role", String.class)))
            ));
        } catch (Exception e) { return Mono.empty(); }
    }
}