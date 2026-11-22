package cl.corpaliv.contenidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "el nombre es obligatorio")
        @Size(max = 150, message = "el nombre no puede superar 150 caracteres")
        String nombre,

        @Size(max = 500, message = "la descripción no puede superar 500 caracteres")
        String descripcion,

        @Size(max = 500, message = "la URL de imagen no puede superar 500 caracteres")
        String imagenUrl,

        @Size(max = 100, message = "la modalidad no puede superar 100 caracteres")
        String modalidadConsulta,

        @NotNull(message = "la categoría es obligatoria")
        Long categoriaId,

        boolean disponible,

        boolean publicado) {
}
