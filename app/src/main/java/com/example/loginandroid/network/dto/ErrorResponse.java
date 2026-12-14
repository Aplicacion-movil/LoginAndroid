package com.example.loginandroid.network.dto;

/** Cuerpo común de error devuelto por los endpoints PHP. */
public final class ErrorResponse {
    private String estado;
    private String mensaje;

    public String getEstado() {
        return estado;
    }

    public String getMensaje() {
        return mensaje;
    }
}
