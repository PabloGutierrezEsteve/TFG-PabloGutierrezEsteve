package com.restaureserva.service;

import com.restaureserva.dto.ReservaRequest;
import com.restaureserva.model.*;
import com.restaureserva.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio de reservas.
 * Se usan Mocks para no necesitar base de datos real.
 */
@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock private ReservaRepository reservaRepo;
    @Mock private UsuarioRepository usuarioRepo;
    @Mock private MesaRepository mesaRepo;
    @Mock private HorarioRepository horarioRepo;

    @InjectMocks
    private ReservaService reservaService;

    // Datos de prueba reutilizables
    private Usuario usuarioCliente;
    private Mesa mesa;
    private Horario horarioLunes;

    @BeforeEach
    void setUp() {
        // Usuario de prueba
        usuarioCliente = new Usuario();
        usuarioCliente.setId(1L);
        usuarioCliente.setNombre("Pablo");
        usuarioCliente.setEmail("pablo@test.com");
        usuarioCliente.setRol(Usuario.Rol.CLIENTE);
        usuarioCliente.setActivo(true);

        // Mesa de prueba
        mesa = new Mesa();
        mesa.setId(1L);
        mesa.setNumero(1);
        mesa.setCapacidad(4);
        mesa.setActiva(true);

        // Horario de lunes: 13:00 - 23:00
        horarioLunes = new Horario("lunes", LocalTime.of(13, 0), LocalTime.of(23, 0));
        horarioLunes.setActivo(true);
    }

    // -------------------------------------------------------
    // TESTS DE VALIDACIÓN DE FECHA
    // -------------------------------------------------------

    @Test
    @DisplayName("No se puede reservar en una fecha pasada")
    void crearReserva_fechaPasada_lanzaExcepcion() {
        ReservaRequest request = new ReservaRequest();
        request.setFecha(LocalDate.now().minusDays(1));  // ayer
        request.setHora(LocalTime.of(14, 0));
        request.setNumeroComensales(2);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> reservaService.crearReserva(request, "pablo@test.com"));

        assertTrue(ex.getMessage().contains("fechas pasadas"));
    }

    @Test
    @DisplayName("No se puede reservar hoy si ya pasó la hora")
    void crearReserva_fechaHoyHoraPasada_lanzaExcepcion() {
        // Este test asume que 00:01 ya pasó (siempre será true después de las 00:01)
        ReservaRequest request = new ReservaRequest();
        request.setFecha(LocalDate.now().minusDays(1));
        request.setHora(LocalTime.of(0, 1));
        request.setNumeroComensales(2);

        assertThrows(RuntimeException.class,
                () -> reservaService.crearReserva(request, "pablo@test.com"));
    }

    // -------------------------------------------------------
    // TESTS DE VALIDACIÓN DE HORARIO
    // -------------------------------------------------------

    @Test
    @DisplayName("No se puede reservar fuera del horario de apertura")
    void crearReserva_fueraDeHorario_lanzaExcepcion() {
        // Configurar mocks
        LocalDate proximoLunes = LocalDate.now().with(
                java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.MONDAY));

        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioCliente));
        when(horarioRepo.findByDiaSemanaIgnoreCase("LUNES")).thenReturn(Optional.of(horarioLunes));

        ReservaRequest request = new ReservaRequest();
        request.setFecha(proximoLunes);
        request.setHora(LocalTime.of(9, 0));  // antes de apertura (13:00)
        request.setNumeroComensales(2);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> reservaService.crearReserva(request, "pablo@test.com"));

        assertTrue(ex.getMessage().contains("horario"));
    }

    @Test
    @DisplayName("No se puede reservar en día cerrado")
    void crearReserva_diaCerrado_lanzaExcepcion() {
        // Buscar el próximo domingo
        LocalDate proximoDomingo = LocalDate.now().with(
                java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.SUNDAY));

        // El restaurante no abre los domingos (no hay horario)
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioCliente));
        when(horarioRepo.findByDiaSemanaIgnoreCase(anyString())).thenReturn(Optional.empty());

        ReservaRequest request = new ReservaRequest();
        request.setFecha(proximoDomingo);
        request.setHora(LocalTime.of(14, 0));
        request.setNumeroComensales(2);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> reservaService.crearReserva(request, "pablo@test.com"));

        assertTrue(ex.getMessage().toLowerCase().contains("no abre"));
    }

    // -------------------------------------------------------
    // TESTS DE CREACIÓN CORRECTA
    // -------------------------------------------------------

    @Test
    @DisplayName("Crear reserva correctamente en horario válido")
    void crearReserva_datosCorrectos_creaReserva() {
        LocalDate proximoLunes = LocalDate.now().with(
                java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.MONDAY));

        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioCliente));
        when(horarioRepo.findByDiaSemanaIgnoreCase("LUNES")).thenReturn(Optional.of(horarioLunes));
        when(mesaRepo.findByCapacidadGreaterThanEqual(2)).thenReturn(List.of(mesa));
        when(reservaRepo.existsReservaConflicto(anyLong(), any(), any())).thenReturn(false);
        when(reservaRepo.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservaRequest request = new ReservaRequest();
        request.setFecha(proximoLunes);
        request.setHora(LocalTime.of(14, 0));  // dentro de horario
        request.setNumeroComensales(2);

        Reserva resultado = reservaService.crearReserva(request, "pablo@test.com");

        assertNotNull(resultado);
        assertEquals(Reserva.Estado.PENDIENTE, resultado.getEstado());
        assertEquals(mesa, resultado.getMesa());
        verify(reservaRepo, times(1)).save(any(Reserva.class));
    }

    @Test
    @DisplayName("No se puede reservar si no hay mesas disponibles")
    void crearReserva_sinMesasDisponibles_lanzaExcepcion() {
        LocalDate proximoLunes = LocalDate.now().with(
                java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.MONDAY));

        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioCliente));
        when(horarioRepo.findByDiaSemanaIgnoreCase("LUNES")).thenReturn(Optional.of(horarioLunes));
        when(mesaRepo.findByCapacidadGreaterThanEqual(2)).thenReturn(List.of(mesa));
        // Todas las mesas tienen conflicto
        when(reservaRepo.existsReservaConflicto(anyLong(), any(), any())).thenReturn(true);

        ReservaRequest request = new ReservaRequest();
        request.setFecha(proximoLunes);
        request.setHora(LocalTime.of(14, 0));
        request.setNumeroComensales(2);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> reservaService.crearReserva(request, "pablo@test.com"));

        assertTrue(ex.getMessage().contains("No hay mesas disponibles"));
    }

    // -------------------------------------------------------
    // TESTS DE CANCELACIÓN
    // -------------------------------------------------------

    @Test
    @DisplayName("Un cliente puede cancelar su propia reserva")
    void cancelarReserva_propioCliente_cancela() {
        Reserva reserva = new Reserva();
        reserva.setId(1L);
        reserva.setUsuario(usuarioCliente);
        reserva.setEstado(Reserva.Estado.PENDIENTE);

        when(reservaRepo.findById(1L)).thenReturn(Optional.of(reserva));
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioCliente));
        when(reservaRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reserva resultado = reservaService.cancelarReserva(1L, "pablo@test.com");

        assertEquals(Reserva.Estado.CANCELADA, resultado.getEstado());
    }

    @Test
    @DisplayName("Un cliente NO puede cancelar la reserva de otro usuario")
    void cancelarReserva_otroCliente_lanzaExcepcion() {
        Usuario otroUsuario = new Usuario();
        otroUsuario.setId(99L);
        otroUsuario.setRol(Usuario.Rol.CLIENTE);
        otroUsuario.setEmail("otro@test.com");

        Reserva reserva = new Reserva();
        reserva.setId(1L);
        reserva.setUsuario(otroUsuario);  // la reserva es de otro usuario
        reserva.setEstado(Reserva.Estado.PENDIENTE);

        when(reservaRepo.findById(1L)).thenReturn(Optional.of(reserva));
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioCliente));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> reservaService.cancelarReserva(1L, "pablo@test.com"));

        assertTrue(ex.getMessage().contains("permiso"));
    }

    // -------------------------------------------------------
    // TESTS DE MODIFICACIÓN
    // -------------------------------------------------------

    @Test
    @DisplayName("No se puede modificar una reserva cancelada")
    void modificarReserva_cancelada_lanzaExcepcion() {
        Reserva reserva = new Reserva();
        reserva.setId(1L);
        reserva.setEstado(Reserva.Estado.CANCELADA);

        when(reservaRepo.findById(1L)).thenReturn(Optional.of(reserva));

        ReservaRequest request = new ReservaRequest();
        request.setFecha(LocalDate.now().plusDays(5));
        request.setHora(LocalTime.of(14, 0));
        request.setNumeroComensales(2);

        assertThrows(RuntimeException.class,
                () -> reservaService.modificarReserva(1L, request, "pablo@test.com"));
    }
}
