package cl.corpaliv.contenidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record IndicadorRequest(
        @NotBlank(message = "el nombre es obligatorio")
        @Size(max = 150, message = "el nombre no puede superar 150 caracteres")
        String nombre,

        @Size(max = 300, message = "la descripción no puede superar 300 caracteres")
        String descripcion,

        @NotNull(message = "el valor es obligatorio")
        BigDecimal valor,

        @NotBlank(message = "la unidad es obligatoria")
        @Size(max = 50, message = "la unidad no puede superar 50 caracteres")
        String unidad,

        @NotBlank(message = "el periodo es obligatorio")
        @Size(max = 50, message = "el periodo no puede superar 50 caracteres")
        String periodo,

        @Size(max = 200, message = "la fuente no puede superar 200 caracteres")
        String fuente,

        boolean publicado) {
}
