package com.restaureserva.service;

import com.restaureserva.dto.AuthResponse;
import com.restaureserva.dto.LoginRequest;
import com.restaureserva.dto.RegisterRequest;
import com.restaureserva.model.Usuario;
import com.restaureserva.repository.UsuarioRepository;
import com.restaureserva.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepository usuarioRepo;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private Usuario usuarioActivo;

    @BeforeEach
    void setUp() {
        usuarioActivo = new Usuario();
        usuarioActivo.setId(1L);
        usuarioActivo.setNombre("Pablo");
        usuarioActivo.setApellidos("Gutierrez");
        usuarioActivo.setEmail("pablo@test.com");
        usuarioActivo.setContrasena("hash_seguro");
        usuarioActivo.setRol(Usuario.Rol.CLIENTE);
        usuarioActivo.setActivo(true);
    }

    // -------------------------------------------------------
    // TESTS DE REGISTRO
    // -------------------------------------------------------

    @Test
    @DisplayName("Registro correcto devuelve token JWT")
    void register_datosCorrectos_devuelveToken() {
        when(usuarioRepo.existsByEmail("pablo@test.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hash_seguro");
        when(usuarioRepo.save(any())).thenReturn(usuarioActivo);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("token.jwt.fake");

        RegisterRequest request = new RegisterRequest();
        request.setNombre("Pablo");
        request.setApellidos("Gutierrez");
        request.setEmail("pablo@test.com");
        request.setContrasena("123456");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("token.jwt.fake", response.getToken());
        verify(usuarioRepo).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Registro con email ya existente lanza excepción")
    void register_emailDuplicado_lanzaExcepcion() {
        when(usuarioRepo.existsByEmail("pablo@test.com")).thenReturn(true);

        RegisterRequest request = new RegisterRequest();
        request.setEmail("pablo@test.com");
        request.setContrasena("123456");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.register(request));

        assertTrue(ex.getMessage().contains("ya está registrado"));
        verify(usuarioRepo, never()).save(any());
    }

    // -------------------------------------------------------
    // TESTS DE LOGIN
    // -------------------------------------------------------

    @Test
    @DisplayName("Login correcto devuelve token JWT")
    void login_credencialesCorrectas_devuelveToken() {
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioActivo));
        when(passwordEncoder.matches("123456", "hash_seguro")).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("token.jwt.fake");

        LoginRequest request = new LoginRequest();
        request.setEmail("pablo@test.com");
        request.setContrasena("123456");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("token.jwt.fake", response.getToken());
    }

    @Test
    @DisplayName("Login con contraseña incorrecta lanza excepción")
    void login_contrasenaIncorrecta_lanzaExcepcion() {
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioActivo));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        LoginRequest request = new LoginRequest();
        request.setEmail("pablo@test.com");
        request.setContrasena("wrongpass");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login(request));

        assertTrue(ex.getMessage().contains("Credenciales incorrectas"));
    }

    @Test
    @DisplayName("Login con cuenta desactivada lanza excepción")
    void login_cuentaDesactivada_lanzaExcepcion() {
        usuarioActivo.setActivo(false);
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioActivo));

        LoginRequest request = new LoginRequest();
        request.setEmail("pablo@test.com");
        request.setContrasena("123456");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login(request));

        assertTrue(ex.getMessage().contains("desactivada"));
    }

    @Test
    @DisplayName("Login con email inexistente lanza excepción")
    void login_emailNoExiste_lanzaExcepcion() {
        when(usuarioRepo.findByEmail(anyString())).thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest();
        request.setEmail("noexiste@test.com");
        request.setContrasena("123456");

        assertThrows(RuntimeException.class, () -> authService.login(request));
    }

    // -------------------------------------------------------
    // TESTS DE RECUPERACIÓN DE CONTRASEÑA
    // -------------------------------------------------------

    @Test
    @DisplayName("Recuperar contraseña con email existente genera contraseña temporal")
    void iniciarRecuperacion_emailExistente_guardaNuevaContrasena() {
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioActivo));
        when(passwordEncoder.encode(anyString())).thenReturn("nuevo_hash");
        when(usuarioRepo.save(any())).thenReturn(usuarioActivo);

        String mensaje = authService.iniciarRecuperacion("pablo@test.com");

        assertNotNull(mensaje);
        assertTrue(mensaje.contains("Si ese correo"));
        verify(usuarioRepo).save(any(Usuario.class));  // debe guardar la nueva contraseña
    }

    @Test
    @DisplayName("Recuperar contraseña con email inexistente devuelve mismo mensaje (seguridad)")
    void iniciarRecuperacion_emailNoExistente_mismoMensaje() {
        when(usuarioRepo.findByEmail("noexiste@test.com")).thenReturn(Optional.empty());

        String mensaje = authService.iniciarRecuperacion("noexiste@test.com");

        assertNotNull(mensaje);
        assertTrue(mensaje.contains("Si ese correo"));
        verify(usuarioRepo, never()).save(any());  // no debe guardar nada
    }

    // -------------------------------------------------------
    // TESTS DE CAMBIO DE CONTRASEÑA
    // -------------------------------------------------------

    @Test
    @DisplayName("Cambio de contraseña correcto actualiza la BD")
    void cambiarContrasena_correcta_actualiza() {
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioActivo));
        when(passwordEncoder.matches("actual", "hash_seguro")).thenReturn(true);
        when(passwordEncoder.encode("nueva123")).thenReturn("nuevo_hash");

        assertDoesNotThrow(() -> authService.cambiarContrasena("pablo@test.com", "actual", "nueva123"));
        verify(usuarioRepo).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Cambio de contraseña con contraseña actual incorrecta lanza excepción")
    void cambiarContrasena_actualIncorrecta_lanzaExcepcion() {
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioActivo));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.cambiarContrasena("pablo@test.com", "mal", "nueva123"));

        assertTrue(ex.getMessage().contains("no es correcta"));
        verify(usuarioRepo, never()).save(any());
    }

    @Test
    @DisplayName("Nueva contraseña demasiado corta lanza excepción")
    void cambiarContrasena_nuevaDemsiado_corta_lanzaExcepcion() {
        when(usuarioRepo.findByEmail("pablo@test.com")).thenReturn(Optional.of(usuarioActivo));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.cambiarContrasena("pablo@test.com", "actual", "123"));

        assertTrue(ex.getMessage().contains("6 caracteres"));
    }
}
