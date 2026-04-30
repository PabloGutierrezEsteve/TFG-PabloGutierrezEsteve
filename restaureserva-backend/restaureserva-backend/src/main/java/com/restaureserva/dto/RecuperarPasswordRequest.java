package com.restaureserva.dto;

/**
 * DTO para la petición de recuperación de contraseña.
 * Solo necesita el email del usuario.
 */
public class RecuperarPasswordRequest {

    private String email;

    public RecuperarPasswordRequest() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
