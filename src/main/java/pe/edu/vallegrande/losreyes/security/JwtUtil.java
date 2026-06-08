package pe.edu.vallegrande.losreyes.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {
    private final String SECRET = "mi_llave_secreta_super_segura_de_32_caracteres_minimo";

    public String generateToken(String username, String role) {
        return Jwts.builder()
                .claims(Map.of("role", role)) // Reemplaza setClaims
                .subject(username)            // Reemplaza setSubject
                .issuedAt(new Date())         // Reemplaza setIssuedAt
                .expiration(new Date(System.currentTimeMillis() + 3600000)) 
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .compact();
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .build()
                .parseSignedClaims(token)
                .getPayload(); // Reemplaza getBody
    }
}