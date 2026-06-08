package pe.edu.vallegrande.losreyes.rest;

import pe.edu.vallegrande.losreyes.model.User;
import pe.edu.vallegrande.losreyes.security.*;
import pe.edu.vallegrande.losreyes.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthRestController {

    private final UserRepository repo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder;

    // LISTA BLANCA DE ADMINISTRADORES
    private final List<String> admins = List.of(
        "anghelo.goicochea@vallegrande.edu.pe",
        "nori.cuya.merlo@vallegrande.edu.pe"
    );

    public AuthRestController(UserRepository repo, JwtUtil jwtUtil, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    @PostMapping("/login")
    public Mono<String> login(@RequestBody User loginReq) {

        return repo.findAll()

            // Buscar usuario desencriptando el username
            .filter(u -> EncryptUtils
                    .decrypt(u.getUsername())
                    .equals(loginReq.getUsername()))

            // Validar password con BCrypt
            .filter(u -> encoder.matches(
                    loginReq.getPassword(),
                    u.getPassword()))

            // Obtener el primero encontrado
            .next()

            // Generar token
            .map(u -> {

                String realEmail =
                        EncryptUtils.decrypt(u.getUsername());

                String finalRole =
                        admins.contains(realEmail)
                        ? "ROLE_ADMIN"
                        : "ROLE_USER";

                return jwtUtil.generateToken(
                        realEmail,
                        finalRole
                );
            })

            // Error si no encuentra
            .switchIfEmpty(
                    Mono.error(
                            new RuntimeException(
                                    "Usuario o clave incorrecta"
                            )
                    )
            );
    }

    @PostMapping("/register")
    public Mono<User> register(@RequestBody User user) {
        // SEGURIDAD: Aunque el usuario envíe un "role" en el JSON, lo ignoramos.
        
        // 1. Hasheamos la contraseña (BCrypt es irreversible)
        user.setPassword(encoder.encode(user.getPassword()));
        
        // 2. Encriptamos el Username (AES para poder desencriptar en el login)
        user.setUsername(EncryptUtils.encrypt(user.getUsername()));
        
        // 3. ROL AUTOMÁTICO: Todos se guardan como ROLE_USER por defecto.
        // El poder de ADMIN solo se da en el momento del LOGIN por el correo.
        user.setRole(EncryptUtils.encrypt("ROLE_USER"));
        
        return repo.save(user);
    }
}