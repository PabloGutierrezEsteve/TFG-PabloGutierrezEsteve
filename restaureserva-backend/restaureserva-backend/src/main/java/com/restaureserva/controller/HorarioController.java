package com.restaureserva.controller;

import com.restaureserva.model.Horario;
import com.restaureserva.repository.HorarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/horarios")
public class HorarioController {

    @Autowired
    private HorarioRepository horarioRepo;

    // GET /api/horarios — público
    @GetMapping
    public ResponseEntity<List<Horario>> getAll() {
        return ResponseEntity.ok(horarioRepo.findByActivoTrue());
    }

    // PUT /api/horarios/{id} — solo ADMIN
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> modificar(@PathVariable Long id, @RequestBody Horario datos) {
        return horarioRepo.findById(id).map(horario -> {
            horario.setHoraApertura(datos.getHoraApertura());
            horario.setHoraCierre(datos.getHoraCierre());
            horario.setActivo(datos.getActivo());
            return ResponseEntity.ok(horarioRepo.save(horario));
        }).orElse(ResponseEntity.notFound().build());
    }
}
