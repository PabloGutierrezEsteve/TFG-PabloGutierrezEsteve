package com.restaureserva.repository;

import com.restaureserva.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Reservas de un usuario concreto
    List<Reserva> findByUsuarioIdOrderByFechaDescHoraDesc(Long idUsuario);

    // Reservas de un día concreto (para empleados/admin)
    List<Reserva> findByFechaOrderByHoraAsc(LocalDate fecha);

    // Reservas activas (no canceladas) de una mesa en una fecha
    @Query("SELECT r FROM Reserva r WHERE r.mesa.id = :idMesa " +
           "AND r.fecha = :fecha AND r.estado != 'CANCELADA'")
    List<Reserva> findReservasActivasByMesaAndFecha(
            @Param("idMesa") Long idMesa,
            @Param("fecha") LocalDate fecha);

    // Comprueba si una mesa ya está reservada en esa fecha y hora
    @Query("SELECT COUNT(r) > 0 FROM Reserva r WHERE r.mesa.id = :idMesa " +
           "AND r.fecha = :fecha AND r.hora = :hora AND r.estado != 'CANCELADA'")
    boolean existsReservaConflicto(
            @Param("idMesa") Long idMesa,
            @Param("fecha") LocalDate fecha,
            @Param("hora") java.time.LocalTime hora);
}
