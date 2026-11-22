package cl.corpaliv.contenidos.dto;

import cl.corpaliv.contenidos.model.EstadoPublicacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProgramaRequest(
        @NotBlank(message = "el nombre es obligatorio")
        @Size(max = 150, message = "el nombre no puede superar 150 caracteres")
        String nombre,

        @Size(max = 300, message = "el resumen no puede superar 300 caracteres")
        String resumen,

        String descripcion,

        @Size(max = 500, message = "la URL de imagen no puede superar 500 caracteres")
        String imagenUrl,

        @NotNull(message = "la categoría es obligatoria")
        Long categoriaId,

        EstadoPublicacion estadoPublicacion) {
}
