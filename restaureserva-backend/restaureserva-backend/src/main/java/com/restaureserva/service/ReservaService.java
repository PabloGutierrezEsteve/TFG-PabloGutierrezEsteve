package com.restaureserva.service;

import com.restaureserva.dto.ReservaRequest;
import com.restaureserva.model.Mesa;
import com.restaureserva.model.Reserva;
import com.restaureserva.model.Usuario;
import com.restaureserva.repository.MesaRepository;
import com.restaureserva.repository.ReservaRepository;
import com.restaureserva.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservaService {

    @Autowired private ReservaRepository reservaRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private MesaRepository mesaRepo;

    public List<Reserva> getAll() { return reservaRepo.findAll(); }

    public List<Reserva> getMisReservasPorEmail(String email) {
        Usuario u = usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return reservaRepo.findByUsuarioIdOrderByFechaDescHoraDesc(u.getId());
    }

    public List<Reserva> getReservasPorFecha(LocalDate fecha) {
        return reservaRepo.findByFechaOrderByHoraAsc(fecha);
    }

    public Reserva crearReserva(ReservaRequest request, String emailUsuario) {
        Usuario usuario = usuarioRepo.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Mesa mesa;
        if (request.getIdMesa() != null) {
            mesa = mesaRepo.findById(request.getIdMesa())
                    .orElseThrow(() -> new RuntimeException("Mesa no encontrada"));
            if (reservaRepo.existsReservaConflicto(mesa.getId(), request.getFecha(), request.getHora()))
                throw new RuntimeException("La mesa ya esta reservada en ese horario");
        } else {
            mesa = encontrarMesaDisponible(request);
        }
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

    private Mesa encontrarMesaDisponible(ReservaRequest request) {
        List<Mesa> mesas = mesaRepo.findByCapacidadGreaterThanEqual(request.getNumeroComensales());
        for (Mesa mesa : mesas) {
            if (!mesa.getActiva()) continue;
            if (!reservaRepo.existsReservaConflicto(mesa.getId(), request.getFecha(), request.getHora()))
                return mesa;
        }
        throw new RuntimeException("No hay mesas disponibles para ese horario");
    }

    public Reserva actualizarEstado(Long id, String nuevoEstado) {
        Reserva r = reservaRepo.findById(id).orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        r.setEstado(Reserva.Estado.valueOf(nuevoEstado.toUpperCase()));
        return reservaRepo.save(r);
    }

    public Reserva cancelarReserva(Long id, String emailUsuario) {
        Reserva r = reservaRepo.findById(id).orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        Usuario u = usuarioRepo.findByEmail(emailUsuario).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        if (u.getRol() == Usuario.Rol.CLIENTE && !r.getUsuario().getId().equals(u.getId()))
            throw new RuntimeException("No tienes permiso para cancelar esta reserva");
        r.setEstado(Reserva.Estado.CANCELADA);
        return reservaRepo.save(r);
    }

    public Reserva modificarReserva(Long id, ReservaRequest request, String emailUsuario) {
        Reserva r = reservaRepo.findById(id).orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        if (r.getEstado() == Reserva.Estado.CANCELADA)
            throw new RuntimeException("No se puede modificar una reserva cancelada");
        r.setFecha(request.getFecha());
        r.setHora(request.getHora());
        r.setNumeroComensales(request.getNumeroComensales());
        r.setObservaciones(request.getObservaciones());
        r.setEstado(Reserva.Estado.PENDIENTE);
        return reservaRepo.save(r);
    }
}
