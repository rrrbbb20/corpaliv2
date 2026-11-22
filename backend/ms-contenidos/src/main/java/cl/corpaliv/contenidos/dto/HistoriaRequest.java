package cl.corpaliv.contenidos.dto;

import cl.corpaliv.contenidos.model.EstadoPublicacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HistoriaRequest(
        @NotBlank(message = "el título es obligatorio")
        @Size(max = 200, message = "el título no puede superar 200 caracteres")
        String titulo,

        @Size(max = 300, message = "el resumen no puede superar 300 caracteres")
        String resumen,

        @NotBlank(message = "el contenido es obligatorio")
        String contenido,

        @Size(max = 500, message = "la URL de imagen no puede superar 500 caracteres")
        String imagenUrl,

        boolean autorizada,

        boolean anonimizada,

        EstadoPublicacion estadoPublicacion) {
}
