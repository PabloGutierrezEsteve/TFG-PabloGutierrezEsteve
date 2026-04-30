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

import java.util.UUID;

@Service
public class AuthService {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    // -------------------------------------------------------
    // REGISTRO
    // -------------------------------------------------------

    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepo.existsByEmail(request.getEmail()))
            throw new RuntimeException("El email ya está registrado");

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellidos(request.getApellidos());
        usuario.setEmail(request.getEmail());
        usuario.setContrasena(passwordEncoder.encode(request.getContrasena()));
        usuario.setTelefono(request.getTelefono());
        usuario.setRol(Usuario.Rol.CLIENTE);

        usuarioRepo.save(usuario);

        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRol().name());
        return new AuthResponse(token, usuario.getId(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol().name());
    }

    // -------------------------------------------------------
    // LOGIN
    // -------------------------------------------------------

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas"));

        if (!usuario.getActivo())
            throw new RuntimeException("Cuenta desactivada. Contacta con el restaurante.");

        if (!passwordEncoder.matches(request.getContrasena(), usuario.getContrasena()))
            throw new RuntimeException("Credenciales incorrectas");

        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRol().name());
        return new AuthResponse(token, usuario.getId(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol().name());
    }

    // -------------------------------------------------------
    // RECUPERACIÓN DE CONTRASEÑA
    // -------------------------------------------------------

    /**
     * Inicia el proceso de recuperación de contraseña.
     *
     * Flujo simulado (MVP sin servidor de email):
     *  1. Se comprueba si el email existe en la base de datos.
     *  2. Se genera una contraseña temporal aleatoria.
     *  3. Se guarda encriptada en la base de datos.
     *  4. En producción, aquí se enviaría un email con la contraseña
     *     temporal o un enlace de reseteo; en el MVP se devuelve en
     *     la respuesta para facilitar las pruebas.
     *
     * Siempre se devuelve un mensaje de éxito para evitar enumerar
     * qué emails existen en el sistema (seguridad por diseño).
     */
    public String iniciarRecuperacion(String email) {
        // Buscar usuario (si no existe, no informamos al cliente)
        var usuarioOpt = usuarioRepo.findByEmail(email);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();

            // Generar contraseña temporal de 8 caracteres
            String nuevaContrasena = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

            // Guardar encriptada
            usuario.setContrasena(passwordEncoder.encode(nuevaContrasena));
            usuarioRepo.save(usuario);

            // En producción: enviar email con la nueva contraseña o enlace de reseteo.
            // En el MVP: loguear en consola para pruebas manuales.
            System.out.println("=== [MVP] Contraseña temporal para " + email + ": " + nuevaContrasena + " ===");
        }

        // Siempre mismo mensaje para no revelar si el email existe
        return "Si ese correo está registrado, recibirás instrucciones para recuperar tu cuenta.";
    }

    /**
     * Permite al usuario cambiar su contraseña una vez autenticado.
     */
    public void cambiarContrasena(String email, String contrasenaActual, String nuevaContrasena) {
        Usuario usuario = usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(contrasenaActual, usuario.getContrasena()))
            throw new RuntimeException("La contraseña actual no es correcta");

        if (nuevaContrasena.length() < 6)
            throw new RuntimeException("La nueva contraseña debe tener al menos 6 caracteres");

        usuario.setContrasena(passwordEncoder.encode(nuevaContrasena));
        usuarioRepo.save(usuario);
    }
}
