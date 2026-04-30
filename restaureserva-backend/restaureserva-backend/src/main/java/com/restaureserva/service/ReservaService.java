package com.restaureserva.service;

import com.restaureserva.dto.ReservaRequest;
import com.restaureserva.model.Horario;
import com.restaureserva.model.Mesa;
import com.restaureserva.model.Reserva;
import com.restaureserva.model.Usuario;
import com.restaureserva.repository.HorarioRepository;
import com.restaureserva.repository.MesaRepository;
import com.restaureserva.repository.ReservaRepository;
import com.restaureserva.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class ReservaService {

    @Autowired private ReservaRepository reservaRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private MesaRepository mesaRepo;
    @Autowired private HorarioRepository horarioRepo;   // ← nuevo: para validar horario

    // -------------------------------------------------------
    // LECTURA
    // -------------------------------------------------------

    public List<Reserva> getAll() {
        return reservaRepo.findAll();
    }

    public List<Reserva> getMisReservasPorEmail(String email) {
        Usuario u = usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return reservaRepo.findByUsuarioIdOrderByFechaDescHoraDesc(u.getId());
    }

    public List<Reserva> getReservasPorFecha(LocalDate fecha) {
        return reservaRepo.findByFechaOrderByHoraAsc(fecha);
    }

    // -------------------------------------------------------
    // CREACIÓN con validaciones
    // -------------------------------------------------------

    public Reserva crearReserva(ReservaRequest request, String emailUsuario) {

        // 1. Validar que la fecha no sea pasada
        validarFechaFutura(request.getFecha());

        // 2. Validar que la hora está dentro del horario del restaurante
        validarDentroDeHorario(request.getFecha(), request.getHora());

        // 3. Obtener usuario
        Usuario usuario = usuarioRepo.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // 4. Obtener o buscar mesa disponible
        Mesa mesa;
        if (request.getIdMesa() != null) {
            mesa = mesaRepo.findById(request.getIdMesa())
                    .orElseThrow(() -> new RuntimeException("Mesa no encontrada"));
            if (reservaRepo.existsReservaConflicto(mesa.getId(), request.getFecha(), request.getHora()))
                throw new RuntimeException("La mesa ya está reservada en ese horario");
        } else {
            mesa = encontrarMesaDisponible(request);
        }

        // 5. Guardar
        Reserva reserva = new Reserva();
        reserva.setFecha(request.getFecha());
        reserva.setHora(request.getHora());
        reserva.setNumeroComensales(request.getNumeroComensales());
        reserva.setObservaciones(request.getObservaciones());
        reserva.setUsuario(usuario);
        reserva.setMesa(mesa);
        reserva.setEstado(Reserva.Estado.PENDIENTE);

        return reservaRepo.save(reserva);
    }

    // -------------------------------------------------------
    // MODIFICACIÓN con validaciones
    // -------------------------------------------------------

    public Reserva modificarReserva(Long id, ReservaRequest request, String emailUsuario) {
        Reserva r = reservaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (r.getEstado() == Reserva.Estado.CANCELADA)
            throw new RuntimeException("No se puede modificar una reserva cancelada");

        // Validar la nueva fecha y hora
        validarFechaFutura(request.getFecha());
        validarDentroDeHorario(request.getFecha(), request.getHora());

        r.setFecha(request.getFecha());
        r.setHora(request.getHora());
        r.setNumeroComensales(request.getNumeroComensales());
        r.setObservaciones(request.getObservaciones());
        r.setEstado(Reserva.Estado.PENDIENTE);

        return reservaRepo.save(r);
    }

    // -------------------------------------------------------
    // CANCELACIÓN
    // -------------------------------------------------------

    public Reserva cancelarReserva(Long id, String emailUsuario) {
        Reserva r = reservaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        Usuario u = usuarioRepo.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Solo el propio cliente o un admin/empleado puede cancelar
        if (u.getRol() == Usuario.Rol.CLIENTE && !r.getUsuario().getId().equals(u.getId()))
            throw new RuntimeException("No tienes permiso para cancelar esta reserva");

        r.setEstado(Reserva.Estado.CANCELADA);
        return reservaRepo.save(r);
    }

    // -------------------------------------------------------
    // CAMBIO DE ESTADO (admin/empleado)
    // -------------------------------------------------------

    public Reserva actualizarEstado(Long id, String nuevoEstado) {
        Reserva r = reservaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        try {
            r.setEstado(Reserva.Estado.valueOf(nuevoEstado.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado no válido: " + nuevoEstado);
        }
        return reservaRepo.save(r);
    }

    // -------------------------------------------------------
    // MÉTODOS PRIVADOS DE VALIDACIÓN
    // -------------------------------------------------------

    /**
     * Lanza excepción si la fecha es anterior al día de hoy.
     */
    private void validarFechaFutura(LocalDate fecha) {
        if (fecha == null)
            throw new RuntimeException("La fecha es obligatoria");
        if (fecha.isBefore(LocalDate.now()))
            throw new RuntimeException("No se pueden hacer reservas en fechas pasadas");
    }

    /**
     * Comprueba que la hora de la reserva esté dentro del horario de apertura
     * del restaurante para ese día de la semana.
     * Si no hay horario configurado para ese día, se rechaza la reserva.
     */
    private void validarDentroDeHorario(LocalDate fecha, LocalTime hora) {
        if (hora == null)
            throw new RuntimeException("La hora es obligatoria");

        // Obtener el nombre del día en español (LUNES, MARTES…)
        String diaSemana = fecha.getDayOfWeek()
                .getDisplayName(TextStyle.FULL, new Locale("es", "ES"))
                .toUpperCase();

        Optional<Horario> horarioOpt = horarioRepo.findByDiaSemanaIgnoreCase(diaSemana);

        if (horarioOpt.isEmpty() || !horarioOpt.get().getActivo()) {
            throw new RuntimeException("El restaurante no abre los " + diaSemana.toLowerCase() + "s");
        }

        Horario horario = horarioOpt.get();

        // Comprobar que la hora está entre apertura y (cierre - 1 hora para dar tiempo al servicio)
        LocalTime limiteMaximo = horario.getHoraCierre().minusHours(1);
        if (hora.isBefore(horario.getHoraApertura()) || hora.isAfter(limiteMaximo)) {
            throw new RuntimeException(
                    "El horario de reservas ese día es de " +
                    horario.getHoraApertura() + " a " + limiteMaximo +
                    " (cierre: " + horario.getHoraCierre() + ")"
            );
        }
    }

    /**
     * Busca la primera mesa disponible con capacidad suficiente.
     */
    private Mesa encontrarMesaDisponible(ReservaRequest request) {
        List<Mesa> mesas = mesaRepo.findByCapacidadGreaterThanEqual(request.getNumeroComensales());
        for (Mesa mesa : mesas) {
            if (!mesa.getActiva()) continue;
            if (!reservaRepo.existsReservaConflicto(mesa.getId(), request.getFecha(), request.getHora()))
                return mesa;
        }
        throw new RuntimeException("No hay mesas disponibles para ese horario y número de comensales");
    }
}
