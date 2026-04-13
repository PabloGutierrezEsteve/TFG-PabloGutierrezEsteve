package com.restaureserva.controller;

import com.restaureserva.model.Mesa;
import com.restaureserva.repository.MesaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mesas")
public class MesaController {

    @Autowired
    private MesaRepository mesaRepo;

    // GET /api/mesas — todas las mesas activas (público)
    @GetMapping
    public ResponseEntity<List<Mesa>> getAll() {
        return ResponseEntity.ok(mesaRepo.findByActivaTrue());
    }

    // Crear mesa (ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crear(@RequestBody Mesa mesa) {
        mesa.setActiva(true);
        return ResponseEntity.ok(mesaRepo.save(mesa));
    }

    // Modificar mesa (ADMIN)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> modificar(@PathVariable Long id, @RequestBody Mesa datos) {
        return mesaRepo.findById(id).map(mesa -> {
            mesa.setNumero(datos.getNumero());
            mesa.setCapacidad(datos.getCapacidad());
            mesa.setUbicacion(datos.getUbicacion());
            return ResponseEntity.ok(mesaRepo.save(mesa));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Desactivar mesa (ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        return mesaRepo.findById(id).map(mesa -> {
            mesa.setActiva(false); // Soft delete
            mesaRepo.save(mesa);
            return ResponseEntity.ok(Map.of("mensaje", "Mesa desactivada"));
        }).orElse(ResponseEntity.notFound().build());
    }
}
