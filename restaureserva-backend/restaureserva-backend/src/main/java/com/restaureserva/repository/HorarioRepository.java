package com.restaureserva.repository;

import com.restaureserva.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {
    List<Horario> findByActivoTrue();
    Optional<Horario> findByDiaSemanaIgnoreCase(String diaSemana);
}
