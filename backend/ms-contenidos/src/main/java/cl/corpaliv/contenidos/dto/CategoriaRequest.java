package cl.corpaliv.contenidos.dto;

import cl.corpaliv.contenidos.model.TipoCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "el nombre es obligatorio")
        @Size(max = 80, message = "el nombre no puede superar 80 caracteres")
        String nombre,

        @Size(max = 255, message = "la descripción no puede superar 255 caracteres")
        String descripcion,

        @NotNull(message = "el tipo es obligatorio")
        TipoCategoria tipo) {
}
