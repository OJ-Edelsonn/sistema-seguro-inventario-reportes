package com.son.inventario.exception;

import java.time.LocalDateTime;

public class RespuestaError {

    private final LocalDateTime fechaHora;
    private final int estado;
    private final String error;
    private final String mensaje;
    private final String ruta;

    public RespuestaError(LocalDateTime fechaHora, int estado, String error, String mensaje, String ruta) {
        this.fechaHora = fechaHora;
        this.estado = estado;
        this.error = error;
        this.mensaje = mensaje;
        this.ruta = ruta;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public int getEstado() {
        return estado;
    }

    public String getError() {
        return error;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getRuta() {
        return ruta;
    }
}
