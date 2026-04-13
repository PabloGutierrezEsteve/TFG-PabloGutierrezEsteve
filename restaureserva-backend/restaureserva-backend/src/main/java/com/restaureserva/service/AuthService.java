package com.restaureserva.service;

import com.restaureserva.dto.AuthResponse;
import com.restaureserva.dto.LoginRequest;
import com.restaureserva.dto.RegisterRequest;
import com.restaureserva.model.Usuario;
import com.restaureserva.repository.UsuarioRepository;
import com.restaureserva.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // Registra un nuevo usuario
    public AuthResponse register(RegisterRequest request) {
        // Comprueba si el email ya está en uso
        if (usuarioRepo.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Crea el usuario con contraseña encriptada
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellidos(request.getApellidos());
        usuario.setEmail(request.getEmail());
        usuario.setContrasena(passwordEncoder.encode(request.getContrasena()));
        usuario.setTelefono(request.getTelefono());
        usuario.setRol(Usuario.Rol.CLIENTE); // Siempre CLIENTE al registrarse

        usuarioRepo.save(usuario);

        // Genera token JWT
        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRol().name());

        return new AuthResponse(token, usuario.getId(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol().name());
    }

    // Inicia sesión
    public AuthResponse login(LoginRequest request) {
        // Busca el usuario por email
        Usuario usuario = usuarioRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas"));

        // Comprueba que la cuenta está activa
        if (!usuario.getActivo()) {
            throw new RuntimeException("Cuenta desactivada");
        }

        // Verifica la contraseña
        if (!passwordEncoder.matches(request.getContrasena(), usuario.getContrasena())) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        // Genera token JWT
        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRol().name());

        return new AuthResponse(token, usuario.getId(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol().name());
    }
}
