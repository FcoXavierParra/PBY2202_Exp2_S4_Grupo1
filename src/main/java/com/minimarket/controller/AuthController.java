package com.minimarket.controller;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.model.AuthResponse;
import com.minimarket.security.model.LoginRequest;
import com.minimarket.security.model.RegisterRequest;
import com.minimarket.security.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controlador de autenticacion. Expone los endpoints publicos para registrar
 * usuarios y para iniciar sesion (login), devolviendo un token JWT en caso de exito.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String ROL_POR_DEFECTO = "ROLE_CLIENTE";

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Registra un nuevo usuario. La contrasena se cifra con BCrypt (PasswordEncoder)
     * antes de persistirse. Si no se indican roles, se asigna ROLE_CLIENTE.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (usuarioRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El username ya esta registrado"));
        }

        // Resolver los roles solicitados (o el rol por defecto).
        Set<String> nombresRol = (request.getRoles() == null || request.getRoles().isEmpty())
                ? Set.of(ROL_POR_DEFECTO)
                : request.getRoles();

        Set<Rol> roles = new HashSet<>();
        for (String nombre : nombresRol) {
            Rol rol = rolRepository.findByNombre(nombre).orElse(null);
            if (rol == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Rol no valido: " + nombre));
            }
            roles.add(rol);
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.getUsername());
        // Almacenamiento seguro: nunca se persiste la contrasena en texto plano.
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setEmail(request.getEmail());
        usuario.setDireccion(request.getDireccion());
        usuario.setRoles(roles);
        usuarioRepository.save(usuario);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Usuario registrado correctamente",
                        "username", usuario.getUsername()));
    }

    /**
     * Valida las credenciales mediante el AuthenticationManager. Si son correctas,
     * genera y devuelve un token JWT junto con los datos basicos del usuario.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));

            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            String token = jwtUtil.generateToken(authentication.getName(), roles);

            return ResponseEntity.ok(
                    new AuthResponse(token, authentication.getName(), roles));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales invalidas"));
        }
    }
}
