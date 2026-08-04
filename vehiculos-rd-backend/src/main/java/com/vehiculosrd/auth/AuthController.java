package com.vehiculosrd.auth;

import com.vehiculosrd.auth.dto.AuthResponse;
import com.vehiculosrd.auth.dto.LoginRequest;
import com.vehiculosrd.auth.dto.RegistroRequest;
import com.vehiculosrd.auth.dto.UsuarioResponse;
import com.vehiculosrd.auth.exception.EmailYaRegistradoException;
import com.vehiculosrd.usuarios.RolUsuario;
import com.vehiculosrd.usuarios.Usuario;
import com.vehiculosrd.usuarios.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailYaRegistradoException(request.email());
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .telefono(request.telefono())
                .rol(RolUsuario.USUARIO)
                .activo(true)
                .build();

        usuarioRepository.save(usuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirRespuesta(usuario));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        // Si el email no existe o la contrasena no coincide, esto lanza
        // BadCredentialsException, que el GlobalExceptionHandler traduce a 401.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(); // no deberia pasar: authenticate() ya valido que existe

        return ResponseEntity.ok(construirRespuesta(usuario));
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        String token = jwtService.generarToken(usuario.getEmail(), usuario.getRol().name());
        return AuthResponse.de(token, jwtService.getExpiracionMs(), UsuarioResponse.desde(usuario));
    }
}
