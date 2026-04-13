package com.restaureserva.controller;

import com.restaureserva.model.Usuario;
import com.restaureserva.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepo;

    // Obtener todos los usuarios (solo ADMIN)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Usuario>> getAll() {
        return ResponseEntity.ok(usuarioRepo.findAll());
    }

    // Obtener usuario por ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Usuario> getById(@PathVariable Long id) {
        return usuarioRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Modificar usuario
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> modificar(@PathVariable Long id, @RequestBody Usuario datos) {
        return usuarioRepo.findById(id).map(usuario -> {
            usuario.setNombre(datos.getNombre());
            usuario.setApellidos(datos.getApellidos());
            usuario.setTelefono(datos.getTelefono());
            if (datos.getRol() != null) usuario.setRol(datos.getRol());
            return ResponseEntity.ok(usuarioRepo.save(usuario));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Desactivar usuario
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        return usuarioRepo.findById(id).map(usuario -> {
            usuario.setActivo(false);
            usuarioRepo.save(usuario);
            return ResponseEntity.ok(Map.of("mensaje", "Usuario desactivado"));
        }).orElse(ResponseEntity.notFound().build());
    }
}
