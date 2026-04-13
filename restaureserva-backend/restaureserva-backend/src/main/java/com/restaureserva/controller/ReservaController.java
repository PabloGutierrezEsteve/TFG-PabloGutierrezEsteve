package com.restaureserva.controller;

import com.restaureserva.dto.ReservaRequest;
import com.restaureserva.model.Reserva;
import com.restaureserva.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    // Obtener todas las reservas (ADMIN y EMPLEADO)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<List<Reserva>> getAll() {
        return ResponseEntity.ok(reservaService.getAll());
    }

    // Obtener reservas del usuario autenticado
    @GetMapping("/mis-reservas")
    public ResponseEntity<List<Reserva>> getMisReservas(Authentication auth) {
        // Obtiene el email del usuario desde el token JWT
        String email = auth.getName();
        // Necesitamos el id; lo resolvemos via servicio
        List<Reserva> reservas = reservaService.getMisReservasPorEmail(email);
        return ResponseEntity.ok(reservas);
    }

    // Obtener reservas de un día (EMPLEADO/ADMIN)
    @GetMapping("/fecha")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<List<Reserva>> getPorFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(reservaService.getReservasPorFecha(fecha));
    }

    // Crear reserva
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody ReservaRequest request,
                                   Authentication auth) {
        try {
            Reserva reserva = reservaService.crearReserva(request, auth.getName());
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Modificar reserva
    @PutMapping("/{id}")
    public ResponseEntity<?> modificar(@PathVariable Long id,
                                       @RequestBody ReservaRequest request,
                                       Authentication auth) {
        try {
            Reserva reserva = reservaService.modificarReserva(id, request, auth.getName());
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Cambiar estado (ADMIN/EMPLEADO)
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id,
                                           @RequestBody Map<String, String> body) {
        try {
            Reserva reserva = reservaService.actualizarEstado(id, body.get("estado"));
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Cancelar reserva
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable Long id, Authentication auth) {
        try {
            Reserva reserva = reservaService.cancelarReserva(id, auth.getName());
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
