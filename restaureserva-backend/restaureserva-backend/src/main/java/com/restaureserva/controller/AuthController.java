package com.restaureserva.controller;

import com.restaureserva.dto.AuthResponse;
import com.restaureserva.dto.LoginRequest;
import com.restaureserva.dto.RecuperarPasswordRequest;
import com.restaureserva.dto.RegisterRequest;
import com.restaureserva.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            AuthResponse response = authService.register(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    // POST /api/auth/recuperar-password
    // Ruta pública: no requiere token JWT
    @PostMapping("/recuperar-password")
    public ResponseEntity<?> recuperarPassword(@RequestBody RecuperarPasswordRequest request) {
        try {
            String mensaje = authService.iniciarRecuperacion(request.getEmail());
            return ResponseEntity.ok(Map.of("mensaje", mensaje));
        } catch (RuntimeException e) {
            // Aun si hay error interno, devolvemos 200 para no revelar información
            return ResponseEntity.ok(Map.of("mensaje",
                    "Si ese correo está registrado, recibirás instrucciones para recuperar tu cuenta."));
        }
    }

    // PUT /api/auth/cambiar-password
    // Ruta protegida: requiere token JWT (usuario autenticado)
    @PutMapping("/cambiar-password")
    public ResponseEntity<?> cambiarPassword(@RequestBody Map<String, String> body,
                                              Authentication auth) {
        try {
            authService.cambiarContrasena(
                    auth.getName(),
                    body.get("contrasenaActual"),
                    body.get("nuevaContrasena")
            );
            return ResponseEntity.ok(Map.of("mensaje", "Contraseña cambiada correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
