package cl.corpaliv.vinculacion.dto;

import cl.corpaliv.vinculacion.model.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EstadoRequest(
        @NotNull(message = "el estado nuevo es obligatorio")
        EstadoSolicitud estadoNuevo,

        @Size(max = 500, message = "la observación no puede superar 500 caracteres")
        String observacionInterna) {
}
