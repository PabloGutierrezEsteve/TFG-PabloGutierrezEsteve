package com.restaureserva.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaRequest {
    private LocalDate fecha;
    private LocalTime hora;
    private Integer numeroComensales;
    private String observaciones;
    private Long idMesa; // opcional, puede ser null

    public ReservaRequest() {}

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public Integer getNumeroComensales() { return numeroComensales; }
    public void setNumeroComensales(Integer numeroComensales) { this.numeroComensales = numeroComensales; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Long getIdMesa() { return idMesa; }
    public void setIdMesa(Long idMesa) { this.idMesa = idMesa; }
}
